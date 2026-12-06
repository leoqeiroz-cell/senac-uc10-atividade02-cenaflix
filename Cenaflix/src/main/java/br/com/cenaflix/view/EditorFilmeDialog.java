package br.com.cenaflix.view;

import br.com.cenaflix.dao.FilmeDAO;
import br.com.cenaflix.model.Filme;
import br.com.cenaflix.util.MensagensSql;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;

/** Edição validada de um filme selecionado; o ID não pode ser alterado. */
public final class EditorFilmeDialog extends JDialog {
    private static final long serialVersionUID=1L;
    private static final Logger LOG=Logger.getLogger(EditorFilmeDialog.class.getName());
    /** Cópia imutável do registro antes da edição.
     * @serial Cópia imutável do registro antes da edição.
     */
    private final Filme original;
    /** Nome do filme ou campo para digitar seu nome.
     * @serial Nome do filme ou campo para digitar seu nome.
     */
    private final JTextField nome=new JTextField(32);
    /** Campo de edição da data no formato brasileiro.
     * @serial Campo de edição da data no formato brasileiro.
     */
    private final JTextField data=new JTextField(10);
    /** Categoria do filme ou campo de filtro por categoria.
     * @serial Categoria do filme ou campo de filtro por categoria.
     */
    private final JTextField categoria=new JTextField(24);
    /** Botão que inicia a atualização validada.
     * @serial Botão que inicia a atualização validada.
     */
    private final JButton salvar=new JButton("Salvar alterações");
    /** Botão que fecha a edição sem gravar.
     * @serial Botão que fecha a edição sem gravar.
     */
    private final JButton cancelar=new JButton("Cancelar");
    /** Mensagem sobre o estado da operação atual.
     * @serial Mensagem sobre o estado da operação atual.
     */
    private final JLabel status=new JLabel("Confira os dados antes de salvar.");
    /** Indica uma gravação em andamento.
     * @serial Indica uma gravação em andamento.
     */
    private boolean ocupado;
    /** Indica que o MySQL confirmou a atualização.
     * @serial Indica que o MySQL confirmou a atualização.
     */
    private boolean atualizado;

    /**
     * Monta uma janela modal com uma cópia dos dados selecionados.
     * @param dono janela de consulta
     * @param filme filme persistido que será editado
     */
    public EditorFilmeDialog(Dialog dono,Filme filme) {
        super(dono,"Cenaflix - Editar filme",true);original=filme;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        nome.setText(filme.getNome());data.setText(filme.getDataLancamento().format(DateTimeFormatter.ofPattern("dd/MM/uuuu")));
        categoria.setText(filme.getCategoria());
        JPanel raiz=new JPanel(new BorderLayout(12,16));raiz.setBorder(BorderFactory.createEmptyBorder(22,22,22,22));
        JPanel campos=new JPanel(new GridLayout(4,2,12,14));
        JTextField id=new JTextField(Integer.toString(filme.getId()));id.setEditable(false);
        adicionar(campos,"Identificação (ID):",id);adicionar(campos,"Nome do filme:",nome);
        adicionar(campos,"Lançamento (DD/MM/AAAA):",data);adicionar(campos,"Categoria:",categoria);
        JPanel botoes=new JPanel();botoes.add(salvar);botoes.add(cancelar);
        JPanel rodape=new JPanel(new BorderLayout(8,12));rodape.add(status,BorderLayout.NORTH);rodape.add(botoes,BorderLayout.SOUTH);
        raiz.add(campos,BorderLayout.CENTER);raiz.add(rodape,BorderLayout.SOUTH);setContentPane(raiz);
        salvar.addActionListener(e->salvar());cancelar.addActionListener(e->dispose());
        getRootPane().setDefaultButton(salvar);
        getRootPane().registerKeyboardAction(e->{if(!ocupado)dispose();},KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();setMinimumSize(getSize());setLocationRelativeTo(dono);
    }
    private static void adicionar(JPanel painel,String titulo,JTextField campo) {
        JLabel rotulo=new JLabel(titulo);rotulo.setLabelFor(campo);painel.add(rotulo);painel.add(campo);
    }
    /** Consulta o valor atual.
     * @return true somente quando a atualização foi confirmada pelo MySQL
     */
    public boolean foiAtualizado() { return atualizado; }
    private void salvar() {
        if(ocupado)return;
        final Filme alterado;
        try {
            Filme validado=Filme.novo(nome.getText(),data.getText(),categoria.getText());
            alterado=new Filme(original.getId(),validado.getNome(),validado.getDataLancamento(),validado.getCategoria());
        } catch(IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Confira os dados",JOptionPane.WARNING_MESSAGE);return;
        }
        ocupar(true);status.setText("Salvando alterações...");
        new SwingWorker<Boolean,Void>() {
            @Override protected Boolean doInBackground() throws Exception {return new FilmeDAO().atualizar(original,alterado);}
            @Override protected void done() {
                ocupar(false);
                try {
                    if(get()) {
                        atualizado=true;
                        JOptionPane.showMessageDialog(EditorFilmeDialog.this,"Alterações salvas no filme ID "+original.getId()+".","Atualização concluída",JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        status.setText("Registro alterado ou removido por outra operação.");salvar.setEnabled(false);
                        JOptionPane.showMessageDialog(EditorFilmeDialog.this,"O registro mudou ou foi removido.\nFeche esta edição e consulte novamente antes de editar.","Atualize a consulta",JOptionPane.WARNING_MESSAGE);
                    }
                } catch(InterruptedException ex) {Thread.currentThread().interrupt();status.setText("Operação interrompida. Consulte novamente.");}
                catch(ExecutionException ex) {
                    LOG.log(Level.WARNING,"Falha na atualização",ex.getCause());status.setText("Atualização não confirmada; dados preservados.");
                    JOptionPane.showMessageDialog(EditorFilmeDialog.this,"Não foi possível confirmar a atualização.\n"+MensagensSql.orientar(ex)+"\nConsulte novamente antes de reenviar.","Atualização não confirmada",JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
    /** Indica uma gravação em andamento.
     * @serial Indica uma gravação em andamento.
     */
    private void ocupar(boolean valor) {
        ocupado=valor;nome.setEnabled(!valor);data.setEnabled(!valor);categoria.setEnabled(!valor);salvar.setEnabled(!valor);cancelar.setEnabled(!valor);
        setDefaultCloseOperation(valor?DO_NOTHING_ON_CLOSE:DISPOSE_ON_CLOSE);
    }
}
