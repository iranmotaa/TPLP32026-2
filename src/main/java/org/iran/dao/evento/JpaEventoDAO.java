package org.iran.dao.evento;

import org.iran.dao.JpaGenericDAO;
import org.iran.model.Evento;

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

    @Override
    public Evento buscarPorId(Long id) {
        return consulta("buscar", em ->
                em.createQuery("SELECT e FROM Evento e LEFT JOIN FETCH e.local WHERE e.id = :id", Evento.class)
                        .setParameter("id", id)
                        .getResultStream()
                        .findFirst()
                        .orElse(null));
    }
}
