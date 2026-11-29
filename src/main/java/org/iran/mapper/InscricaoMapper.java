package org.iran.mapper;

import org.iran.dto.InscricaoResponseDTO;
import org.iran.model.Evento;
import org.iran.model.Participante;

public class InscricaoMapper {

    public InscricaoResponseDTO entityToDto(Evento evento, Participante participante) {
        InscricaoResponseDTO rdto = new InscricaoResponseDTO();
        rdto.setIdEvento(evento.getId());
        rdto.setNomeEvento(evento.getNome());
        rdto.setIdParticipante(participante.getId());
        rdto.setNomeParticipante(participante.getNome());
        return rdto;
    }
}
