package org.iran.dao.participante;

import org.iran.dao.GenericDAO;
import org.iran.model.Evento;
import org.iran.model.Participante;

import java.util.List;

public interface ParticipanteDAO extends GenericDAO<Participante, Long> {

    /** Inscreve o participante no evento (grava na tabela participantes_eventos). */
    void inscrever(Long participanteId, Long eventoId);

    /** Remove a inscrição do participante no evento. */
    void cancelarInscricao(Long participanteId, Long eventoId);

    boolean estaInscrito(Long participanteId, Long eventoId);

    /** Eventos nos quais o participante está inscrito, já com o local carregado. */
    List<Evento> listarEventos(Long participanteId);
}
