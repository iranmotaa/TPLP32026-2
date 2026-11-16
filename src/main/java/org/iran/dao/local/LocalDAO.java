package org.iran.dao.local;

import org.iran.model.Local;

import java.util.List;

public interface LocalDAO {
    void inserir(Local local);
    List<Local> listarTodos();
}
