package org.iran.mapper;

import org.iran.dto.participante.ParticipanteDTO;
import org.iran.dto.participante.ParticipanteResponseDTO;
import org.iran.model.Credencial;
import org.iran.model.Participante;
import org.iran.model.TipoCredencial;

public class ParticipanteMapper {

    public Participante dtoToEntity(ParticipanteDTO dto) {
        Participante participante = new Participante();
        participante.setId(dto.getId());
        copiarDados(dto, participante);
        return participante;
    }

    public void copiarDados(ParticipanteDTO dto, Participante participante) {
        participante.setNome(dto.getNome());
        participante.setEmail(dto.getEmail());
        participante.setTelefone(dto.getTelefone());

        if (dto.getCredencialCodigo() == null || dto.getCredencialCodigo().isBlank()) {
            return;
        }
        Credencial credencial = participante.getCredencial();
        if (credencial == null) {
            credencial = new Credencial();
            participante.setCredencial(credencial);
        }
        credencial.setCodigo(dto.getCredencialCodigo());
        credencial.setTipo(TipoCredencial.valueOf(dto.getCredencialTipo().trim().toUpperCase()));
    }

    public ParticipanteDTO entityToDto(Participante entity) {
        ParticipanteDTO dto = new ParticipanteDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setEmail(entity.getEmail());
        dto.setTelefone(entity.getTelefone());
        if (entity.getCredencial() != null) {
            dto.setCredencialCodigo(entity.getCredencial().getCodigo());
            dto.setCredencialTipo(entity.getCredencial().getTipo() == null ? null : entity.getCredencial().getTipo().name());
        }
        return dto;
    }

    public ParticipanteResponseDTO entityToResponseDto(Participante entity) {
        ParticipanteResponseDTO rdto = new ParticipanteResponseDTO();
        rdto.setId(entity.getId());
        return rdto;
    }
}
