package org.iran.dao.participante;

import org.iran.dao.GenericDAO;
import org.iran.model.Evento;
import org.iran.model.Participante;

import java.util.List;

public interface ParticipanteDAO extends GenericDAO<Participante, Long> {

    void inscrever(Long participanteId, Long eventoId);

    void cancelarInscricao(Long participanteId, Long eventoId);

    boolean estaInscrito(Long participanteId, Long eventoId);

    List<Evento> listarEventos(Long participanteId);

    List<Participante> listarComInscricoes();
}
