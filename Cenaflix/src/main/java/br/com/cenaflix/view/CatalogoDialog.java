package br.com.cenaflix.view;

import br.com.cenaflix.dao.FilmeDAO;
import br.com.cenaflix.model.Filme;
import br.com.cenaflix.util.ExportadorCsv;
import br.com.cenaflix.util.MensagensSql;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Consulta dinâmica em JTable, edição, exclusão confirmada e exportação CSV.
 * Pesquisa 350 ms após a última digitação; respostas antigas não substituem
 * a busca atual. O JDBC executa fora da thread de eventos do Swing.
 */
public final class CatalogoDialog extends JDialog {
    private static final long serialVersionUID=1L;
    private static final Logger LOG=Logger.getLogger(CatalogoDialog.class.getName());
    /** Nome do filme ou campo para digitar seu nome.
     * @serial Nome do filme ou campo para digitar seu nome.
     */
    private final JTextField nome=new JTextField(18);
    /** Categoria do filme ou campo de filtro por categoria.
     * @serial Categoria do filme ou campo de filtro por categoria.
     */
    private final JTextField categoria=new JTextField(14);
    /** Botão de consulta imediata.
     * @serial Botão de consulta imediata.
     */
    private final JButton pesquisar=new JButton("Pesquisar");
    /** Botão para remover os filtros.
     * @serial Botão para remover os filtros.
     */
    private final JButton limpar=new JButton("Limpar filtros");
    /** Botão para editar a linha selecionada.
     * @serial Botão para editar a linha selecionada.
     */
    private final JButton editar=new JButton("Editar selecionado");
    /** Botão para excluir a linha selecionada com confirmação.
     * @serial Botão para excluir a linha selecionada com confirmação.
     */
    private final JButton excluir=new JButton("Excluir selecionado");
    /** Botão para exportar os resultados visíveis.
     * @serial Botão para exportar os resultados visíveis.
     */
    private final JButton exportar=new JButton("Exportar CSV");
    /** Mensagem sobre o estado da operação atual.
     * @serial Mensagem sobre o estado da operação atual.
     */
    private final JLabel status=new JLabel("Consultando o catálogo...");
    /** Modelo das linhas consultadas na JTable.
     * @serial Modelo das linhas consultadas na JTable.
     */
    private final FilmesTabela modelo=new FilmesTabela();
    /** Tabela de seleção e ordenação dos filmes.
     * @serial Tabela de seleção e ordenação dos filmes.
     */
    private final JTable tabela=new JTable(modelo);
    /** Temporizador de 350 ms reiniciado ao digitar os filtros.
     * @serial Temporizador de 350 ms reiniciado ao digitar os filtros.
     */
    private final Timer espera=new Timer(350,e->consultar());
    private transient SwingWorker<List<Filme>,Void> consulta;
    /** Versão da busca para descartar respostas antigas.
     * @serial Versão da busca para descartar respostas antigas.
     */
    private long revisao;
    /** Indica que a tabela ainda não corresponde à consulta atual.
     * @serial Indica que a tabela ainda não corresponde à consulta atual.
     */
    private boolean carregando;
    /** Indica gravação ou exportação em andamento.
     * @serial Indica gravação ou exportação em andamento.
     */
    private boolean gravando;

