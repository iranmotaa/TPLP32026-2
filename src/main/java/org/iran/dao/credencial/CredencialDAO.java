package org.iran.dao.credencial;

import org.iran.dao.GenericDAO;
import org.iran.model.Credencial;

public interface CredencialDAO extends GenericDAO<Credencial, Long> {

    Credencial buscarPorCodigo(String codigo);

    /** Persiste a credencial e a vincula ao participante na mesma transação. */
    void associar(Long participanteId, Credencial credencial);
}
