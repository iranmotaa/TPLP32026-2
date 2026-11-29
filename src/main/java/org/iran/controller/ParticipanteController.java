package org.iran.controller;

import org.iran.dao.participante.JpaParticipanteDAO;
import org.iran.dao.participante.ParticipanteDAO;
import org.iran.dto.ParticipanteDTO;
import org.iran.dto.ParticipanteResponseDTO;
import org.iran.mapper.ParticipanteMapper;
import org.iran.model.Participante;

import java.util.ArrayList;
import java.util.List;

public class ParticipanteController {

    private final ParticipanteMapper mapper = new ParticipanteMapper();
    private final ParticipanteDAO dao = new JpaParticipanteDAO();

    public ParticipanteResponseDTO add(ParticipanteDTO dto) {
        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, false, "Falha na Inserção: " + erro);
        }

        try {
            Participante participante = mapper.dtoToEntity(dto);
            dao.inserir(participante);
            return resposta(participante, true, "Inserção Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, false, "Falha na Inserção: " + e.getMessage());
        }
    }

    public ParticipanteResponseDTO update(ParticipanteDTO dto) {
        if (dto.getId() == null) {
            return resposta(null, false, "Falha na Alteração: id é obrigatório");
        }
        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, false, "Falha na Alteração: " + erro);
        }

        try {
            Participante participante = dao.buscarPorId(dto.getId());
            if (participante == null) {
                return resposta(null, false, "Falha na Alteração: participante não encontrado");
            }

            mapper.copiarDados(dto, participante);
            dao.alterar(participante);
            return resposta(participante, true, "Alteração Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, false, "Falha na Alteração: " + e.getMessage());
        }
    }

    public ParticipanteResponseDTO remove(long id) {
        try {
            if (dao.buscarPorId(id) == null) {
                return resposta(null, false, "Falha na Exclusão: participante não encontrado");
            }
            dao.excluir(id);
            ParticipanteResponseDTO rdto = resposta(null, true, "Exclusão Realizada com Sucesso!");
            rdto.setId(id);
            return rdto;
        } catch (RuntimeException e) {
            return resposta(null, false, "Falha na Exclusão: " + e.getMessage());
        }
    }

    public ParticipanteResponseDTO getById(long id) {
        Participante participante = dao.buscarPorId(id);
        return participante == null ? null : mapper.entityToDto(participante);
    }

    public List<ParticipanteResponseDTO> getAll() {
        List<ParticipanteResponseDTO> dtos = new ArrayList<>();
        for (Participante participante : dao.listarTodos()) {
            dtos.add(mapper.entityToDto(participante));
        }
        return dtos;
    }

    private String validar(ParticipanteDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            return "nome é obrigatório";
        }
        if (dto.getEmail() == null || !dto.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "e-mail inválido";
        }
        return null;
    }

    private ParticipanteResponseDTO resposta(Participante participante, boolean sucesso, String mensagem) {
        ParticipanteResponseDTO rdto = participante == null ? new ParticipanteResponseDTO() : mapper.entityToDto(participante);
        rdto.setSucesso(sucesso);
        rdto.setMensagem(mensagem);
        return rdto;
    }
}
