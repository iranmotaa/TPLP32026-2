package org.iran.dao;

import java.util.List;

/**
 * Contrato CRUD comum a todas as entidades.
 *
 * @param <T>  tipo da entidade
 * @param <ID> tipo da chave primária
 */
public interface GenericDAO<T, ID> {
    void inserir(T entidade);
    List<T> listarTodos();
    T buscarPorId(ID id);
    void alterar(T entidade);
    void excluir(ID id);
}
