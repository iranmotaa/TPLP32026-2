package org.iran.controller;

import org.iran.dao.evento.EventoDAO;
import org.iran.dao.evento.JpaEventoDAO;
import org.iran.dao.participante.JpaParticipanteDAO;
import org.iran.dao.participante.ParticipanteDAO;
import org.iran.dto.InscricaoDTO;
import org.iran.dto.InscricaoResponseDTO;
import org.iran.mapper.InscricaoMapper;
import org.iran.model.Evento;
import org.iran.model.Participante;

import java.util.ArrayList;
import java.util.List;

public class InscricaoController {

    private final InscricaoMapper mapper = new InscricaoMapper();
    private final ParticipanteDAO participanteDao = new JpaParticipanteDAO();
    private final EventoDAO eventoDao = new JpaEventoDAO();

    public InscricaoResponseDTO inscrever(InscricaoDTO dto) {
        if (dto.getIdParticipante() == null) {
            return resposta(false, "Falha na Inscrição: participante é obrigatório");
        }
        if (dto.getIdEvento() == null) {
            return resposta(false, "Falha na Inscrição: evento é obrigatório");
        }

        try {
            if (participanteDao.buscarPorId(dto.getIdParticipante()) == null) {
                return resposta(false, "Falha na Inscrição: participante não encontrado");
            }
            Evento evento = eventoDao.buscarPorId(dto.getIdEvento());
            if (evento == null) {
                return resposta(false, "Falha na Inscrição: evento não encontrado");
            }
            if (participanteDao.estaInscrito(dto.getIdParticipante(), dto.getIdEvento())) {
                return resposta(false, "Falha na Inscrição: participante já está inscrito neste evento");
            }

            Integer capacidade = evento.getLocal() == null ? null : evento.getLocal().getCapacidade();
            if (capacidade != null && eventoDao.contarInscritos(evento.getId()) >= capacidade) {
                return resposta(false, "Falha na Inscrição: evento lotado (capacidade do local: " + capacidade + ")");
            }

            participanteDao.inscrever(dto.getIdParticipante(), dto.getIdEvento());
            return resposta(true, "Inscrição Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(false, "Falha na Inscrição: " + e.getMessage());
        }
    }

    public InscricaoResponseDTO cancelar(InscricaoDTO dto) {
        if (dto.getIdParticipante() == null || dto.getIdEvento() == null) {
            return resposta(false, "Falha no Cancelamento: participante e evento são obrigatórios");
        }

        try {
            if (!participanteDao.estaInscrito(dto.getIdParticipante(), dto.getIdEvento())) {
                return resposta(false, "Falha no Cancelamento: participante não está inscrito neste evento");
            }
            participanteDao.cancelarInscricao(dto.getIdParticipante(), dto.getIdEvento());
            return resposta(true, "Cancelamento Realizado com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(false, "Falha no Cancelamento: " + e.getMessage());
        }
    }

    public List<InscricaoResponseDTO> getAll() {
        List<InscricaoResponseDTO> dtos = new ArrayList<>();
        for (Participante participante : participanteDao.listarComInscricoes()) {
            for (Evento evento : participante.getEventos()) {
                dtos.add(mapper.entityToDto(evento, participante));
            }
        }
        return dtos;
    }

    public List<InscricaoResponseDTO> listarPorEvento(long idEvento) {
        List<InscricaoResponseDTO> dtos = new ArrayList<>();
        Evento evento = eventoDao.buscarPorId(idEvento);
        if (evento != null) {
            for (Participante participante : eventoDao.listarParticipantes(idEvento)) {
                dtos.add(mapper.entityToDto(evento, participante));
            }
        }
        return dtos;
    }

    public List<InscricaoResponseDTO> listarPorParticipante(long idParticipante) {
        List<InscricaoResponseDTO> dtos = new ArrayList<>();
        Participante participante = participanteDao.buscarPorId(idParticipante);
        if (participante != null) {
            for (Evento evento : participanteDao.listarEventos(idParticipante)) {
                dtos.add(mapper.entityToDto(evento, participante));
            }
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
