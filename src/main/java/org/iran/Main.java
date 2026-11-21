package org.iran;

import org.iran.util.JPAUtil;
import org.iran.view.MainFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // mantém o visual padrão do Swing
        }
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        try {
            // Abre uma conexão antes de montar a janela: se db.properties estiver ausente
            // ou o MySQL estiver fora do ar, o erro aparece aqui de forma clara.
            JPAUtil.getEntityManager().close();
            new MainFrame().setVisible(true);
        } catch (RuntimeException | Error e) {
            Throwable causa = e;
            while (causa.getCause() != null) {
                causa = causa.getCause();
            }
            JOptionPane.showMessageDialog(null,
                    "Não foi possível iniciar a aplicação:\n" + causa.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
