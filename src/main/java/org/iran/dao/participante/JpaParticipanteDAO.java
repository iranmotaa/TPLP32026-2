package org.iran.dao.participante;

import org.iran.dao.JpaGenericDAO;
import org.iran.model.Participante;

import java.util.List;

public class JpaParticipanteDAO extends JpaGenericDAO<Participante, Long> implements ParticipanteDAO {

    public JpaParticipanteDAO() {
        super(Participante.class);
    }

    // Carrega a credencial junto para evitar LazyInitializationException fora do EntityManager.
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
}
