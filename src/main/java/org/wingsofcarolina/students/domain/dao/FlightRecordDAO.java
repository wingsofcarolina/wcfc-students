package org.wingsofcarolina.students.domain.dao;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.domain.FlightRecord;
import org.wingsofcarolina.students.persistence.Persistence;
import dev.morphia.Datastore;
import dev.morphia.query.Query;
import dev.morphia.query.experimental.filters.*;

public class FlightRecordDAO extends SuperDAO {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(FlightRecordDAO.class);
	
	public FlightRecordDAO() {
		super(FlightRecord.class);
	}

	public FlightRecord getByMemberNumber(Integer member) {
		Datastore ds = Persistence.instance().datastore();
		Query<FlightRecord> query = ds.find(FlightRecord.class);
		List<FlightRecord> records = query.filter(Filters.eq("member", member)).iterator().toList();
		if (records.size() > 0) {
			return records.get(0);
		} else {
			return null;
		}
	}
}
