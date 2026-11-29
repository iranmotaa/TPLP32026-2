package org.iran.mapper;

import org.iran.dto.LocalDTO;
import org.iran.dto.LocalResponseDTO;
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

    public LocalResponseDTO entityToDto(Local entity) {
        LocalResponseDTO rdto = new LocalResponseDTO();
        rdto.setId(entity.getId());
        rdto.setNome(entity.getNome());
        rdto.setCapacidade(entity.getCapacidade());
        rdto.setEndereco(entity.getEndereco());
        return rdto;
    }
}
