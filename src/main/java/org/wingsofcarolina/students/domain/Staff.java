package org.wingsofcarolina.students.domain;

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
public class Staff implements Person {
	private static StaffDAO dao = new StaffDAO();
	
	@Id
	@JsonIgnore
	private ObjectId id;
	
	private long userId;
	private String email;
	private String name;
	private String uuid;
	private Boolean active;
	@JsonIgnore
	private String password;
	@Transient
	private String token;
	private List<Role> roles;
	
	public static String ID_KEY = "Staff";

	public Staff() {}
	
	public Staff(String email, String fullName, List<Role> roles) {
		this.email = email;
		this.name = fullName;
		this.roles = roles;
		this.active = true;
		this.uuid = UUID.randomUUID().toString();
		this.userId = Persistence.instance().getID(ID_KEY, 1000);
	}
	
	public Staff(String email, Staff admin) {
		this.email = email;
		this.name = admin.getName();
		this.roles = admin.getRoles();
		this.uuid = admin.getUUID();
		this.userId = Persistence.instance().getID(ID_KEY, 1000);
	}

	public long getId() {
		return userId;
	}
	
	public String getEmail() {
		return email;
	}

	public String getUUID() {
		return uuid;
	}
	
	public String getName() {
		return name;
	}

	public void setFullName(String fullName) {
		this.name = fullName;
	}

	public Boolean isAdmin() {
		if (roles != null) {
			return roles.contains(Role.ADMIN);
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

	public void activate() {
		this.active = true;
		save();
	}
	
	public void deactivate() {
		this.active = false;
		save();
	}

	@Override
	public String toString() {
		return "Staff [email=" + email + ", name=" + name + ", isAdmin=" + isAdmin() + "]";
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
	
	public void save() {
		dao.save(this);
	}
	
	public void delete() {
		dao.delete(this);
	}
}
