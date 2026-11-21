package org.iran.controller;

import org.iran.dao.evento.EventoDAO;
import org.iran.dao.evento.JpaEventoDAO;
import org.iran.dao.participante.JpaParticipanteDAO;
import org.iran.dao.participante.ParticipanteDAO;
import org.iran.dto.evento.EventoDTO;
import org.iran.dto.inscricao.InscricaoDTO;
import org.iran.dto.inscricao.InscricaoResponseDTO;
import org.iran.dto.participante.ParticipanteDTO;
import org.iran.mapper.EventoMapper;
import org.iran.mapper.ParticipanteMapper;
import org.iran.model.Evento;
import org.iran.model.Participante;

import java.util.ArrayList;
import java.util.List;

public class InscricaoController {

    private final ParticipanteMapper participanteMapper = new ParticipanteMapper();
    private final EventoMapper eventoMapper = new EventoMapper();
    private final ParticipanteDAO participanteDao = new JpaParticipanteDAO();
    private final EventoDAO eventoDao = new JpaEventoDAO();

    public InscricaoResponseDTO inscrever(InscricaoDTO dto) {
        if (dto.getParticipanteId() == null) {
            return resposta(false, "Falha na Inscrição: participante é obrigatório");
        }
        if (dto.getEventoId() == null) {
            return resposta(false, "Falha na Inscrição: evento é obrigatório");
        }

        try {
            if (participanteDao.buscarPorId(dto.getParticipanteId()) == null) {
                return resposta(false, "Falha na Inscrição: participante não encontrado");
            }
            Evento evento = eventoDao.buscarPorId(dto.getEventoId());
            if (evento == null) {
                return resposta(false, "Falha na Inscrição: evento não encontrado");
            }
            if (participanteDao.estaInscrito(dto.getParticipanteId(), dto.getEventoId())) {
                return resposta(false, "Falha na Inscrição: participante já está inscrito neste evento");
            }

            Integer capacidade = evento.getLocal() == null ? null : evento.getLocal().getCapacidade();
            if (capacidade != null && eventoDao.contarInscritos(evento.getId()) >= capacidade) {
                return resposta(false, "Falha na Inscrição: evento lotado (capacidade do local: " + capacidade + ")");
            }

            participanteDao.inscrever(dto.getParticipanteId(), dto.getEventoId());
            return resposta(true, "Inscrição Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(false, "Falha na Inscrição: " + e.getMessage());
        }
    }

    public InscricaoResponseDTO cancelar(InscricaoDTO dto) {
        if (dto.getParticipanteId() == null || dto.getEventoId() == null) {
            return resposta(false, "Falha no Cancelamento: participante e evento são obrigatórios");
        }

        try {
            if (!participanteDao.estaInscrito(dto.getParticipanteId(), dto.getEventoId())) {
                return resposta(false, "Falha no Cancelamento: participante não está inscrito neste evento");
            }
            participanteDao.cancelarInscricao(dto.getParticipanteId(), dto.getEventoId());
            return resposta(true, "Cancelamento Realizado com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(false, "Falha no Cancelamento: " + e.getMessage());
        }
    }

    public List<ParticipanteDTO> findParticipantesByEvento(Long eventoId) {
        List<ParticipanteDTO> dtos = new ArrayList<>();
        for (Participante participante : eventoDao.listarParticipantes(eventoId)) {
            dtos.add(participanteMapper.entityToDto(participante));
        }
        return dtos;
    }

    public List<EventoDTO> findEventosByParticipante(Long participanteId) {
        List<EventoDTO> dtos = new ArrayList<>();
        for (Evento evento : participanteDao.listarEventos(participanteId)) {
            dtos.add(eventoMapper.entityToDto(evento));
        }
        return dtos;
    }

    private InscricaoResponseDTO resposta(boolean sucesso, String mensagem) {
        InscricaoResponseDTO rdto = new InscricaoResponseDTO();
        rdto.setSucesso(sucesso);
        rdto.setMensagem(mensagem);
        return rdto;
    }
}
