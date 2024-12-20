package org.wingsofcarolina.students.domain.dao;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.domain.Staff;
import org.wingsofcarolina.students.domain.Student;
import org.wingsofcarolina.students.persistence.Persistence;
import org.wingsofcarolina.students.resources.Statistics;

import dev.morphia.Datastore;
import dev.morphia.query.Query;
import dev.morphia.query.experimental.filters.*;

public class StudentDAO extends SuperDAO {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(StudentDAO.class);
	
	public StudentDAO() {
		super(Student.class);
	}

	public Student getByMemberNumber(Integer member) {
		Datastore ds = Persistence.instance().datastore();
		Query<Student> query = ds.find(Student.class);
		List<Student> users = query.filter(Filters.eq("memberNumber", member)).iterator().toList();
		if (users.size() > 0) {
			return users.get(0);
		} else {
			return null;
		}
	}
	
	public Student getByUUID(String uuid) {
		Datastore ds = Persistence.instance().datastore();
		Query<Student> query = ds.find(Student.class);
		List<Student> students = query.filter(Filters.eq("uuid", uuid)).iterator().toList();
		if (students.size() > 0) {
			return students.get(0);
		} else {
			return null;
		}
	}

	public List<Student> getAll(Staff staff) {
		@SuppressWarnings("unchecked")
		List<Student> students = (List<Student>) this.getAll();
		Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
        	Student student = it.next();
            if ( ! student.getInstructor().getMemberNumber().equals(staff.getMemberNumber())) {
           		it.remove();
            }
        }
        students.sort(Comparator.comparing(Student::getLastName));

		return students;
	}

	public Statistics getStatistics() {
		Statistics statistics = new Statistics();
		@SuppressWarnings("unchecked")
		List<Student> students = (List<Student>) this.getAll();
		
		statistics.setCount(students.size());
		Iterator<Student> it = students.iterator();
		while (it.hasNext()) {
			Student student = it.next();
			Date startDate = student.getStartDate();
			Date statDate = statistics.getStartDate();
			if (statDate == null || startDate.before(statDate)) {
				statistics.setStartDate(startDate);
			}
			if (student.getSoloHours() != null) {
				statistics.incrementSolo();
				statistics.updateSoloTotal(student.getSoloHours());
			}
			if (student.getCertificateHours() != null) {
				statistics.incrementCertificate();
				statistics.updateCertificateTotal(student.getCertificateHours());
			}
		}
		
		return statistics;
	}
}
