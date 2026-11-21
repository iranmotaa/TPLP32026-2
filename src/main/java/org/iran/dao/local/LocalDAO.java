package org.iran.dao.local;

import org.iran.dao.GenericDAO;
import org.iran.model.Local;

public interface LocalDAO extends GenericDAO<Local, Long> {

    /** Informa se existe algum evento realizado neste local. */
    boolean possuiEventos(Long localId);
}
