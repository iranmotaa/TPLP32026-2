package org.iran.view;

import org.iran.controller.EventoController;
import org.iran.controller.InscricaoController;
import org.iran.controller.ParticipanteController;
import org.iran.dto.evento.EventoDTO;
import org.iran.dto.inscricao.InscricaoDTO;
import org.iran.dto.inscricao.InscricaoResponseDTO;
import org.iran.dto.participante.ParticipanteDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InscricaoPanel extends JPanel implements Recarregavel {

    private final InscricaoController controller = new InscricaoController();
    private final ParticipanteController participanteController = new ParticipanteController();
    private final EventoController eventoController = new EventoController();

    private final JComboBox<ParticipanteDTO> cmbParticipante = new JComboBox<>();
    private final JComboBox<EventoDTO> cmbEvento = new JComboBox<>();

    private final DefaultTableModel modeloInscritos =
            ViewUtil.modeloTabela("ID", "Nome", "E-mail", "Credencial");
    private final DefaultTableModel modeloEventos =
            ViewUtil.modeloTabela("ID", "Nome", "Data", "Local");
    private final TitledBorder bordaInscritos = BorderFactory.createTitledBorder("Participantes inscritos no evento");
    private final TitledBorder bordaEventos = BorderFactory.createTitledBorder("Eventos do participante");

    // Evita recarregar as tabelas várias vezes enquanto os combos estão sendo preenchidos.
    private boolean carregando;

    public InscricaoPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        cmbParticipante.setRenderer(ViewUtil.<ParticipanteDTO>renderizador(p -> p.getId() + " - " + p.getNome()));
        cmbEvento.setRenderer(ViewUtil.<EventoDTO>renderizador(
                e -> e.getId() + " - " + e.getNome() + " (" + e.getData() + ")"));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Inscrição"));
        ViewUtil.adicionarLinha(formulario, 0, "Participante:", cmbParticipante);
        ViewUtil.adicionarLinha(formulario, 1, "Evento:", cmbEvento);

        JButton btnInscrever = new JButton("Inscrever");
        JButton btnCancelar = new JButton("Cancelar inscrição");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnInscrever);
        botoes.add(btnCancelar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        JScrollPane scrollInscritos = new JScrollPane(ViewUtil.criarTabela(modeloInscritos));
        scrollInscritos.setBorder(bordaInscritos);
        JScrollPane scrollEventos = new JScrollPane(ViewUtil.criarTabela(modeloEventos));
        scrollEventos.setBorder(bordaEventos);

        JPanel listas = new JPanel(new GridLayout(1, 2, 8, 8));
        listas.add(scrollInscritos);
        listas.add(scrollEventos);

        add(topo, BorderLayout.NORTH);
        add(listas, BorderLayout.CENTER);

        btnInscrever.addActionListener(e -> inscrever());
        btnCancelar.addActionListener(e -> cancelar());
        cmbEvento.addActionListener(e -> {
            if (!carregando) {
                atualizarInscritos();
            }
        });
        cmbParticipante.addActionListener(e -> {
            if (!carregando) {
                atualizarEventos();
            }
        });

        recarregar();
    }

    @Override
    public void recarregar() {
        List<ParticipanteDTO> participantes;
        List<EventoDTO> eventos;
        try {
            participantes = participanteController.findAll();
            eventos = eventoController.findAll();
        } catch (RuntimeException e) {
            ViewUtil.erro(this, "Erro ao carregar dados: " + e.getMessage());
            return;
        }

        ParticipanteDTO participanteAnterior = (ParticipanteDTO) cmbParticipante.getSelectedItem();
        EventoDTO eventoAnterior = (EventoDTO) cmbEvento.getSelectedItem();

        carregando = true;
        cmbParticipante.removeAllItems();
        for (ParticipanteDTO p : participantes) {
            cmbParticipante.addItem(p);
            if (participanteAnterior != null && p.getId().equals(participanteAnterior.getId())) {
                cmbParticipante.setSelectedItem(p);
            }
        }
        cmbEvento.removeAllItems();
        for (EventoDTO e : eventos) {
            cmbEvento.addItem(e);
            if (eventoAnterior != null && e.getId().equals(eventoAnterior.getId())) {
                cmbEvento.setSelectedItem(e);
            }
        }
        carregando = false;

        atualizarInscritos();
        atualizarEventos();
    }

    private void inscrever() {
        InscricaoDTO dto = montarDto();
        if (dto == null) {
            return;
        }
        InscricaoResponseDTO resposta = controller.inscrever(dto);
        if (!resposta.isSucesso()) {
            ViewUtil.erro(this, resposta.getMensagem());
            return;
        }
        atualizarInscritos();
        atualizarEventos();
        ViewUtil.info(this, resposta.getMensagem());
    }

    private void cancelar() {
        InscricaoDTO dto = montarDto();
        if (dto == null) {
            return;
        }
        InscricaoResponseDTO resposta = controller.cancelar(dto);
        if (!resposta.isSucesso()) {
            ViewUtil.erro(this, resposta.getMensagem());
            return;
        }
        atualizarInscritos();
        atualizarEventos();
        ViewUtil.info(this, resposta.getMensagem());
    }

    private InscricaoDTO montarDto() {
        ParticipanteDTO participante = (ParticipanteDTO) cmbParticipante.getSelectedItem();
        EventoDTO evento = (EventoDTO) cmbEvento.getSelectedItem();
        if (participante == null || evento == null) {
            ViewUtil.erro(this, "Selecione um participante e um evento.");
            return null;
        }
        InscricaoDTO dto = new InscricaoDTO();
        dto.setParticipanteId(participante.getId());
        dto.setEventoId(evento.getId());
        return dto;
    }

    /** Lista os participantes inscritos no evento escolhido no combo. */
    private void atualizarInscritos() {
        modeloInscritos.setRowCount(0);
        EventoDTO evento = (EventoDTO) cmbEvento.getSelectedItem();
        if (evento == null) {
            bordaInscritos.setTitle("Participantes inscritos no evento");
            repaint();
            return;
        }
        try {
            List<ParticipanteDTO> inscritos = controller.findParticipantesByEvento(evento.getId());
            for (ParticipanteDTO p : inscritos) {
                modeloInscritos.addRow(new Object[]{p.getId(), p.getNome(), p.getEmail(), p.getCredencialCodigo()});
            }
            bordaInscritos.setTitle("Participantes inscritos em \"" + evento.getNome() + "\": " + inscritos.size());
        } catch (RuntimeException e) {
            ViewUtil.erro(this, "Erro ao listar inscritos: " + e.getMessage());
        }
        repaint();
    }

    /** Lista os eventos em que o participante escolhido no combo está inscrito. */
    private void atualizarEventos() {
        modeloEventos.setRowCount(0);
        ParticipanteDTO participante = (ParticipanteDTO) cmbParticipante.getSelectedItem();
        if (participante == null) {
            bordaEventos.setTitle("Eventos do participante");
            repaint();
            return;
        }
        try {
            List<EventoDTO> eventos = controller.findEventosByParticipante(participante.getId());
            for (EventoDTO e : eventos) {
                modeloEventos.addRow(new Object[]{e.getId(), e.getNome(), e.getData(), e.getLocalNome()});
            }
            bordaEventos.setTitle("Eventos de " + participante.getNome() + ": " + eventos.size());
        } catch (RuntimeException e) {
            ViewUtil.erro(this, "Erro ao listar eventos: " + e.getMessage());
        }
        repaint();
    }
}
