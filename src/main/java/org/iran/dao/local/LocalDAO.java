package org.iran.dao.local;

import org.iran.dao.GenericDAO;
import org.iran.model.Local;

public interface LocalDAO extends GenericDAO<Local, Long> {

    boolean possuiEventos(Long localId);
}
