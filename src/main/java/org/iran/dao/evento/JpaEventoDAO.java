package org.iran.dao.evento;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.iran.model.Evento;
import org.iran.util.JPAUtil;

import java.util.List;

public class JpaEventoDAO implements EventoDAO {

    @Override
    public void inserir(Evento evento) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.persist(evento);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao inserir evento: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Evento> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery("SELECT e FROM Evento e LEFT JOIN FETCH e.local", Evento.class).getResultList();
        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao listar eventos: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Evento buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT e FROM Evento e LEFT JOIN FETCH e.local WHERE e.id = :id", Evento.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao buscar evento: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void alterar(Evento evento) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.merge(evento);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao alterar evento: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void excluir(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Evento evento = em.find(Evento.class, id);

            if (evento != null) {
                em.remove(evento);
            }

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao excluir evento: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}
