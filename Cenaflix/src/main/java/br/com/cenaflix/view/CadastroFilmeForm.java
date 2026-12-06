package br.com.cenaflix.view;

import br.com.cenaflix.dao.FilmeDAO;
import br.com.cenaflix.model.Filme;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

/** Cadastro baseado no wireframe da Atividade 01 e no banco original fornecido. */
public final class CadastroFilmeForm extends javax.swing.JFrame {
    private static final long serialVersionUID=1L;
    private static final Logger LOG=Logger.getLogger(CadastroFilmeForm.class.getName());
    /** Item de menu que abre a consulta e manutenção de filmes.
     * @serial Item de menu que abre a consulta e manutenção de filmes.
     */
    private javax.swing.JMenuItem itemCatalogo;
    /** Monta o cadastro conforme o wireframe, com acesso ao CRUD pelo menu Filmes. */
    public CadastroFilmeForm() {
        initComponents();
        configurarData();
        configurarFerramentas();
        lblNome.setLabelFor(txtNome); lblData.setLabelFor(txtData);
        lblCategoria.setLabelFor(txtCategoria); lblId.setLabelFor(txtId);
        txtId.setToolTipText("Somente leitura: identificação gerada por AUTO_INCREMENT.");
        txtNome.setToolTipText("Nome do filme: até 150 caracteres.");
        txtCategoria.setToolTipText("Categoria: texto livre de até 100 caracteres.");
        getRootPane().setDefaultButton(btnSalvar);
        btnSalvar.setMnemonic('C'); btnLimpar.setMnemonic('L');
        setLocationRelativeTo(null);
        txtNome.requestFocusInWindow();
    }
    private void configurarData() {
        try {
            javax.swing.text.MaskFormatter mascara=new javax.swing.text.MaskFormatter("##/##/####");
            mascara.setPlaceholderCharacter('_');
            txtData.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(mascara));
            txtData.setFocusLostBehavior(javax.swing.JFormattedTextField.PERSIST);
            txtData.setValue(null);
        } catch(java.text.ParseException ex) { throw new IllegalStateException("Formato de data inválido.",ex); }
    }
    private void configurarFerramentas() {
        javax.swing.JMenuBar barra=new javax.swing.JMenuBar();
        javax.swing.JMenu ferramentas=new javax.swing.JMenu("Filmes");
        itemCatalogo=new javax.swing.JMenuItem("Consultar, editar e excluir filmes");
        itemCatalogo.addActionListener(e->new CatalogoDialog(this).setVisible(true));
        ferramentas.add(itemCatalogo); barra.add(ferramentas); setJMenuBar(barra);
        pack();
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    /** Rótulo da marca Cenaflix.
     * @serial Rótulo da marca Cenaflix.
     */
    private void initComponents() {
        lblMarca=new javax.swing.JLabel();
        lblTitulo=new javax.swing.JLabel();
        lblNome=new javax.swing.JLabel();
        txtNome=new javax.swing.JTextField();
        lblData=new javax.swing.JLabel();
        txtData=new javax.swing.JFormattedTextField();
        lblCategoria=new javax.swing.JLabel();
        txtCategoria=new javax.swing.JTextField();
        btnSalvar=new javax.swing.JButton();
        btnLimpar=new javax.swing.JButton();
        lblId=new javax.swing.JLabel();
        txtId=new javax.swing.JTextField();
        lblStatus=new javax.swing.JLabel();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Cenaflix - Cadastro de filme");
        setMinimumSize(new java.awt.Dimension(900, 640));
        getContentPane().setBackground(new java.awt.Color(255,250,250));
        lblMarca.setFont(new java.awt.Font("Segoe UI",0,52));
        lblMarca.setText("CENAFLIX");
        lblMarca.setOpaque(true);
        lblMarca.setBackground(new java.awt.Color(216,216,216));
        lblMarca.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setFont(new java.awt.Font("Segoe UI",0,29));
        lblTitulo.setText("<html><u>CADASTRO DE FILME</u></html>");
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNome.setFont(new java.awt.Font("Segoe UI",0,21));
        lblNome.setText("Nome do Filme:");
        txtNome.setFont(new java.awt.Font("Segoe UI",0,21));
        txtNome.setBackground(new java.awt.Color(216,216,216));
        txtNome.setBorder(javax.swing.BorderFactory.createEmptyBorder(6,10,6,10));
        lblData.setFont(new java.awt.Font("Segoe UI",0,21));
        lblData.setText("Data de Lançamento:");
        txtData.setFont(new java.awt.Font("Segoe UI",0,21));
        txtData.setBackground(new java.awt.Color(216,216,216));
        txtData.setBorder(javax.swing.BorderFactory.createEmptyBorder(6,10,6,10));
        lblCategoria.setFont(new java.awt.Font("Segoe UI",0,21));
        lblCategoria.setText("Categoria:");
        txtCategoria.setFont(new java.awt.Font("Segoe UI",0,21));
        txtCategoria.setBackground(new java.awt.Color(216,216,216));
        txtCategoria.setBorder(javax.swing.BorderFactory.createEmptyBorder(6,10,6,10));
        btnSalvar.setFont(new java.awt.Font("Segoe UI",0,27));
        btnSalvar.setText("Cadastrar");
        btnSalvar.setBackground(new java.awt.Color(216,216,216));
        btnSalvar.addActionListener(evt->btnSalvarActionPerformed(evt));
        btnLimpar.setFont(new java.awt.Font("Segoe UI",0,27));
        btnLimpar.setText("Limpar");
        btnLimpar.setBackground(new java.awt.Color(216,216,216));
        btnLimpar.addActionListener(evt->btnLimparActionPerformed(evt));
        lblId.setFont(new java.awt.Font("Segoe UI",0,12));
        lblId.setText("Identificação (ID):");
        txtId.setFont(new java.awt.Font("Segoe UI",0,13));
        txtId.setBackground(new java.awt.Color(216,216,216));
        txtId.setBorder(javax.swing.BorderFactory.createEmptyBorder(6,10,6,10));
        txtId.setEditable(false);
        txtId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        lblStatus.setFont(new java.awt.Font("Segoe UI",0,12));
        lblStatus.setText("O ID será gerado pelo banco de dados.");
        javax.swing.GroupLayout layout=new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup().addGap(28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblMarca,javax.swing.GroupLayout.PREFERRED_SIZE,290,javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTitulo)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblNome).addComponent(lblData).addComponent(lblCategoria))
                        .addGap(20)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNome,320,560,Short.MAX_VALUE)
                            .addComponent(txtData,320,560,Short.MAX_VALUE)
                            .addComponent(txtCategoria,320,560,Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSalvar,javax.swing.GroupLayout.PREFERRED_SIZE,220,javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(48)
                        .addComponent(btnLimpar,javax.swing.GroupLayout.PREFERRED_SIZE,170,javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblId).addGap(8)
                        .addComponent(txtId,javax.swing.GroupLayout.PREFERRED_SIZE,84,javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18).addComponent(lblStatus,0,javax.swing.GroupLayout.DEFAULT_SIZE,Short.MAX_VALUE)))
                .addGap(28)));
        layout.setVerticalGroup(layout.createSequentialGroup().addGap(16)
            .addComponent(lblMarca,javax.swing.GroupLayout.PREFERRED_SIZE,72,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(16)
            .addComponent(lblTitulo,javax.swing.GroupLayout.PREFERRED_SIZE,40,javax.swing.GroupLayout.PREFERRED_SIZE).addGap(24)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblNome).addComponent(txtNome,javax.swing.GroupLayout.PREFERRED_SIZE,48,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(16)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblData).addComponent(txtData,javax.swing.GroupLayout.PREFERRED_SIZE,48,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(16)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblCategoria).addComponent(txtCategoria,javax.swing.GroupLayout.PREFERRED_SIZE,48,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(24)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(btnSalvar,javax.swing.GroupLayout.PREFERRED_SIZE,52,javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnLimpar,javax.swing.GroupLayout.PREFERRED_SIZE,52,javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(16)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(lblId).addComponent(txtId,javax.swing.GroupLayout.PREFERRED_SIZE,26,javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(lblStatus)).addGap(16));
        pack();
    }// </editor-fold>//GEN-END:initComponents
    private void btnSalvarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalvarActionPerformed
        final Filme filme;
        try { filme=Filme.novo(txtNome.getText(),txtData.getText(),txtCategoria.getText()); }
        catch(IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Confira os dados",JOptionPane.WARNING_MESSAGE);return;
        }
        alterarEdicao(false); lblStatus.setText("Cadastrando filme...");
        new SwingWorker<Integer,Void>() {
            @Override protected Integer doInBackground() throws SQLException { return new FilmeDAO().cadastrar(filme); }
            @Override protected void done() {
                alterarEdicao(true);
                try {
                    int id=get(); txtId.setText(Integer.toString(id));
                    lblStatus.setText("Filme cadastrado com sucesso.");
                    JOptionPane.showMessageDialog(CadastroFilmeForm.this,
                            "Filme cadastrado com sucesso!\nIdentificação gerada: "+id,
                            "Cadastro concluído",JOptionPane.INFORMATION_MESSAGE);
                    limparEntradas();
                } catch(InterruptedException ex) {
                    Thread.currentThread().interrupt();lblStatus.setText("Verificação interrompida. Consulte o banco.");
                } catch(ExecutionException ex) {
                    LOG.log(Level.WARNING,"Falha ao cadastrar filme",ex.getCause());
                    lblStatus.setText("Cadastro não confirmado. Os campos foram preservados.");
                    JOptionPane.showMessageDialog(CadastroFilmeForm.this,
                            "Não foi possível confirmar o cadastro.\nVerifique o MySQL e o arquivo db.properties.\n"
                            +"Consulte o banco antes de tentar novamente.","Cadastro não confirmado",JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnSalvarActionPerformed
    private void btnLimparActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparActionPerformed
        limparEntradas();txtId.setText("");lblStatus.setText("O ID será gerado pelo banco de dados.");
    }//GEN-LAST:event_btnLimparActionPerformed
    private void limparEntradas() {
        txtNome.setText("");txtData.setValue(null);txtCategoria.setText("");txtNome.requestFocusInWindow();
    }
    private void alterarEdicao(boolean habilitar) {
        txtNome.setEnabled(habilitar);txtData.setEnabled(habilitar);txtCategoria.setEnabled(habilitar);
        btnSalvar.setEnabled(habilitar);btnLimpar.setEnabled(habilitar);itemCatalogo.setEnabled(habilitar);
        setDefaultCloseOperation(habilitar ? javax.swing.WindowConstants.EXIT_ON_CLOSE : javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    /** Rótulo da marca Cenaflix.
     * @serial Rótulo da marca Cenaflix.
     */
    private javax.swing.JLabel lblMarca;
    /** Título da tela de cadastro.
     * @serial Título da tela de cadastro.
     */
    private javax.swing.JLabel lblTitulo;
    /** Rótulo do nome do filme.
     * @serial Rótulo do nome do filme.
     */
    private javax.swing.JLabel lblNome;
    /** Campo para cadastrar o nome do filme.
     * @serial Campo para cadastrar o nome do filme.
     */
    private javax.swing.JTextField txtNome;
    /** Rótulo da data de lançamento.
     * @serial Rótulo da data de lançamento.
     */
    private javax.swing.JLabel lblData;
    /** Campo com máscara para a data.
     * @serial Campo com máscara para a data.
     */
    private javax.swing.JFormattedTextField txtData;
    /** Rótulo da categoria.
     * @serial Rótulo da categoria.
     */
    private javax.swing.JLabel lblCategoria;
    /** Campo para cadastrar a categoria.
     * @serial Campo para cadastrar a categoria.
     */
    private javax.swing.JTextField txtCategoria;
    /** Botão de cadastro de filme.
     * @serial Botão de cadastro de filme.
     */
    private javax.swing.JButton btnSalvar;
    /** Botão de limpeza dos campos.
     * @serial Botão de limpeza dos campos.
     */
    private javax.swing.JButton btnLimpar;
    /** Rótulo da identificação automática.
     * @serial Rótulo da identificação automática.
     */
    private javax.swing.JLabel lblId;
    /** Campo não editável do ID gerado.
     * @serial Campo não editável do ID gerado.
     */
    private javax.swing.JTextField txtId;
    /** Mensagem do resultado do cadastro.
     * @serial Mensagem do resultado do cadastro.
     */
    private javax.swing.JLabel lblStatus;
    // End of variables declaration//GEN-END:variables
}
