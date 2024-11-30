package org.wingsofcarolina.students.domain;

import java.util.Date;

import dev.morphia.annotations.Embedded;

@Embedded
public class Triple {
	String staffUuid;
	Date startDate;
	Double startHours;
	
	public Triple() {}
	
	public Triple(String uuid, Date date, Double hours) {
		staffUuid = uuid;
		startDate = date;
		startHours = hours;
	}
	public String getStaffUuid() {
		return staffUuid;
	}
	public Date getStartDate() {
		return startDate;
	}
	public Double getStartHours() {
		return startHours;
	}
}
