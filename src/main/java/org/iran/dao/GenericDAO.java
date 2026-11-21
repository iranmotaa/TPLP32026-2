package org.iran.dao;

import java.util.List;

public interface GenericDAO<T, ID> {
    void inserir(T entidade);
    List<T> listarTodos();
    T buscarPorId(ID id);
    void alterar(T entidade);
    void excluir(ID id);
}
