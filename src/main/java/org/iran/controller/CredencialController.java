package org.iran.controller;

import org.iran.dao.credencial.CredencialDAO;
import org.iran.dao.credencial.JpaCredencialDAO;
import org.iran.dao.participante.JpaParticipanteDAO;
import org.iran.dao.participante.ParticipanteDAO;
import org.iran.dto.CredencialDTO;
import org.iran.dto.CredencialResponseDTO;
import org.iran.mapper.CredencialMapper;
import org.iran.model.Credencial;
import org.iran.model.Participante;
import org.iran.model.TipoCredencial;

public class CredencialController {

    private final CredencialMapper mapper = new CredencialMapper();
    private final CredencialDAO dao = new JpaCredencialDAO();
    private final ParticipanteDAO participanteDao = new JpaParticipanteDAO();

    public CredencialResponseDTO emitir(CredencialDTO dto) {
        String erro = validar(dto);
        if (erro != null) {
            return resposta(null, false, "Falha na Emissão: " + erro);
        }

        try {
            Participante participante = participanteDao.buscarPorId(dto.getIdParticipante());
            if (participante == null) {
                return resposta(null, false, "Falha na Emissão: participante não encontrado");
            }
            if (participante.getCredencial() != null) {
                return resposta(null, false, "Falha na Emissão: participante já possui credencial");
            }
            if (dao.buscarPorCodigo(dto.getCodigo().trim()) != null) {
                return resposta(null, false, "Falha na Emissão: código de credencial já está em uso");
            }

            Credencial credencial = mapper.dtoToEntity(dto);
            dao.associar(participante.getId(), credencial);
            return resposta(credencial, true, "Credencial Emitida com Sucesso!");
        } catch (RuntimeException e) {
            return resposta(null, false, "Falha na Emissão: " + e.getMessage());
        }
    }

    private String validar(CredencialDTO dto) {
        if (dto.getIdParticipante() == null) {
            return "participante é obrigatório";
        }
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

    private CredencialResponseDTO resposta(Credencial credencial, boolean sucesso, String mensagem) {
        CredencialResponseDTO rdto = credencial == null ? new CredencialResponseDTO() : mapper.entityToDto(credencial);
        rdto.setSucesso(sucesso);
        rdto.setMensagem(mensagem);
        return rdto;
    }
}
