package org.iran.dao.local;

import org.iran.dao.JpaGenericDAO;
import org.iran.model.Local;

public class JpaLocalDAO extends JpaGenericDAO<Local, Long> implements LocalDAO {

    public JpaLocalDAO() {
        super(Local.class);
    }

    @Override
    public boolean possuiEventos(Long localId) {
        return consulta("verificar", em ->
                em.createQuery("SELECT COUNT(e) FROM Evento e WHERE e.local.id = :id", Long.class)
                        .setParameter("id", localId)
                        .getSingleResult() > 0);
    }
}
