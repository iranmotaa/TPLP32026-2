package org.iran.dao.evento;

import org.iran.model.Evento;

import java.util.List;

public interface EventoDAO {
    void inserir(Evento evento);
    List<Evento> listarTodos();
    Evento buscarPorId(Long id);
    void alterar(Evento evento);
    void excluir(Long id);
}
