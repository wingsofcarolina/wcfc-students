package org.wingsofcarolina.students.domain;

public interface Person {

	public String getName();
	public String getEmail();
	public String getUUID();
	public Boolean isAdmin();
	public Boolean isStudent();
	
	public static Person getPerson(String uuid) {
		
		Person person = Staff.getByUUID(uuid);
		return person;
	}
}
