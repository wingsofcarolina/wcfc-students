package org.wingsofcarolina.students.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.bson.types.ObjectId;
import org.wingsofcarolina.students.domain.dao.FlightDAO;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;

@Entity("Flights")
public class Flight {
	private static FlightDAO dao = new FlightDAO();
	
	@Id
	@JsonIgnore
	private ObjectId id;


	private Integer member;
	private LocalDate date;
	private Double hours;
	private String aircraft;
	
	public Flight() {}
	
	public Flight(Integer member , String[] line) {
		this.member = member;
		
		date = null;
		hours = Double.parseDouble(line[4]);
		aircraft = line[5];
		
		date = parseDate(line[2]);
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
	
	public Integer getMemberNumber() {
		return member;
	}
	
	public LocalDate getDate() {
		return date;
	}

	public Double getHours() {
		return hours;
	}

	public String getAircraft() {
		return aircraft;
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
	
	public static Flight getByID(long id) {
		return (Flight) dao.getByID(id);
	}

	public static List<Flight> getByMemberNumber(Integer member) {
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
		return "FlightRecord [date=" + date + ", hours=" + hours + ", aircraft=" + aircraft + "]";
	}
}