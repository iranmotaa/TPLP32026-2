package org.iran.controller;

import org.iran.dao.credencial.CredencialDAO;
import org.iran.dao.credencial.JpaCredencialDAO;
import org.iran.dao.participante.JpaParticipanteDAO;
import org.iran.dao.participante.ParticipanteDAO;
import org.iran.dto.credencial.CredencialDTO;
import org.iran.dto.credencial.CredencialResponseDTO;
import org.iran.mapper.CredencialMapper;
import org.iran.model.Credencial;
import org.iran.model.Participante;
import org.iran.model.TipoCredencial;

import java.util.ArrayList;
import java.util.List;

public class CredencialController {

    private final CredencialMapper mapper = new CredencialMapper();
    private final CredencialDAO dao = new JpaCredencialDAO();
    private final ParticipanteDAO participanteDao = new JpaParticipanteDAO();

    /** Cria a credencial e a associa ao participante informado em dto.participanteId. */
    public CredencialResponseDTO add(CredencialDTO dto) {
        String erro = validar(dto);
        if (erro == null && dto.getParticipanteId() == null) {
            erro = "participante é obrigatório";
        }
        if (erro != null) {
            return resposta(null, "Falha na Inserção: " + erro);
        }

        try {
            Participante participante = participanteDao.buscarPorId(dto.getParticipanteId());
            if (participante == null) {
                return resposta(null, "Falha na Inserção: participante não encontrado");
            }
            if (participante.getCredencial() != null) {
                return resposta(null, "Falha na Inserção: participante já possui credencial");
            }
            if (dao.buscarPorCodigo(dto.getCodigo().trim()) != null) {
                return resposta(null, "Falha na Inserção: código de credencial já está em uso");
            }

            Credencial credencial = mapper.dtoToEntity(dto);
            dao.associar(participante.getId(), credencial);
            return resposta(credencial, "Inserção Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Inserção: " + e.getMessage());
        }
    }

    /** Altera código e tipo. O vínculo com o participante não muda aqui. */
    public CredencialResponseDTO update(CredencialDTO dto) {
        if (dto.getId() == null) {
            return resposta(null, "Falha na Alteração: id é obrigatório");
        }
        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, "Falha na Alteração: " + erro);
        }

        try {
            Credencial credencial = dao.buscarPorId(dto.getId());
            if (credencial == null) {
                return resposta(null, "Falha na Alteração: credencial não encontrada");
            }
            Credencial outra = dao.buscarPorCodigo(dto.getCodigo().trim());
            if (outra != null && !outra.getId().equals(credencial.getId())) {
                return resposta(null, "Falha na Alteração: código de credencial já está em uso");
            }

            mapper.copiarDados(dto, credencial);
            dao.alterar(credencial);
            return resposta(credencial, "Alteração Realizada com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Alteração: " + e.getMessage());
        }
    }

    /** Remove a credencial e desvincula do participante (o participante é mantido). */
    public CredencialResponseDTO delete(Long id) {
        try {
            if (id == null || dao.buscarPorId(id) == null) {
                return resposta(null, "Falha na Exclusão: credencial não encontrada");
            }
            dao.excluir(id);
            CredencialResponseDTO rdto = new CredencialResponseDTO();
            rdto.setId(id);
            rdto.setMensagem("Exclusão Realizada com Sucesso!");
            return rdto;
        } catch (RuntimeException e) {
            return resposta(null, "Falha na Exclusão: " + e.getMessage());
        }
    }

    public CredencialDTO findById(Long id) {
        Credencial credencial = dao.buscarPorId(id);
        return credencial == null ? null : mapper.entityToDto(credencial);
    }

    public List<CredencialDTO> findAll() {
        List<CredencialDTO> dtos = new ArrayList<>();
        for (Credencial credencial : dao.listarTodos()) {
            dtos.add(mapper.entityToDto(credencial));
        }
        return dtos;
    }

    private String validar(CredencialDTO dto) {
        if (dto.getCodigo() == null || dto.getCodigo().isBlank()) {
            return "código é obrigatório";
        }
        if (dto.getTipo() == null || dto.getTipo().isBlank()) {
            return "tipo é obrigatório";
        }
        try {
            TipoCredencial.valueOf(dto.getTipo().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return "tipo de credencial inválido";
        }
        return null;
    }

    private CredencialResponseDTO resposta(Credencial credencial, String mensagem) {
        CredencialResponseDTO rdto = credencial == null
                ? new CredencialResponseDTO() : mapper.entityToResponseDto(credencial);
        rdto.setMensagem(mensagem);
        return rdto;
    }
}
