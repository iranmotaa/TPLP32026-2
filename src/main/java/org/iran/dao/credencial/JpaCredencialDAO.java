package org.iran.dao.credencial;

import org.iran.dao.JpaGenericDAO;
import org.iran.model.Credencial;
import org.iran.model.Participante;

import java.util.List;

public class JpaCredencialDAO extends JpaGenericDAO<Credencial, Long> implements CredencialDAO {

    public JpaCredencialDAO() {
        super(Credencial.class);
    }

    // Carrega o participante junto para evitar LazyInitializationException fora do EntityManager.
    @Override
    public List<Credencial> listarTodos() {
        return consulta("listar", em ->
                em.createQuery("SELECT c FROM Credencial c LEFT JOIN FETCH c.participante", Credencial.class)
                        .getResultList());
    }

    @Override
    public Credencial buscarPorId(Long id) {
        return consulta("buscar", em ->
                em.createQuery("SELECT c FROM Credencial c LEFT JOIN FETCH c.participante WHERE c.id = :id",
                                Credencial.class)
                        .setParameter("id", id)
                        .getResultStream()
                        .findFirst()
                        .orElse(null));
    }

    @Override
    public Credencial buscarPorCodigo(String codigo) {
        return consulta("buscar", em ->
                em.createQuery("SELECT c FROM Credencial c LEFT JOIN FETCH c.participante WHERE c.codigo = :codigo",
                                Credencial.class)
                        .setParameter("codigo", codigo)
                        .getResultStream()
                        .findFirst()
                        .orElse(null));
    }

    @Override
    public void associar(Long participanteId, Credencial credencial) {
        transacao("associar", em -> {
            Participante participante = em.find(Participante.class, participanteId);
            if (participante == null) {
                throw new IllegalArgumentException("participante não encontrado");
            }
            if (participante.getCredencial() != null) {
                throw new IllegalStateException("participante já possui credencial");
            }
            em.persist(credencial);
            participante.setCredencial(credencial);
            credencial.setParticipante(participante);
        });
    }

    // O dono do relacionamento é Participante (coluna credencial_id): é preciso
    // desvincular antes de remover, senão a chave estrangeira impede a exclusão.
    @Override
    public void excluir(Long id) {
        transacao("excluir", em -> {
            Credencial credencial = em.find(Credencial.class, id);
            if (credencial == null) {
                return;
            }
            Participante participante = credencial.getParticipante();
            if (participante != null) {
                participante.setCredencial(null);
            }
            em.remove(credencial);
        });
    }
}
