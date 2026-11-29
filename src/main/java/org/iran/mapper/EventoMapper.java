package org.iran.mapper;

import org.iran.dto.EventoDTO;
import org.iran.dto.EventoResponseDTO;
import org.iran.model.Evento;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class EventoMapper {

    public static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public Evento dtoToEntity(EventoDTO dto) {
        Evento evento = new Evento();
        evento.setId(dto.getId());
        evento.setNome(dto.getNome());
        evento.setData(LocalDate.parse(dto.getData(), FORMATO_DATA));
        evento.setDescricao(dto.getDescricao());
        return evento;
    }

    public EventoResponseDTO entityToDto(Evento entity) {
        EventoResponseDTO rdto = new EventoResponseDTO();
        rdto.setId(entity.getId());
        rdto.setNome(entity.getNome());
        rdto.setData(entity.getData() == null ? null : entity.getData().format(FORMATO_DATA));
        rdto.setDescricao(entity.getDescricao());
        if (entity.getLocal() != null) {
            rdto.setLocalId(entity.getLocal().getId());
            rdto.setLocalNome(entity.getLocal().getNome());
        }
        return rdto;
    }
}
