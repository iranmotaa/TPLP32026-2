package org.iran.view;

import org.iran.controller.ParticipanteController;
import org.iran.dto.participante.ParticipanteDTO;
import org.iran.dto.participante.ParticipanteResponseDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ParticipantePanel extends JPanel implements Recarregavel {

    private final ParticipanteController controller = new ParticipanteController();

    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtEmail = new JTextField(25);
    private final JTextField txtTelefone = new JTextField(15);

    private final DefaultTableModel modelo =
            ViewUtil.modeloTabela("ID", "Nome", "E-mail", "Telefone", "Credencial");
    private final JTable tabela = ViewUtil.criarTabela(modelo);
    private final TitledBorder bordaFormulario = BorderFactory.createTitledBorder("Novo participante");

    private Long idSelecionado;

    public ParticipantePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(bordaFormulario);
        ViewUtil.adicionarLinha(formulario, 0, "Nome:", txtNome);
        ViewUtil.adicionarLinha(formulario, 1, "E-mail:", txtEmail);
        ViewUtil.adicionarLinha(formulario, 2, "Telefone:", txtTelefone);

        JButton btnNovo = new JButton("Novo");
        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        btnNovo.addActionListener(e -> limpar());
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selecionar();
            }
        });

        recarregar();
    }

    @Override
    public void recarregar() {
        List<ParticipanteDTO> participantes;
        try {
            participantes = controller.findAll();
        } catch (RuntimeException e) {
            ViewUtil.erro(this, "Erro ao carregar participantes: " + e.getMessage());
            return;
        }
        modelo.setRowCount(0);
        for (ParticipanteDTO p : participantes) {
            modelo.addRow(new Object[]{
                    p.getId(), p.getNome(), p.getEmail(), p.getTelefone(), p.getCredencialCodigo()});
        }
    }

    private void salvar() {
        ParticipanteDTO dto = new ParticipanteDTO();
        dto.setId(idSelecionado);
        dto.setNome(txtNome.getText().trim());
        dto.setEmail(txtEmail.getText().trim());
        dto.setTelefone(txtTelefone.getText().trim());

        ParticipanteResponseDTO resposta = idSelecionado == null ? controller.add(dto) : controller.update(dto);
        if (resposta.getId() == null) {
            ViewUtil.erro(this, resposta.getMensagem());
            return;
        }
        recarregar();
        limpar();
        ViewUtil.info(this, resposta.getMensagem());
    }

    private void excluir() {
        if (idSelecionado == null) {
            ViewUtil.info(this, "Selecione um participante na tabela para excluir.");
            return;
        }
        if (!ViewUtil.confirmar(this,
                "Excluir o participante selecionado? Sua credencial e suas inscrições também serão removidas.")) {
            return;
        }

        ParticipanteResponseDTO resposta = controller.delete(idSelecionado);
        if (resposta.getId() == null) {
            ViewUtil.erro(this, resposta.getMensagem());
            return;
        }
        recarregar();
        limpar();
        ViewUtil.info(this, resposta.getMensagem());
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        idSelecionado = (Long) modelo.getValueAt(linha, 0);
        txtNome.setText(ViewUtil.texto(modelo.getValueAt(linha, 1)));
        txtEmail.setText(ViewUtil.texto(modelo.getValueAt(linha, 2)));
        txtTelefone.setText(ViewUtil.texto(modelo.getValueAt(linha, 3)));
        bordaFormulario.setTitle("Editando participante #" + idSelecionado);
        repaint();
    }

    private void limpar() {
        idSelecionado = null;
        txtNome.setText("");
        txtEmail.setText("");
        txtTelefone.setText("");
        tabela.clearSelection();
        bordaFormulario.setTitle("Novo participante");
        repaint();
        txtNome.requestFocusInWindow();
    }
}
