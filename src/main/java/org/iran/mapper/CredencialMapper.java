package org.iran.mapper;

import org.iran.dto.CredencialDTO;
import org.iran.dto.CredencialResponseDTO;
import org.iran.model.Credencial;
import org.iran.model.TipoCredencial;

public class CredencialMapper {

    public Credencial dtoToEntity(CredencialDTO dto) {
        Credencial credencial = new Credencial();
        credencial.setId(dto.getId());
        credencial.setCodigo(dto.getCodigo().trim());
        credencial.setTipo(TipoCredencial.valueOf(dto.getTipo().trim().toUpperCase()));
        return credencial;
    }

    public CredencialResponseDTO entityToDto(Credencial entity) {
        CredencialResponseDTO rdto = new CredencialResponseDTO();
        rdto.setId(entity.getId());
        rdto.setCodigo(entity.getCodigo());
        rdto.setTipo(entity.getTipo() == null ? null : entity.getTipo().name());
        if (entity.getParticipante() != null) {
            rdto.setIdParticipante(entity.getParticipante().getId());
        }
        return rdto;
    }
}
