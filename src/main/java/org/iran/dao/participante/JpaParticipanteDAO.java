package org.iran.dao.participante;

import org.iran.dao.JpaGenericDAO;
import org.iran.model.Evento;
import org.iran.model.Participante;

import java.util.List;

public class JpaParticipanteDAO extends JpaGenericDAO<Participante, Long> implements ParticipanteDAO {

    public JpaParticipanteDAO() {
        super(Participante.class);
    }

    @Override
    public List<Participante> listarTodos() {
        return consulta("listar", em ->
                em.createQuery("SELECT p FROM Participante p LEFT JOIN FETCH p.credencial", Participante.class)
                        .getResultList());
    }

    @Override
    public Participante buscarPorId(Long id) {
        return consulta("buscar", em ->
                em.createQuery("SELECT p FROM Participante p LEFT JOIN FETCH p.credencial WHERE p.id = :id",
                                Participante.class)
                        .setParameter("id", id)
                        .getResultStream()
                        .findFirst()
                        .orElse(null));
    }

    @Override
    public void inscrever(Long participanteId, Long eventoId) {
        transacao("inscrever", em -> {
            Participante participante = em.find(Participante.class, participanteId);
            Evento evento = em.find(Evento.class, eventoId);
            if (participante == null || evento == null) {
                throw new IllegalArgumentException("participante ou evento não encontrado");
            }
            if (!participante.getEventos().contains(evento)) {
                participante.getEventos().add(evento);
            }
        });
    }

    @Override
    public void cancelarInscricao(Long participanteId, Long eventoId) {
        transacao("cancelar inscrição do", em -> {
            Participante participante = em.find(Participante.class, participanteId);
            Evento evento = em.find(Evento.class, eventoId);
            if (participante == null || evento == null) {
                throw new IllegalArgumentException("participante ou evento não encontrado");
            }
            participante.getEventos().remove(evento);
        });
    }

    @Override
    public boolean estaInscrito(Long participanteId, Long eventoId) {
        return consulta("verificar inscrição do", em ->
                em.createQuery("SELECT COUNT(p) FROM Participante p JOIN p.eventos e "
                                + "WHERE p.id = :participanteId AND e.id = :eventoId", Long.class)
                        .setParameter("participanteId", participanteId)
                        .setParameter("eventoId", eventoId)
                        .getSingleResult() > 0);
    }

    @Override
    public List<Evento> listarEventos(Long participanteId) {
        return consulta("listar eventos do", em ->
                em.createQuery("SELECT e FROM Evento e LEFT JOIN FETCH e.local "
                                + "WHERE e IN (SELECT ev FROM Participante p JOIN p.eventos ev WHERE p.id = :id)",
                                Evento.class)
                        .setParameter("id", participanteId)
                        .getResultList());
    }

    @Override
    public List<Participante> listarComInscricoes() {
        return consulta("listar inscrições do", em ->
                em.createQuery("SELECT DISTINCT p FROM Participante p JOIN FETCH p.eventos", Participante.class)
                        .getResultList());
    }
}
