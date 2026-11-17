package org.iran.dao.participante;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.iran.model.Participante;
import org.iran.util.JPAUtil;

import java.util.List;

public class JpaParticipanteDAO implements ParticipanteDAO {

    @Override
    public void inserir(Participante participante) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.persist(participante);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao inserir participante: "+e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Participante> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery("SELECT p FROM Participante p LEFT JOIN FETCH p.credencial", Participante.class).getResultList();
        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao listar participantes: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Participante buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT p FROM Participante p LEFT JOIN FETCH p.credencial WHERE p.id = :id", Participante.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao buscar participante: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void alterar(Participante participante) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.merge(participante);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao alterar participante: " + e.getMessage(), e);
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

            Participante participante = em.find(Participante.class, id);

            if (participante != null) {
                em.remove(participante);
            }

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Erro ao excluir participante: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}
