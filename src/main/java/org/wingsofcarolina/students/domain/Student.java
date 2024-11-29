package org.wingsofcarolina.students.domain;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.bson.types.ObjectId;
import org.wingsofcarolina.students.domain.dao.StudentDAO;
import org.wingsofcarolina.students.persistence.Persistence;
import org.wingsofcarolina.students.resources.Statistics;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;

@Entity("Students")
public class Student implements Person {
	private static StudentDAO dao = new StudentDAO();
	
	@Id
	@JsonIgnore
	private ObjectId id;

	private long userId;
	private String email;
	private String name;
	private String uuid;
	
	private Boolean active;
	private Date startDate;
	private Double startHours;
	private Date soloDate;
	private Double soloHours;
	private Date certificateDate;
	private Double certificateHours;
	
	private List<Staff> instructors = new ArrayList<Staff>();
	private Map<String, Double>hours = new HashMap<String, Double>();
	
	public static String ID_KEY = "Students";
	
	public Student() {}
	
	public Student(String name, String email) {
		this.active = true;
		this.name = name;
		this.email = email;
		this.uuid = UUID.randomUUID().toString();
		this.userId = Persistence.instance().getID(ID_KEY, 1000);
	}
	
	public long getUserId() {
		return userId;
	}
	
	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getEmail() {
		return email;
	}

	@Override
	public String getUUID() {
		return uuid;
	}

	public Date getStartDate() {
		return startDate;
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
		addInstructor(instructor, this.startDate, this.startHours);
	}
	
	private Date convertToDate(String date) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.ENGLISH);
        LocalDate localdate = LocalDate.parse(date, formatter);
	    return Date.from(localdate.atStartOfDay(ZoneId.systemDefault()).toInstant());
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

	@Override
	public Boolean isAdmin() {
		return false;
	}

	@Override
	public Boolean isStudent() {
		return true;
	}

	public Staff addInstructor(Staff instructor,Date date, Double hours) {
		if (instructor != null) {
			instructors.add(instructor);
		}
		return instructor;
	}
	
	public List<Staff> getAdmins() {
		return instructors;
	}
	
	public Map<String, Double> getHours() {
		return hours;
	}
	

	public List<Staff> getInstructors() {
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

	public static Student getByEmail(String email) {
		return dao.getByEmail(email);
	}
	
	public void save() {
		dao.save(this);
	}
	
	public void delete() {
		dao.delete(this);
	}

	public static Student getByMember(String member) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public String toString() {
		return "Student [userId=" + userId + ", email=" + email + ", name=" + name + ", uuid=" + uuid +  "]";
	}
}
