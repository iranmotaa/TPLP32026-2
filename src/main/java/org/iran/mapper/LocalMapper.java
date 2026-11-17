package org.iran.mapper;

import org.iran.dto.local.LocalDTO;
import org.iran.dto.local.LocalResponseDTO;
import org.iran.model.Local;

public class LocalMapper {

    public Local dtoToEntity(LocalDTO dto) {
        Local local = new Local();
        local.setId(dto.getId());
        local.setNome(dto.getNome());
        local.setCapacidade(dto.getCapacidade());
        local.setEndereco(dto.getEndereco());
        return local;
    }

    public LocalDTO entityToDto(Local entity) {
        LocalDTO dto = new LocalDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setCapacidade(entity.getCapacidade());
        dto.setEndereco(entity.getEndereco());
        return dto;
    }

    public LocalResponseDTO entityToResponseDto(Local entity) {
        LocalResponseDTO rdto = new LocalResponseDTO();
        rdto.setId(entity.getId());
        return rdto;
    }
}
