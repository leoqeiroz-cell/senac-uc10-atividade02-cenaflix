package br.com.cenaflix;

import br.com.cenaflix.view.CadastroFilmeForm;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ponto de entrada da aplicação desktop Cenaflix. */
public final class Main {
    private Main() { }
    /**
     * Inicia a janela de cadastro na thread de eventos do Swing.
     * @param args argumentos de linha de comando, atualmente não utilizados
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ex) { /* O visual padrão Swing permanece disponível. */ }
            new CadastroFilmeForm().setVisible(true);
        });
    }
}
