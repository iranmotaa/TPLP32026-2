package org.iran.dao.local;

import org.iran.dao.JpaGenericDAO;
import org.iran.model.Local;

public class JpaLocalDAO extends JpaGenericDAO<Local, Long> implements LocalDAO {

    public JpaLocalDAO() {
        super(Local.class);
    }
}
