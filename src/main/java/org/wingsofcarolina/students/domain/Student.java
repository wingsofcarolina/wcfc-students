package org.wingsofcarolina.students.domain;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.bson.types.ObjectId;
import org.wingsofcarolina.students.domain.dao.StudentDAO;
import org.wingsofcarolina.students.persistence.Persistence;
import org.wingsofcarolina.students.resources.Summary;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;

@Entity("Students")
public class Student {
	private static StudentDAO dao = new StudentDAO();
	
	@Id
	@JsonIgnore
	private ObjectId id;

	private long userId;
	private String fname;
	private String lname;
	private String uuid;
	private Integer wcfcId;
	private String note;
	
	private Boolean exclude;
	private Boolean uploaded;
	
	private Boolean active;
	private Date startDate;
	private Double startHours;
	private Date soloDate;
	private Double soloHours;
	private Date certificateDate;
	private Double certificateHours;
	
	@Reference
	private Staff instructor; // Current instructor
	@JsonIgnore
	private List<Staff> instructors = new ArrayList<Staff>();
	
	public static String ID_KEY = "Students";
	
	public Student() {}
	
	public Student(String fname, String lname, Integer wcfcId) {
		this.active = true;
		this.exclude = false;
		this.uploaded = false;
		this.fname = fname;
		this.lname = lname;
		this.wcfcId = wcfcId;
		this.uuid = UUID.randomUUID().toString();
		this.userId = Persistence.instance().getID(ID_KEY, 1000);
	}
	
	public long getUserId() {
		return userId;
	}
	
	public String getFirstName() {
		return fname;
	}

	public void setFirstName(String firstname) {
		this.fname = firstname;
	}

	public String getLastName() {
		return lname;
	}

	public void setLastName(String lastname) {
		this.lname = lastname;
	}

	public String getUUID() {
		return uuid;
	}

	public Integer getWcfcId() {
		return wcfcId;
	}

	public void setWcfcId(Integer wcfcId) {
		this.wcfcId = wcfcId;
	}

	public Date getStartDate() {
		return startDate;
	}

