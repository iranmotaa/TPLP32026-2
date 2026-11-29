package org.iran;

import org.iran.util.JPAUtil;
import org.iran.view.GerenciamentoEventosFrame;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        try {
            JPAUtil.getEntityManager().close();
            GerenciamentoEventosFrame view = new GerenciamentoEventosFrame();
            view.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    JPAUtil.close();
                }
            });
            view.setVisible(true);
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
