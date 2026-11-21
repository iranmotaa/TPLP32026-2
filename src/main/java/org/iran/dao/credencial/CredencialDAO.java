package org.iran.dao.credencial;

import org.iran.dao.GenericDAO;
import org.iran.model.Credencial;

public interface CredencialDAO extends GenericDAO<Credencial, Long> {

    Credencial buscarPorCodigo(String codigo);

    void associar(Long participanteId, Credencial credencial);
}
