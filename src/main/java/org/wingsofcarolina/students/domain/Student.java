package org.wingsofcarolina.students.domain;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.bson.types.ObjectId;
import org.wingsofcarolina.students.domain.dao.StudentDAO;
import org.wingsofcarolina.students.persistence.Persistence;
import org.wingsofcarolina.students.resources.Statistics;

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
	private Integer memberNumber;
	private String note;
	
	private Boolean exclude = false;
	
	private Boolean active;
	private Date startDate;
	private Double startHours;
	private Date soloDate;
	private Double soloHours;
	private Date certificateDate;
	private Double certificateHours;
	
	@Reference
	private Staff instructor; // Current instructor
	private List<Triple> instructors = new ArrayList<Triple>();
	
	public static String ID_KEY = "Students";
	
	public Student() {}
	
	public Student(String fname, String lname, Integer memberNumber) {
		this.active = true;
		this.fname = fname;
		this.lname = lname;
		this.memberNumber = memberNumber;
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

	public Integer getMemberNumber() {
		return memberNumber;
	}

	public void setMemberNumber(Integer memberNumber) {
		this.memberNumber = memberNumber;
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
		this.instructor = instructor;
		this.startDate = convertToDate(startDate);
		this.startHours = startHours;
		addInstructor(instructor, this.startDate, this.startHours);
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

	public void setSoloDate(Date soloDate) {
		this.soloDate = soloDate;
	}

	public void setSoloDate(String soloDate) {
		this.soloDate = convertToDate(soloDate);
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

	public void setCertificateDate(Date certificateDate) {
		this.certificateDate = certificateDate;
	}

	public void setCertificateDate(String certificateDate) {
		this.certificateDate = convertToDate(certificateDate);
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
	
	public Staff addInstructor(Staff instructor, Date date, Double hours) {
		if (instructor != null) {
			// Set new current instructor
			this.instructor = instructor;
			
			// The add to the list of instructors for this student.
			instructors.add(new Triple(instructor.getUUID(), date, hours));
		}
		return instructor;
	}

	public List<Triple> getInstructors() {
		return instructors;
	}

	@JsonIgnore
	public static Statistics getStatistics() {
		return dao.getStatistics();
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
		return staff.getMemberNumber() == instructor.getMemberNumber();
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

	public static Student getByMemberNumber(Integer member) {
		return dao.getByMemberNumber(member);
	}
	
	public void save() {
		dao.save(this);
	}
	
	public void delete() {
		dao.delete(this);
	}
	
	@Override
	public String toString() {
		return "Student [memberNumber=" + memberNumber + ", fname=" + fname + ", lname=" + lname + ", uuid=" + uuid +  "]";
	}
}
