package org.wingsofcarolina.students.model;

import org.wingsofcarolina.students.domain.Person;

public class User {
	private String fname;
	private String lname;
	private String email;
	private String uuid;
	private Boolean admin = false;
	private Boolean student = false;
	private Boolean instructor = false;
	
	public User(Person person) {
		this.fname = person.getFirstName();
		this.lname = person.getLastName();
		this.email = person.getEmail();
		this.uuid = person.getUUID();
		this.admin = person.isAdmin();
		this.instructor = person.isInstructor();
		this.student = person.isStudent();
	}
	
	public User(String fname, String lname, String email, String uuid) {
		this.fname = fname;
		this.lname = lname;
		this.email = email;
		this.uuid = uuid;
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

	public String getEmail() {
		return email;
	}
	
	public Boolean isAdmin() {
		return admin;
	}

	public void setAdmin(Boolean admin) {
		this.admin = admin;
	}
	
	public Boolean isStudent() {
		return student;
	}

	public Boolean isInstructor() {
		return instructor;
	}
	
	public void setInstructor(Boolean instructor) {
		this.instructor = instructor;
	}
	
	public void setStudent(Boolean student) {
		this.student = student;
	}

	public String getUUID() {
		return uuid;
	}

	@Override
	public String toString() {
		return "User [name=" + fname + ", lname=" + lname + ", email=" + email + ", UUID=" + uuid + "]";
	}

}
