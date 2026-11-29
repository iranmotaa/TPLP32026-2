package org.iran.mapper;

import org.iran.dto.ParticipanteDTO;
import org.iran.dto.ParticipanteResponseDTO;
import org.iran.model.Participante;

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
    }

    public ParticipanteResponseDTO entityToDto(Participante entity) {
        ParticipanteResponseDTO rdto = new ParticipanteResponseDTO();
        rdto.setId(entity.getId());
        rdto.setNome(entity.getNome());
        rdto.setEmail(entity.getEmail());
        rdto.setTelefone(entity.getTelefone());
        if (entity.getCredencial() != null) {
            rdto.setCodigoCredencial(entity.getCredencial().getCodigo());
        }
        return rdto;
    }
}