	public Staff getInstructor() {
		return instructor;
	}
	
	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = convertToDate(startDate);
	}

	public void setStart(Staff instructor, String startDate, Double startHours) {
		this.startDate = convertToDate(startDate);
		this.startHours = startHours;
		addInstructor(instructor);
	}
	
	private Date convertToDate(String date) {
		LocalDate localdate = parseDate(date);
	    return Date.from(localdate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}
	
	public static LocalDate parseDate(String dateString) throws DateTimeParseException {
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendOptional(DateTimeFormatter.ofPattern("M/d/yyyy hh:mm:ss a"))
                .appendOptional(DateTimeFormatter.ofPattern("M/d/yyyy h:mm:ss a"))
                .appendOptional(DateTimeFormatter.ofPattern("M/d/yyyy"))
                .appendOptional(DateTimeFormatter.ofPattern("yyyy-M-d"))
                .toFormatter();
        return LocalDate.parse(dateString, formatter);
    }
	
	public Double getStartHours() {
		return startHours;
	}

	public void setStartHours(Double startHours) {
		this.startHours = startHours;
	}

	public Date getSoloDate() {
		return soloDate;
	}

	public void setSoloDate(String soloDate) {
		if (soloDate != null)
			this.soloDate = convertToDate(soloDate);
		else
			this.soloDate = null;
	}

	public Double getSoloHours() {
		return soloHours;
	}

	public void setSoloHours(Double soloHours) {
		this.soloHours = soloHours;
	}

	public Date getCertificateDate() {
		return certificateDate;
	}

	public void setCertificateDate(String certificateDate) {
		if (certificateDate != null)
			this.certificateDate = convertToDate(certificateDate);
		else
			this.certificateDate = null;
	}

	public Double getCertificateHours() {
		return certificateHours;
	}

	public void setCertificateHours(Double certificateHours) {
		this.certificateHours = certificateHours;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Boolean getExclude() {
		return exclude;
	}

	public void setExclude(Boolean exclude) {
		this.exclude = exclude;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public Boolean isAdmin() {
		return false;
	}

	public Boolean isStudent() {
		return true;
	}

	public Boolean isInstructor() {
		return false;
	}
	
	public Boolean isActive() {
		return active;
	}
	
	public Boolean getUploaded() {
		return uploaded;
	}
	
	public void setUploaded(Boolean uploaded) {
		this.uploaded = uploaded;
	}
	
	public void addInstructor(Staff instructor) {
		if (instructor != null) {
			// Set new current instructor
			this.instructor = instructor;
			
			// The add to the list of instructors for this student.
			instructors.add(instructor);
		}
	}

	public List<Staff> getInstructors() {
		return instructors;
	}

	@JsonIgnore
	public static Summary getSummary() {
		double flightTotal = 0;
		double flightCount = 0;
		Summary summary = new Summary();
		@SuppressWarnings("unchecked")
		List<Student> students = (List<Student>) Student.getAll();
		
		summary.setCount(students.size());
		Iterator<Student> it = students.iterator();
		while (it.hasNext()) {
			Student student = it.next();
			FlightRecord record = FlightRecord.getByWcfcId(student.getWcfcId());
			Date startDate = student.getStartDate();
			Date statDate = summary.getStartDate();
			if (statDate == null || startDate.before(statDate)) {
				summary.setStartDate(startDate);
			}
			if (student.getUploaded() == true) {
				int flights = record.getCount();
				summary.updateFlightsMinMax(flights);
				flightTotal += flights;
				flightCount++;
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
		summary.setAverageFlights(flightTotal / flightCount);
		
		return summary;
	}
	
	public Long daysToSolo() {
		if (soloDate != null) {
			return getDateDiff(soloDate, startDate, TimeUnit.DAYS); 
		} else {
			return null;
		}
	}
	
	public Long daysToCertificate() {
		if (certificateDate != null) {
			return getDateDiff(certificateDate, startDate, TimeUnit.DAYS); 
		} else {
			return null;
		}
	}
	

	public boolean studentFor(Staff staff) {
		return staff.getWcfcId() == instructor.getWcfcId();
	}
	
	/**
	 * Get a diff between two dates
	 * @param date1 the oldest date
	 * @param date2 the newest date
	 * @param timeUnit the unit in which you want the diff
	 * @return the diff value, in the provided unit
	 */
	public static long getDateDiff(Date date1, Date date2, TimeUnit timeUnit) {
	    long diffInMillies = date2.getTime() - date1.getTime();
	    return timeUnit.convert(diffInMillies,TimeUnit.MILLISECONDS);
	}
	

	public int compareInstructors(Student student) {
		return instructor.getWcfcId().compareTo(student.getInstructor().getWcfcId());
	}
	
	/*
	 * Database Management Functionality
	 */
	public static long count() {
		return dao.count();
	}
	
	public static void drop() {
		dao.drop();
	}
	
	@SuppressWarnings("unchecked")
	public static List<Student> getAll() {
		return (List<Student>) dao.getAll();
	}


	public static List<Student> getAll(Staff user) {
		return (List<Student>) dao.getAll(user);
	}
	
	public static Student getByID(long id) {
		return (Student) dao.getByID(id);
	}

	public static Student getByUUID(String uuid) {
		return dao.getByUUID(uuid);
	}

	public static Student getByWcfcId(Integer member) {
		return dao.getByWcfcId(member);
	}
	
	public void save() {
		dao.save(this);
	}
	
	public void delete() {
		dao.delete(this);
	}
	
	@Override
	public String toString() {
		return "Student [wcfcId=" + wcfcId + ", fname=" + fname + ", lname=" + lname + ", uuid=" + uuid +  ", instructor=" + instructor.getName() + "]";
	}
}
