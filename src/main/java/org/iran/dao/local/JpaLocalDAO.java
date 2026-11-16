package org.iran.dao.local;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.iran.model.Local;
import org.iran.util.JPAUtil;

import java.util.List;

public class JpaLocalDAO implements LocalDAO {

    @Override
    public void inserir(Local local) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.persist(local);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao inserir local: "+e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Local> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery("SELECT l FROM Local e", Local.class).getResultList();
        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao listar locais: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}
