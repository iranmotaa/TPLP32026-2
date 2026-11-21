package org.iran.view;

import org.iran.controller.CredencialController;
import org.iran.controller.ParticipanteController;
import org.iran.dto.credencial.CredencialDTO;
import org.iran.dto.credencial.CredencialResponseDTO;
import org.iran.dto.participante.ParticipanteDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CredencialPanel extends JPanel implements Recarregavel {

    private final CredencialController controller = new CredencialController();
    private final ParticipanteController participanteController = new ParticipanteController();

    private final JComboBox<ParticipanteDTO> cmbParticipante = new JComboBox<>();
    private final JTextField txtCodigo = new JTextField(20);
    private final JComboBox<String> cmbTipo = new JComboBox<>();

    private final DefaultTableModel modelo = ViewUtil.modeloTabela("ID", "Código", "Tipo", "Participante");
    private final JTable tabela = ViewUtil.criarTabela(modelo);
    private final TitledBorder bordaFormulario = BorderFactory.createTitledBorder("Nova credencial");

    // Mesma ordem das linhas da tabela.
    private final List<CredencialDTO> credenciais = new ArrayList<>();
    private Long idSelecionado;

    public CredencialPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        for (String tipo : controller.findTipos()) {
            cmbTipo.addItem(tipo);
        }
        cmbParticipante.setRenderer(ViewUtil.<ParticipanteDTO>renderizador(p -> p.getId() + " - " + p.getNome()));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(bordaFormulario);
        ViewUtil.adicionarLinha(formulario, 0, "Participante:", cmbParticipante);
        ViewUtil.adicionarLinha(formulario, 1, "Código:", txtCodigo);
        ViewUtil.adicionarLinha(formulario, 2, "Tipo:", cmbTipo);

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
        List<CredencialDTO> lista;
        try {
            lista = controller.findAll();
        } catch (RuntimeException e) {
            ViewUtil.erro(this, "Erro ao carregar credenciais: " + e.getMessage());
            return;
        }
        credenciais.clear();
        credenciais.addAll(lista);
        modelo.setRowCount(0);
        for (CredencialDTO c : lista) {
            modelo.addRow(new Object[]{c.getId(), c.getCodigo(), c.getTipo(), c.getParticipanteNome()});
        }

        // Em edição o combo mostra só o dono da credencial; no cadastro, lista quem ainda não tem uma.
        if (idSelecionado == null) {
            carregarParticipantesSemCredencial();
        }
    }

    private void carregarParticipantesSemCredencial() {
        List<ParticipanteDTO> participantes;
        try {
            participantes = participanteController.findAll();
        } catch (RuntimeException e) {
            ViewUtil.erro(this, "Erro ao carregar participantes: " + e.getMessage());
            return;
        }
        cmbParticipante.removeAllItems();
        for (ParticipanteDTO p : participantes) {
            if (p.getCredencialCodigo() == null) {
                cmbParticipante.addItem(p);
            }
        }
        cmbParticipante.setEnabled(true);
    }

    private void salvar() {
        CredencialDTO dto = new CredencialDTO();
        dto.setId(idSelecionado);
        dto.setCodigo(txtCodigo.getText().trim());
        dto.setTipo((String) cmbTipo.getSelectedItem());

        CredencialResponseDTO resposta;
        if (idSelecionado == null) {
            ParticipanteDTO participante = (ParticipanteDTO) cmbParticipante.getSelectedItem();
            dto.setParticipanteId(participante == null ? null : participante.getId());
            resposta = controller.add(dto);
        } else {
            resposta = controller.update(dto);
        }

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
            ViewUtil.info(this, "Selecione uma credencial na tabela para excluir.");
            return;
        }
        if (!ViewUtil.confirmar(this, "Excluir a credencial selecionada? O participante será mantido.")) {
            return;
        }

        CredencialResponseDTO resposta = controller.delete(idSelecionado);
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
        CredencialDTO credencial = credenciais.get(linha);
        idSelecionado = credencial.getId();
        txtCodigo.setText(ViewUtil.texto(credencial.getCodigo()));
        cmbTipo.setSelectedItem(credencial.getTipo());

        // O vínculo com o participante não muda na edição: mostra o dono e trava o combo.
        ParticipanteDTO dono = new ParticipanteDTO();
        dono.setId(credencial.getParticipanteId());
        dono.setNome(credencial.getParticipanteNome());
        cmbParticipante.removeAllItems();
        cmbParticipante.addItem(dono);
        cmbParticipante.setEnabled(false);

        bordaFormulario.setTitle("Editando credencial #" + idSelecionado);
        repaint();
    }

    private void limpar() {
        idSelecionado = null;
        txtCodigo.setText("");
        if (cmbTipo.getItemCount() > 0) {
            cmbTipo.setSelectedIndex(0);
        }
        tabela.clearSelection();
        carregarParticipantesSemCredencial();
        bordaFormulario.setTitle("Nova credencial");
        repaint();
        txtCodigo.requestFocusInWindow();
    }
}
