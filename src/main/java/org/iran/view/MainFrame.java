package org.iran.view;

import org.iran.util.JPAUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Sistema de Gerenciamento de Eventos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Eventos", new EventoPanel());
        abas.addTab("Locais", new LocalPanel());
        abas.addTab("Participantes", new ParticipantePanel());
        abas.addTab("Credenciais", new CredencialPanel());
        abas.addTab("Inscrições", new InscricaoPanel());

        // Ao trocar de aba, recarrega os dados dela (podem ter mudado em outra aba).
        abas.addChangeListener(e -> {
            Component aba = abas.getSelectedComponent();
            if (aba instanceof Recarregavel recarregavel) {
                recarregavel.recarregar();
            }
        });

        add(abas, BorderLayout.CENTER);
        setSize(900, 600);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                JPAUtil.close();
            }
        });
    }
}
