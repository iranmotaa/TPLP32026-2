package org.iran.mapper;

import org.iran.dto.evento.EventoDTO;
import org.iran.dto.evento.EventoResponseDTO;
import org.iran.model.Evento;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class EventoMapper {

    // STRICT (e "uuuu") rejeita datas inexistentes como 31/02; no modo padrão (SMART) elas
    // seriam corrigidas em silêncio para 28/02.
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

    public EventoDTO entityToDto(Evento entity) {
        EventoDTO dto = new EventoDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setData(entity.getData() == null ? null : entity.getData().format(FORMATO_DATA));
        dto.setDescricao(entity.getDescricao());
        if (entity.getLocal() != null) {
            dto.setLocalId(entity.getLocal().getId());
            dto.setLocalNome(entity.getLocal().getNome());
        }
        return dto;
    }

    public EventoResponseDTO entityToResponseDto(Evento entity) {
        EventoResponseDTO rdto = new EventoResponseDTO();
        rdto.setId(entity.getId());
        return rdto;
    }
}
