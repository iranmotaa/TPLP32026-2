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
            return em.createQuery("SELECT p FROM Paciente p", Participante.class).getResultList();
        } catch (RuntimeException e) {
            throw new RuntimeException("Erro ao inserir participante: "+e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}
