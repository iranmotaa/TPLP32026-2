package org.iran.mapper;

import org.iran.dto.credencial.CredencialDTO;
import org.iran.dto.credencial.CredencialResponseDTO;
import org.iran.model.Credencial;
import org.iran.model.TipoCredencial;

public class CredencialMapper {

    public Credencial dtoToEntity(CredencialDTO dto) {
        Credencial credencial = new Credencial();
        credencial.setId(dto.getId());
        copiarDados(dto, credencial);
        return credencial;
    }

    public void copiarDados(CredencialDTO dto, Credencial credencial) {
        credencial.setCodigo(dto.getCodigo().trim());
        credencial.setTipo(TipoCredencial.valueOf(dto.getTipo().trim().toUpperCase()));
    }

    public CredencialDTO entityToDto(Credencial entity) {
        CredencialDTO dto = new CredencialDTO();
        dto.setId(entity.getId());
        dto.setCodigo(entity.getCodigo());
        dto.setTipo(entity.getTipo() == null ? null : entity.getTipo().name());
        if (entity.getParticipante() != null) {
            dto.setParticipanteId(entity.getParticipante().getId());
            dto.setParticipanteNome(entity.getParticipante().getNome());
        }
        return dto;
    }

    public CredencialResponseDTO entityToResponseDto(Credencial entity) {
        CredencialResponseDTO rdto = new CredencialResponseDTO();
        rdto.setId(entity.getId());
        return rdto;
    }
}
