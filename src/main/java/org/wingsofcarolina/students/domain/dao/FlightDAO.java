package org.wingsofcarolina.students.domain.dao;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.domain.Flight;
import org.wingsofcarolina.students.persistence.Persistence;
import dev.morphia.Datastore;
import dev.morphia.query.Query;
import dev.morphia.query.experimental.filters.*;

public class FlightDAO extends SuperDAO {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(FlightDAO.class);
	
	public FlightDAO() {
		super(Flight.class);
	}

	public List<Flight> getByWcfcId(Integer wcfcId) {
		Datastore ds = Persistence.instance().datastore();
		Query<Flight> query = ds.find(Flight.class);
		List<Flight> students = query.filter(Filters.eq("wcfcId", wcfcId)).iterator().toList();
		return students;
	}
}
