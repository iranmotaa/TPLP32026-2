package org.iran.controller;

import org.iran.dao.evento.EventoDAO;
import org.iran.dao.evento.JpaEventoDAO;
import org.iran.dao.local.JpaLocalDAO;
import org.iran.dao.local.LocalDAO;
import org.iran.dto.evento.EventoDTO;
import org.iran.dto.evento.EventoResponseDTO;
import org.iran.mapper.EventoMapper;
import org.iran.model.Evento;
import org.iran.model.Local;

import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class EventoController {

    private final EventoMapper mapper = new EventoMapper();
    private final EventoDAO dao = new JpaEventoDAO();
    private final LocalDAO localDao = new JpaLocalDAO();

    public EventoResponseDTO add(EventoDTO dto) {
        return salvar(dto, false);
    }

    public EventoResponseDTO update(EventoDTO dto) {
        return salvar(dto, true);
    }

    private EventoResponseDTO salvar(EventoDTO dto, boolean alteracao) {
        String falha = alteracao ? "Falha na Alteração: " : "Falha na Inserção: ";

        if (alteracao && dto.getId() == null) {
            return resposta(null, falha + "id é obrigatório");
        }

        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, falha + erro);
        }

        try {
            Local local = localDao.buscarPorId(dto.getLocalId());
            if (local == null) {
                return resposta(null, falha + "local não encontrado");
            }
            if (alteracao && dao.buscarPorId(dto.getId()) == null) {
                return resposta(null, falha + "evento não encontrado");
            }

            Evento evento = mapper.dtoToEntity(dto);
            evento.setLocal(local);

            if (alteracao) {
                dao.alterar(evento);
                return resposta(evento, "Alteração Realizada com Sucesso!");
            }
            dao.inserir(evento);
            return resposta(evento, "Inserção Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, falha + e.getMessage());
        }
    }

    public EventoResponseDTO delete(Long id) {
        try {
            if (id == null || dao.buscarPorId(id) == null) {
                return resposta(null, "Falha na Exclusão: evento não encontrado");
            }
            dao.excluir(id);
            EventoResponseDTO rdto = new EventoResponseDTO();
            rdto.setId(id);
            rdto.setMensagem("Exclusão Realizada com Sucesso!");
            return rdto;
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Exclusão: " + e.getMessage());
        }
    }

    public EventoDTO findById(Long id) {
        Evento evento = dao.buscarPorId(id);
        return evento == null ? null : mapper.entityToDto(evento);
    }

    public List<EventoDTO> findAll() {
        List<EventoDTO> dtos = new ArrayList<>();
        for (Evento evento : dao.listarTodos()) {
            dtos.add(mapper.entityToDto(evento));
        }
        return dtos;
    }

    private String validar(EventoDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            return "nome é obrigatório";
        }
        if (dto.getData() == null || dto.getData().isBlank()) {
            return "data é obrigatória";
        }
        try {
            java.time.LocalDate.parse(dto.getData(), EventoMapper.FORMATO_DATA);
        } catch (DateTimeParseException e) {
            return "data inválida (use dd/MM/yyyy)";
        }
        if (dto.getLocalId() == null) {
            return "local é obrigatório";
        }
        return null;
    }

    private EventoResponseDTO resposta(Evento evento, String mensagem) {
        EventoResponseDTO rdto = evento == null ? new EventoResponseDTO() : mapper.entityToResponseDto(evento);
        rdto.setMensagem(mensagem);
        return rdto;
    }
}
