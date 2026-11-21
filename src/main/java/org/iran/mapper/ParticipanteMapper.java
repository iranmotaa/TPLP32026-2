package org.iran.mapper;

import org.iran.dto.participante.ParticipanteDTO;
import org.iran.dto.participante.ParticipanteResponseDTO;
import org.iran.model.Credencial;
import org.iran.model.Participante;
import org.iran.model.TipoCredencial;

public class ParticipanteMapper {

    /** Usado no cadastro: copia os dados básicos e, se informada, cria a credencial inicial. */
    public Participante dtoToEntity(ParticipanteDTO dto) {
        Participante participante = new Participante();
        participante.setId(dto.getId());
        copiarDados(dto, participante);

        if (dto.getCredencialCodigo() != null && !dto.getCredencialCodigo().isBlank()) {
            Credencial credencial = new Credencial();
            credencial.setCodigo(dto.getCredencialCodigo().trim());
            credencial.setTipo(TipoCredencial.valueOf(dto.getCredencialTipo().trim().toUpperCase()));
            participante.setCredencial(credencial);
        }
        return participante;
    }

    /** Copia só os dados básicos. A credencial é gerenciada pelo CredencialController. */
    public void copiarDados(ParticipanteDTO dto, Participante participante) {
        participante.setNome(dto.getNome());
        participante.setEmail(dto.getEmail());
        participante.setTelefone(dto.getTelefone());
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
