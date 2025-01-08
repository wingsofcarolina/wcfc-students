package org.wingsofcarolina.students.domain;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

import org.bson.types.ObjectId;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Transient;
import org.wingsofcarolina.students.domain.dao.StaffDAO;
import org.wingsofcarolina.students.persistence.Persistence;

@Entity("Staff")
public class Staff {
	private static StaffDAO dao = new StaffDAO();
	
	@Id
	@JsonIgnore
	private ObjectId id;
	
	private long userId;
	private String email;
	private String fname;
	private String lname;
	private String uuid;
	private Integer wcfcId;
	private Boolean active;
	@JsonIgnore
	private String password;
	@Transient
	private String token;
	
	@JsonIgnore
	private List<Role> roles;

	private String note;
	
	public static String ID_KEY = "Staff";

	public Staff() {}
	
	public Staff(String email, String fname, String lname, List<Role> roles) {
		this.email = email;
		this.fname = fname;
		this.lname = lname;
		this.roles = roles;
		this.active = true;
		this.uuid = UUID.randomUUID().toString();
		this.userId = Persistence.instance().getID(ID_KEY, 1000);
	}

	public long getId() {
		return userId;
	}
	
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
	public String getUUID() {
		return uuid;
	}
	

	public void setWcfcId(int wcfcId) {
		this.wcfcId = wcfcId;
	}
	
	public Integer getWcfcId() {
		return wcfcId;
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

	@JsonIgnore
	public String getName() {
		return fname + " " + lname;
	}
	
	public Boolean isAdmin() {
		if (roles != null) {
			return roles.contains(Role.ADMIN);
		} else {
			return false;
		}
	}
	
	public Boolean isInstructor() {
		if (roles != null) {
			return roles.contains(Role.INSTRUCTOR);
		} else {
			return false;
		}
	}
	
	public Boolean isStudent() {
		return false;
	}
	
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
	
	public List<Role> getRoles() {
		return roles;
	}
	
	public List<Role> addRole(Role role) {
		roles.add(role);
		return roles;
	}
	
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}
	
	public void activate() {
		this.active = true;
		save();
	}
	
	public void deactivate() {
		this.active = false;
		save();
	}

	public int compareTo(Staff staff) {
		return this.wcfcId.compareTo(staff.getWcfcId());
	}

	public Integer getStudentCount() {
		return getStudents().size();
	}
	
	@JsonIgnore
	public List<Student> getStudents() {
		List<Student> students = Student.getAll();
		Iterator<Student> it = students.iterator();
		while (it.hasNext()) {
			Student student = it.next();
			Staff instructor = student.getInstructor();
			if (instructor.compareTo(this) != 0) {
				it.remove();
			}
		}
		return students;
	}
	
	@JsonIgnore
	public List<Student> getActiveStudents() {
		List<Student> students = Student.getAll();
		Iterator<Student> it = students.iterator();
		while (it.hasNext()) {
			Student student = it.next();
			if (student.isActive() == true) {
			Staff instructor = student.getInstructor();
				if (instructor.compareTo(this) != 0) {
					it.remove();
				}
			} else {
				it.remove();
			}
		}
		return students;
	}
	
	@Override
	public String toString() {
		return "Staff [email=" + email + ", firstname=" + fname + ", lastname=" + lname + ", isAdmin=" + isAdmin() + "]";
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
	public static List<Staff> getAll() {
		return (List<Staff>) dao.getAll();
	}

	public static Staff getByID(long id) {
		return (Staff) dao.getByID(id);
	}

	public static Staff getByUUID(String uuid) {
		return dao.getByUUID(uuid);
	}

	public static Staff getByEmail(String email) {
		return dao.getByEmail(email);
	}
	
	public static Staff getByWcfcId(Integer member) {
		return dao.getByWcfcId(member);
	}
	
	public void save() {
		dao.save(this);
	}
	
	public void delete() {
		dao.delete(this);
	}
}