    /**
     * Abre o catálogo e inicia a consulta de todos os filmes.
     * @param dono janela de cadastro à qual o diálogo pertence
     */
    public CatalogoDialog(Frame dono) {
        super(dono,"Cenaflix - Consulta e manutenção de filmes",true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);espera.setRepeats(false);
        JPanel raiz=new JPanel(new BorderLayout(12,12));raiz.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JPanel topo=new JPanel(new BorderLayout(8,8));
        JPanel filtros=new JPanel(new FlowLayout(FlowLayout.LEADING,8,4));
        JLabel n=new JLabel("Nome:");n.setLabelFor(nome);JLabel c=new JLabel("Categoria:");c.setLabelFor(categoria);
        filtros.add(n);filtros.add(nome);filtros.add(c);filtros.add(categoria);filtros.add(pesquisar);filtros.add(limpar);
        topo.add(filtros,BorderLayout.NORTH);topo.add(new JLabel("Digite parte do nome ou da categoria. A lista é filtrada automaticamente."),BorderLayout.SOUTH);
        raiz.add(topo,BorderLayout.NORTH);
        tabela.setAutoCreateRowSorter(true);tabela.setRowHeight(30);tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);tabela.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(380);tabela.setDefaultRenderer(LocalDate.class,new DataRenderer());
        tabela.getAccessibleContext().setAccessibleName("Resultados da consulta de filmes");
        raiz.add(new JScrollPane(tabela),BorderLayout.CENTER);
        JPanel rodape=new JPanel(new BorderLayout(8,10));JPanel acoes=new JPanel(new FlowLayout(FlowLayout.TRAILING));
        acoes.add(editar);acoes.add(excluir);acoes.add(exportar);rodape.add(status,BorderLayout.NORTH);rodape.add(acoes,BorderLayout.SOUTH);
        raiz.add(rodape,BorderLayout.SOUTH);setContentPane(raiz);setSize(1040,520);setMinimumSize(new java.awt.Dimension(1000,420));setLocationRelativeTo(dono);
        DocumentListener filtro=new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e){agendar();}
            @Override public void removeUpdate(DocumentEvent e){agendar();}
            @Override public void changedUpdate(DocumentEvent e){agendar();}
        };
        nome.getDocument().addDocumentListener(filtro);categoria.getDocument().addDocumentListener(filtro);
        pesquisar.addActionListener(e->consultar());nome.addActionListener(e->consultar());categoria.addActionListener(e->consultar());
        limpar.addActionListener(e->{nome.setText("");categoria.setText("");consultar();});
        editar.addActionListener(e->editar());excluir.addActionListener(e->excluir());exportar.addActionListener(e->exportar());
        tabela.getSelectionModel().addListSelectionListener(e->botoes());
        getRootPane().setDefaultButton(pesquisar);
        getRootPane().registerKeyboardAction(e->{if(!gravando)dispose();},KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
        consultar();
    }
    private void agendar() {
        if(gravando)return;
        revisao++;carregando=true;botoes();status.setText("Aguardando digitação...");espera.restart();
    }
    private void consultar() {
        if(gravando)return;
        espera.stop();final long pedido=++revisao;
        if(consulta!=null)consulta.cancel(true);
        final String busca=nome.getText(),genero=categoria.getText();
        carregando=true;botoes();status.setText("Buscando filmes...");
        consulta=new SwingWorker<List<Filme>,Void>() {
            @Override protected List<Filme> doInBackground() throws Exception {return new FilmeDAO().listar(busca,genero);}
            @Override protected void done() {
                if(pedido!=revisao || !isDisplayable())return;
                carregando=false;
                try {
                    modelo.atualizar(get());
                    status.setText(modelo.getRowCount()==0?"Nenhum filme encontrado para esses filtros.":modelo.getRowCount()+" filme(s) encontrado(s). Selecione uma linha para editar ou excluir.");
                } catch(CancellationException ex) {status.setText("Consulta substituída por uma nova busca.");}
                catch(InterruptedException ex) {Thread.currentThread().interrupt();modelo.atualizar(List.of());status.setText("Consulta interrompida.");}
                catch(ExecutionException ex) {
                    LOG.log(Level.WARNING,"Falha na consulta",ex.getCause());modelo.atualizar(List.of());
                    status.setText("Não foi possível consultar. "+MensagensSql.orientar(ex));
                }
                botoes();
            }
        };consulta.execute();
    }
    private void botoes() {
        boolean livre=!gravando && !carregando;
        boolean selecionado=livre && tabela.getSelectedRow()>=0;
        editar.setEnabled(selecionado);excluir.setEnabled(selecionado);exportar.setEnabled(livre && modelo.getRowCount()>0);
        tabela.setEnabled(livre);pesquisar.setEnabled(!gravando);limpar.setEnabled(!gravando);
        nome.setEnabled(!gravando);categoria.setEnabled(!gravando);
    }
    private Filme selecionado() {
        int linha=tabela.getSelectedRow();
        return linha<0?null:modelo.filmes.get(tabela.convertRowIndexToModel(linha));
    }
    private void editar() {
        Filme filme=selecionado();if(carregando || gravando || filme==null)return;
        EditorFilmeDialog editor=new EditorFilmeDialog(this,filme);editor.setVisible(true);
        // Atualiza também após cancelamento: o registro pode ter mudado em outro acesso.
        consultar();
    }
    private void excluir() {
        final Filme filme=selecionado();if(carregando || gravando || filme==null)return;
        Object[] opcoes={"Excluir filme","Cancelar"};
        int escolha=JOptionPane.showOptionDialog(this,"Excluir o filme ID "+filme.getId()+"?\n"+filme.getNome()+"\nEsta operação não pode ser desfeita.",
                "Confirmar exclusão",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE,null,opcoes,opcoes[1]);
        if(escolha!=0)return;
        ocupar(true);status.setText("Excluindo filme...");
        new SwingWorker<Boolean,Void>() {
            @Override protected Boolean doInBackground() throws Exception {return new FilmeDAO().excluir(filme);}
            @Override protected void done() {
                ocupar(false);
                try {
                    if(get()) JOptionPane.showMessageDialog(CatalogoDialog.this,"Filme ID "+filme.getId()+" excluído.","Exclusão concluída",JOptionPane.INFORMATION_MESSAGE);
                    else JOptionPane.showMessageDialog(CatalogoDialog.this,"O registro mudou ou já foi removido.\nConsulte e selecione novamente.","Atualize a consulta",JOptionPane.WARNING_MESSAGE);
                } catch(InterruptedException ex) {Thread.currentThread().interrupt();}
                catch(ExecutionException ex) {
                    LOG.log(Level.WARNING,"Falha na exclusão",ex.getCause());
                    JOptionPane.showMessageDialog(CatalogoDialog.this,"Não foi possível confirmar a exclusão.\n"+MensagensSql.orientar(ex)+"\nConsulte novamente antes de repetir.","Exclusão não confirmada",JOptionPane.ERROR_MESSAGE);
                }
                consultar();
            }
        }.execute();
    }
    /** Indica gravação ou exportação em andamento.
     * @serial Indica gravação ou exportação em andamento.
     */
    private void ocupar(boolean valor) {
        gravando=valor;botoes();setDefaultCloseOperation(valor?DO_NOTHING_ON_CLOSE:DISPOSE_ON_CLOSE);
    }
    private void exportar() {
        if(gravando || carregando || modelo.getRowCount()==0)return;
        JFileChooser seletor=new JFileChooser();seletor.setDialogTitle("Salvar resultados do catálogo");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivo CSV (*.csv)","csv"));seletor.setSelectedFile(new java.io.File("catalogo_cenaflix.csv"));
        if(seletor.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        Path arquivo=seletor.getSelectedFile().toPath();
        if(!arquivo.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".csv"))arquivo=Path.of(arquivo+".csv");
        if(Files.exists(arquivo) && JOptionPane.showConfirmDialog(this,"Substituir o arquivo existente?","Confirmar gravação",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        List<Filme> filmes=new ArrayList<>();
        for(int i=0;i<tabela.getRowCount();i++)filmes.add(modelo.filmes.get(tabela.convertRowIndexToModel(i)));
        final Path destino=arquivo;ocupar(true);status.setText("Exportando...");
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception {ExportadorCsv.salvar(destino,filmes);return null;}
            @Override protected void done() {
                if(!isDisplayable())return;ocupar(false);
                try {get();status.setText(filmes.size()+" filme(s) exportado(s).");JOptionPane.showMessageDialog(CatalogoDialog.this,"Arquivo salvo em:\n"+destino.toAbsolutePath(),"Exportação concluída",JOptionPane.INFORMATION_MESSAGE);}
                catch(InterruptedException ex){Thread.currentThread().interrupt();status.setText("Exportação interrompida.");}
                catch(ExecutionException ex){status.setText("Não foi possível salvar o CSV. Confira a pasta e a permissão de gravação.");}
            }
        }.execute();
    }
    /** Encerra consultas pendentes e o temporizador ao fechar a janela. */
    @Override public void dispose() {espera.stop();revisao++;if(consulta!=null)consulta.cancel(true);super.dispose();}
    private static final class DataRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID=1L;
        @Override protected void setValue(Object valor){setText(valor instanceof LocalDate d?d.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")):"");}
    }
    private static final class FilmesTabela extends AbstractTableModel {
        private static final long serialVersionUID=1L;
        private ArrayList<Filme> filmes=new ArrayList<>();
        private final String[] colunas={"ID","Nome do filme","Lançamento","Categoria"};
        void atualizar(List<Filme> lista){filmes=new ArrayList<>(lista);fireTableDataChanged();}
        @Override public int getRowCount(){return filmes.size();}
        @Override public int getColumnCount(){return colunas.length;}
        @Override public String getColumnName(int coluna){return colunas[coluna];}
        @Override public Class<?> getColumnClass(int coluna){return coluna==0?Integer.class:coluna==2?LocalDate.class:String.class;}
        @Override public Object getValueAt(int linha,int coluna){
            Filme f=filmes.get(linha);return switch(coluna){case 0->f.getId();case 1->f.getNome();case 2->f.getDataLancamento();default->f.getCategoria();};
        }
    }
}
