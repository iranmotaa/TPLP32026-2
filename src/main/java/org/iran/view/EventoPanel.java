package org.iran.view;

import org.iran.controller.EventoController;
import org.iran.controller.LocalController;
import org.iran.dto.evento.EventoDTO;
import org.iran.dto.evento.EventoResponseDTO;
import org.iran.dto.local.LocalDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EventoPanel extends JPanel implements Recarregavel {

    private final EventoController controller = new EventoController();
    private final LocalController localController = new LocalController();

    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtData = new JTextField(10);
    private final JTextField txtDescricao = new JTextField(25);
    private final JComboBox<LocalDTO> cmbLocal = new JComboBox<>();

    private final DefaultTableModel modelo = ViewUtil.modeloTabela("ID", "Nome", "Data", "Descrição", "Local");
    private final JTable tabela = ViewUtil.criarTabela(modelo);
    private final TitledBorder bordaFormulario = BorderFactory.createTitledBorder("Novo evento");

    // Mesma ordem das linhas da tabela: guarda o DTO completo (inclusive o id do local).
    private final List<EventoDTO> eventos = new ArrayList<>();
    private Long idSelecionado;

    public EventoPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        cmbLocal.setRenderer(ViewUtil.<LocalDTO>renderizador(l -> l.getNome() + " (cap. " + l.getCapacidade() + ")"));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(bordaFormulario);
        ViewUtil.adicionarLinha(formulario, 0, "Nome:", txtNome);
        ViewUtil.adicionarLinha(formulario, 1, "Data (dd/MM/aaaa):", txtData);
        ViewUtil.adicionarLinha(formulario, 2, "Descrição:", txtDescricao);
        ViewUtil.adicionarLinha(formulario, 3, "Local:", cmbLocal);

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
        List<EventoDTO> lista;
        List<LocalDTO> locais;
        try {
            lista = controller.findAll();
            locais = localController.findAll();
        } catch (RuntimeException e) {
            ViewUtil.erro(this, "Erro ao carregar eventos: " + e.getMessage());
            return;
        }

        // Locais podem ter sido cadastrados em outra aba: refaz o combo mantendo a escolha atual.
        LocalDTO escolhido = (LocalDTO) cmbLocal.getSelectedItem();
        cmbLocal.removeAllItems();
        for (LocalDTO local : locais) {
            cmbLocal.addItem(local);
        }
        if (escolhido != null) {
            selecionarLocal(escolhido.getId());
        }

        eventos.clear();
        eventos.addAll(lista);
        modelo.setRowCount(0);
        for (EventoDTO e : lista) {
            modelo.addRow(new Object[]{e.getId(), e.getNome(), e.getData(), e.getDescricao(), e.getLocalNome()});
        }
    }

    private void salvar() {
        LocalDTO local = (LocalDTO) cmbLocal.getSelectedItem();

        EventoDTO dto = new EventoDTO();
        dto.setId(idSelecionado);
        dto.setNome(txtNome.getText().trim());
        dto.setData(txtData.getText().trim());
        dto.setDescricao(txtDescricao.getText().trim());
        dto.setLocalId(local == null ? null : local.getId());

        EventoResponseDTO resposta = idSelecionado == null ? controller.add(dto) : controller.update(dto);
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
            ViewUtil.info(this, "Selecione um evento na tabela para excluir.");
            return;
        }
        if (!ViewUtil.confirmar(this, "Excluir o evento selecionado? As inscrições dele também serão canceladas.")) {
            return;
        }

        EventoResponseDTO resposta = controller.delete(idSelecionado);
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
        EventoDTO evento = eventos.get(linha);
        idSelecionado = evento.getId();
        txtNome.setText(ViewUtil.texto(evento.getNome()));
        txtData.setText(ViewUtil.texto(evento.getData()));
        txtDescricao.setText(ViewUtil.texto(evento.getDescricao()));
        selecionarLocal(evento.getLocalId());
        bordaFormulario.setTitle("Editando evento #" + idSelecionado);
        repaint();
    }

    private void selecionarLocal(Long localId) {
        for (int i = 0; i < cmbLocal.getItemCount(); i++) {
            if (cmbLocal.getItemAt(i).getId().equals(localId)) {
                cmbLocal.setSelectedIndex(i);
                return;
            }
        }
    }

    private void limpar() {
        idSelecionado = null;
        txtNome.setText("");
        txtData.setText("");
        txtDescricao.setText("");
        if (cmbLocal.getItemCount() > 0) {
            cmbLocal.setSelectedIndex(0);
        }
        tabela.clearSelection();
        bordaFormulario.setTitle("Novo evento");
        repaint();
        txtNome.requestFocusInWindow();
    }
}
