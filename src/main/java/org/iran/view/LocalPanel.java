package org.iran.view;

import org.iran.controller.LocalController;
import org.iran.dto.local.LocalDTO;
import org.iran.dto.local.LocalResponseDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LocalPanel extends JPanel implements Recarregavel {

    private final LocalController controller = new LocalController();

    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtCapacidade = new JTextField(10);
    private final JTextField txtEndereco = new JTextField(25);

    private final DefaultTableModel modelo = ViewUtil.modeloTabela("ID", "Nome", "Capacidade", "Endereço");
    private final JTable tabela = ViewUtil.criarTabela(modelo);
    private final TitledBorder bordaFormulario = BorderFactory.createTitledBorder("Novo local");

    private Long idSelecionado;

    public LocalPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(bordaFormulario);
        ViewUtil.adicionarLinha(formulario, 0, "Nome:", txtNome);
        ViewUtil.adicionarLinha(formulario, 1, "Capacidade:", txtCapacidade);
        ViewUtil.adicionarLinha(formulario, 2, "Endereço:", txtEndereco);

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
        List<LocalDTO> locais;
        try {
            locais = controller.findAll();
        } catch (RuntimeException e) {
            ViewUtil.erro(this, "Erro ao carregar locais: " + e.getMessage());
            return;
        }
        modelo.setRowCount(0);
        for (LocalDTO l : locais) {
            modelo.addRow(new Object[]{l.getId(), l.getNome(), l.getCapacidade(), l.getEndereco()});
        }
    }

    private void salvar() {
        LocalDTO dto = new LocalDTO();
        dto.setId(idSelecionado);
        dto.setNome(txtNome.getText().trim());
        dto.setEndereco(txtEndereco.getText().trim());

        String capacidade = txtCapacidade.getText().trim();
        if (!capacidade.isEmpty()) {
            try {
                dto.setCapacidade(Integer.parseInt(capacidade));
            } catch (NumberFormatException e) {
                ViewUtil.erro(this, "A capacidade deve ser um número inteiro.");
                return;
            }
        }

        LocalResponseDTO resposta = idSelecionado == null ? controller.add(dto) : controller.update(dto);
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
            ViewUtil.info(this, "Selecione um local na tabela para excluir.");
            return;
        }
        if (!ViewUtil.confirmar(this, "Excluir o local selecionado?")) {
            return;
        }

        LocalResponseDTO resposta = controller.delete(idSelecionado);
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
        txtNome.setText(String.valueOf(modelo.getValueAt(linha, 1)));
        txtCapacidade.setText(String.valueOf(modelo.getValueAt(linha, 2)));
        Object endereco = modelo.getValueAt(linha, 3);
        txtEndereco.setText(endereco == null ? "" : endereco.toString());
        bordaFormulario.setTitle("Editando local #" + idSelecionado);
        repaint();
    }

    private void limpar() {
        idSelecionado = null;
        txtNome.setText("");
        txtCapacidade.setText("");
        txtEndereco.setText("");
        tabela.clearSelection();
        bordaFormulario.setTitle("Novo local");
        repaint();
        txtNome.requestFocusInWindow();
    }
}
