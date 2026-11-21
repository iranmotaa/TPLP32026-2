package org.iran.dao.evento;

import org.iran.dao.JpaGenericDAO;
import org.iran.model.Evento;
import org.iran.model.Participante;

import java.util.List;

public class JpaEventoDAO extends JpaGenericDAO<Evento, Long> implements EventoDAO {

    public JpaEventoDAO() {
        super(Evento.class);
    }

    // Carrega o local junto para evitar LazyInitializationException fora do EntityManager.
    @Override
    public List<Evento> listarTodos() {
        return consulta("listar", em ->
                em.createQuery("SELECT e FROM Evento e LEFT JOIN FETCH e.local", Evento.class)
                        .getResultList());
    }

    // Evento é o lado inverso do @ManyToMany (o dono é Participante). Se houver inscritos,
    // as linhas da tabela participantes_eventos precisam ser removidas antes, senão a
    // chave estrangeira impede a exclusão. Ao excluir o evento, as inscrições são canceladas.
    @Override
    public void excluir(Long id) {
        transacao("excluir", em -> {
            Evento evento = em.find(Evento.class, id);
            if (evento == null) {
                return;
            }
            for (Participante participante : evento.getParticipantes()) {
                participante.getEventos().remove(evento);
            }
            em.remove(evento);
        });
    }

    @Override
    public Evento buscarPorId(Long id) {
        return consulta("buscar", em ->
                em.createQuery("SELECT e FROM Evento e LEFT JOIN FETCH e.local WHERE e.id = :id", Evento.class)
                        .setParameter("id", id)
                        .getResultStream()
                        .findFirst()
                        .orElse(null));
    }

    @Override
    public List<Participante> listarParticipantes(Long eventoId) {
        return consulta("listar participantes do", em ->
                em.createQuery("SELECT p FROM Participante p LEFT JOIN FETCH p.credencial "
                                + "WHERE p IN (SELECT pa FROM Participante pa JOIN pa.eventos e WHERE e.id = :id)",
                                Participante.class)
                        .setParameter("id", eventoId)
                        .getResultList());
    }

    @Override
    public long contarInscritos(Long eventoId) {
        return consulta("contar inscritos do", em ->
                em.createQuery("SELECT COUNT(p) FROM Participante p JOIN p.eventos e WHERE e.id = :id", Long.class)
                        .setParameter("id", eventoId)
                        .getSingleResult());
    }
}
