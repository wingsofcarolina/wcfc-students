package org.wingsofcarolina.students.domain;

import java.util.List;

import org.bson.types.ObjectId;
import org.wingsofcarolina.students.domain.dao.AliasDAO;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;

@Entity("Alias")
public class Alias {
	private static AliasDAO dao = new AliasDAO();
	
	@Id
	@JsonIgnore
	private ObjectId id;
	
	private String email;
	@Reference
	private Staff staff;

	public Alias() {}
	
	public Alias(String email, Staff staff) {
		this.email = email;
		this.staff = staff;
	}
	
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Staff getStaff() {
		return staff;
	}

	public void setStaff(Staff staff) {
		this.staff = staff;
	}

	@Override
	public String toString() {
		return "Alias [email=" + email + ", staff=" + staff + "]";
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
	public static List<Alias> getAll() {
		return (List<Alias>) dao.getAll();
	}

	public static Alias getByID(long id) {
		return (Alias) dao.getByID(id);
	}

	public static Alias getByEmail(String email) {
		return dao.getByEmail(email);
	}
	
	public void save() {
		dao.save(this);
	}
	
	public void delete() {
		dao.delete(this);
	}
}
