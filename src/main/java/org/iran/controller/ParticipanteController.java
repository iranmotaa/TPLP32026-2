package org.iran.controller;

import org.iran.dao.credencial.CredencialDAO;
import org.iran.dao.credencial.JpaCredencialDAO;
import org.iran.dao.participante.JpaParticipanteDAO;
import org.iran.dao.participante.ParticipanteDAO;
import org.iran.dto.participante.ParticipanteDTO;
import org.iran.dto.participante.ParticipanteResponseDTO;
import org.iran.mapper.ParticipanteMapper;
import org.iran.model.Participante;
import org.iran.model.TipoCredencial;

import java.util.ArrayList;
import java.util.List;

public class ParticipanteController {

    private final ParticipanteMapper mapper = new ParticipanteMapper();
    private final ParticipanteDAO dao = new JpaParticipanteDAO();
    private final CredencialDAO credencialDao = new JpaCredencialDAO();

    public ParticipanteResponseDTO add(ParticipanteDTO dto) {
        String erro = validar(dto);
        if (erro == null) {
            erro = validarCredencial(dto);
        }
        if (erro != null) {
            return resposta(null, "Falha na Inserção: " + erro);
        }

        try {
            if (temCredencial(dto) && credencialDao.buscarPorCodigo(dto.getCredencialCodigo().trim()) != null) {
                return resposta(null, "Falha na Inserção: código de credencial já está em uso");
            }
            Participante participante = mapper.dtoToEntity(dto);
            dao.inserir(participante);
            return resposta(participante, "Inserção Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Inserção: " + e.getMessage());
        }
    }

    public ParticipanteResponseDTO update(ParticipanteDTO dto) {
        if (dto.getId() == null) {
            return resposta(null, "Falha na Alteração: id é obrigatório");
        }
        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, "Falha na Alteração: " + erro);
        }

        try {
            Participante participante = dao.buscarPorId(dto.getId());
            if (participante == null) {
                return resposta(null, "Falha na Alteração: participante não encontrado");
            }

            mapper.copiarDados(dto, participante);
            dao.alterar(participante);
            return resposta(participante, "Alteração Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Alteração: " + e.getMessage());
        }
    }

    public ParticipanteResponseDTO delete(Long id) {
        try {
            if (id == null || dao.buscarPorId(id) == null) {
                return resposta(null, "Falha na Exclusão: participante não encontrado");
            }
            dao.excluir(id);
            ParticipanteResponseDTO rdto = new ParticipanteResponseDTO();
            rdto.setId(id);
            rdto.setMensagem("Exclusão Realizada com Sucesso!");
            return rdto;
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Exclusão: " + e.getMessage());
        }
    }

    public ParticipanteDTO findById(Long id) {
        Participante participante = dao.buscarPorId(id);
        return participante == null ? null : mapper.entityToDto(participante);
    }

    public List<ParticipanteDTO> findAll() {
        List<ParticipanteDTO> dtos = new ArrayList<>();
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

    // Só vale no cadastro: depois de criado, a credencial é alterada pelo CredencialController.
    private String validarCredencial(ParticipanteDTO dto) {
        if (!temCredencial(dto)) {
            return null;
        }
        if (dto.getCredencialTipo() == null) {
            return "tipo da credencial é obrigatório";
        }
        try {
            TipoCredencial.valueOf(dto.getCredencialTipo().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return "tipo de credencial inválido";
        }
        return null;
    }

    private boolean temCredencial(ParticipanteDTO dto) {
        return dto.getCredencialCodigo() != null && !dto.getCredencialCodigo().isBlank();
    }

    private ParticipanteResponseDTO resposta(Participante participante, String mensagem) {
        ParticipanteResponseDTO rdto = participante == null ? new ParticipanteResponseDTO() : mapper.entityToResponseDto(participante);
        rdto.setMensagem(mensagem);
        return rdto;
    }
}
