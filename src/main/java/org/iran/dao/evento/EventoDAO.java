package org.iran.dao.evento;

import org.iran.dao.GenericDAO;
import org.iran.model.Evento;
import org.iran.model.Participante;

import java.util.List;

public interface EventoDAO extends GenericDAO<Evento, Long> {

    /** Participantes inscritos no evento, já com a credencial carregada. */
    List<Participante> listarParticipantes(Long eventoId);

    long contarInscritos(Long eventoId);
}
