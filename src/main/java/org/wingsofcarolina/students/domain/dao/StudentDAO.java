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
import org.wingsofcarolina.students.resources.Summary;

import dev.morphia.Datastore;
import dev.morphia.query.Query;
import dev.morphia.query.experimental.filters.*;

public class StudentDAO extends SuperDAO {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(StudentDAO.class);
	
	public StudentDAO() {
		super(Student.class);
	}

	public Student getByWcfcId(Integer wcfcId) {
		Datastore ds = Persistence.instance().datastore();
		Query<Student> query = ds.find(Student.class);
		List<Student> users = query.filter(Filters.eq("wcfcId", wcfcId)).iterator().toList();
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
            if ( ! student.getInstructor().getWcfcId().equals(staff.getWcfcId())) {
           		it.remove();
            }
        }
        students.sort(Comparator.comparing(Student::getLastName));

		return students;
	}

	public Summary getSummary() {
		Summary summary = new Summary();
		@SuppressWarnings("unchecked")
		List<Student> students = (List<Student>) this.getAll();
		
		summary.setCount(students.size());
		Iterator<Student> it = students.iterator();
		while (it.hasNext()) {
			Student student = it.next();
			Date startDate = student.getStartDate();
			Date statDate = summary.getStartDate();
			if (statDate == null || startDate.before(statDate)) {
				summary.setStartDate(startDate);
			}
			if (student.getSoloHours() != null) {
				summary.incrementSolo();
				summary.updateSoloTotal(student.getSoloHours());
				summary.updateSoloMinMax(student.getSoloHours());
			}
			if (student.getCertificateHours() != null) {
				summary.incrementCertificate();
				summary.updateCertificateTotal(student.getCertificateHours());
				summary.updateCertificateMinMax(student.getCertificateHours());
			}
			if ( ! student.getActive() && student.getCertificateDate() == null) {
				summary.incrementWithdrewCount();
			}
		}
		
		return summary;
	}
}
