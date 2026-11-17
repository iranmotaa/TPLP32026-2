package org.iran.dao.participante;

import org.iran.model.Participante;

import java.util.List;

public interface ParticipanteDAO {
    void inserir(Participante participante);
    List<Participante> listarTodos();
    Participante buscarPorId(Long id);
    void alterar(Participante participante);
    void excluir(Long id);
}
