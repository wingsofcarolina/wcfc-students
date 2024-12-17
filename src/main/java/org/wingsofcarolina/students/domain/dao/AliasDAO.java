package org.wingsofcarolina.students.domain.dao;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.domain.Alias;
import org.wingsofcarolina.students.persistence.Persistence;

import dev.morphia.Datastore;
import dev.morphia.query.Query;
import dev.morphia.query.experimental.filters.*;

public class AliasDAO extends SuperDAO {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(AliasDAO.class);
	
	public AliasDAO() {
		super(Alias.class);
	}

	public Alias getByEmail(String email) {
		Datastore ds = Persistence.instance().datastore();
		Query<Alias> query = ds.find(Alias.class);
		List<Alias> users = query.filter(Filters.eq("email", email)).iterator().toList();
		if (users.size() > 0) {
			return users.get(0);
		} else {
			return null;
		}
	}
}
