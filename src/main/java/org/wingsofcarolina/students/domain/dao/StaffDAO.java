package org.wingsofcarolina.students.domain.dao;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.domain.Staff;
import org.wingsofcarolina.students.domain.Student;
import org.wingsofcarolina.students.persistence.Persistence;

import dev.morphia.Datastore;
import dev.morphia.query.Query;
import dev.morphia.query.experimental.filters.*;

public class StaffDAO extends SuperDAO {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(StaffDAO.class);
	
	public StaffDAO() {
		super(Staff.class);
	}

	public Staff getByEmail(String email) {
		Datastore ds = Persistence.instance().datastore();
		Query<Staff> query = ds.find(Staff.class);
		List<Staff> users = query.filter(Filters.eq("email", email)).iterator().toList();
		if (users.size() > 0) {
			return users.get(0);
		} else {
			return null;
		}
	}
	
	public Staff getByWcfcId(Integer wcfcId) {
		Datastore ds = Persistence.instance().datastore();
		Query<Staff> query = ds.find(Staff.class);
		List<Staff> users = query.filter(Filters.eq("wcfcId", wcfcId)).iterator().toList();
		if (users.size() > 0) {
			return users.get(0);
		} else {
			return null;
		}
	}
	
	public Staff getByUUID(String uuid) {
		Datastore ds = Persistence.instance().datastore();
		Query<Staff> query = ds.find(Staff.class);
		List<Staff> users = query.filter(Filters.eq("uuid", uuid)).iterator().toList();
		if (users.size() > 0) {
			return users.get(0);
		} else {
			return null;
		}
	}
}
