package org.wingsofcarolina.students.domain;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import org.bson.types.ObjectId;
import org.wingsofcarolina.students.domain.dao.FlightRecordDAO;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.opencsv.CSVReader;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Transient;

@Entity("FlightRecord")
public class FlightRecord {
	private static FlightRecordDAO dao = new FlightRecordDAO();
	
	@Id
	@JsonIgnore
	private ObjectId id;

	private Integer wcfcId;
	private Integer count;
	private int completed;
	private Integer didnotfly = 0;
	private Double hoursTotal = 0.0;
	private Double mean;
	private Double median;
	private Double standardDeviation;
	@Transient
	private LocalDate lastDate = null;

	List<Flight> flights = new ArrayList<Flight>();

	public FlightRecord() {}
	
	public FlightRecord(Integer wcfcId, String checkride, InputStream is) throws Exception {
		this.wcfcId = wcfcId;
		
		LocalDate cutoff = Flight.parseDate(checkride);
		
		List<String[]> lines = readAllLines(is);
		
		Iterator<String[]> it = lines.iterator();
		while (it.hasNext()) {
			String[] line = it.next();
			// Only process "A" records, which are aircraft
			// credit transactions. As per Sue Davis.
			if ( ! line[4].equals("A")) {
				it.remove();
			} else {
				Flight flight = new Flight(wcfcId, line);
				if ( ! flight.getDate().isAfter(cutoff)) {
					flight.save();
					flights.add(flight);
				}
				
				if (flight.getHours() == 0.0) didnotfly++;
			}
		}
		
		// Sort by date
		flights.sort(Comparator.comparing(Flight::getDate));
		
		// Then calculate the stats
		calculateStatistics();
	}
	
	public Integer getWcfcId() {
		return wcfcId;
	}

	public List<String[]> readAllLines(InputStream is) throws Exception {
	    try (Reader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
	        try (CSVReader csvReader = new CSVReader(reader)) {
	            return csvReader.readAll();
	        }
	    }
	}
	
	private void calculateStatistics() {
		LocalDate date = null;
		Double varianceTotal = 0.0;

		// Calculate the total number of hours and the mean 
		// number of days between flights.
		List<Long> daysBetween = new ArrayList<Long>();
		Iterator<Flight> frit = flights.iterator();
		while (frit.hasNext()) {
			Flight record = frit.next();
			
			date = record.getDate();

			// Don't include a record if it was a "did not fly"
			if (record.getHours() != 0.0) {
				hoursTotal += record.getHours(); 
				
				if (lastDate != null) {
					long days = ChronoUnit.DAYS.between(lastDate, date);
					daysBetween.add(days);
					varianceTotal += days;
				}
			}
			lastDate = date;
		}
		
		// Calculate the mean days between flights
		mean = varianceTotal / (daysBetween.size() - didnotfly);
		
		// Calculate the standard deviation
		Double intermediate = 0.0;
		Iterator<Long> it = daysBetween.iterator();
		while (it.hasNext()) {
			Double value = it.next() - mean;
			intermediate += (value * value);
		}
		Double deviation = intermediate / (daysBetween.size() - didnotfly);
		
		// Determine the median value
		median = median(daysBetween);
		
		// Save statistics
		count = flights.size();
		completed = count - didnotfly;
		mean = Math.round(mean*100.0)/100.0;
		standardDeviation = Math.round(deviation*100.0)/100.0;
		
//		System.out.println("Total flight records                       : " + count);
//		System.out.println("Total flights notflown                     : " + didnotfly);
//		System.out.println("Total flights (minus didnotflys)           : " + completed);
//		System.out.println("Total flight hours                         : " + hoursTotal);
//		System.out.println("Mean value of days between flights         : " + mean);
//		System.out.println("Median value of days between flights       : " + median);
//		System.out.println("Standard Deviation of days between flights : " + standardDeviation);

	}
	
    public static Double median(List<Long> values) {
        Collections.sort(values);

        if ( ! values.isEmpty()) {
	        if (values.size() % 2 == 1) {
	        	return values.get((values.size() + 1) / 2 - 1).doubleValue();
	        } else {
	            double lower = values.get(values.size() / 2 - 1);
	            double upper = values.get(values.size() / 2);
	
	            return (lower + upper) / 2.0;
	        }
        } else {
        	return 0.0;
        }
    }
    
	public Integer getCount() {
		return count;
	}

	public void setCount(Integer count) {
		this.count = count;
	}

	public int getCompleted() {
		return completed;
	}

	public void setCompleted(int completed) {
		this.completed = completed;
	}

	public Integer getDidnotfly() {
		return didnotfly;
	}

	public void setDidnotfly(Integer didnotfly) {
		this.didnotfly = didnotfly;
	}

	public Double getHoursTotal() {
		return hoursTotal;
	}

	public void setHoursTotal(Double hoursTotal) {
		this.hoursTotal = hoursTotal;
	}

	public Double getMean() {
		return mean;
	}

	public void setMean(Double mean) {
		this.mean = mean;
	}

	public Double getMedian() {
		return median;
	}

	public void setMedian(Double median) {
		this.median = median;
	}

	public Double getStandardDeviation() {
		return standardDeviation;
	}

	public void setStandardDeviation(Double standardDeviation) {
		this.standardDeviation = standardDeviation;
	}

	public LocalDate getLastDate() {
		return lastDate;
	}

	public void setLastDate(LocalDate lastDate) {
		this.lastDate = lastDate;
	}

	public List<Flight> getFlights() {
		return flights;
	}

	public void setFlights(List<Flight> flights) {
		this.flights = flights;
	}

	public void setWcfcId(Integer wcfcId) {
		this.wcfcId = wcfcId;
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
	
	public static FlightRecord getByID(long id) {
		return (FlightRecord) dao.getByID(id);
	}


	public static FlightRecord getByWcfcId(Integer memberID) {
		return (FlightRecord) dao.getByWcfcId(memberID);
	}

	public void save() {
		dao.save(this);
	}
	
	public void delete() {
		dao.delete(this);
	}

	@Override
	public String toString() {
		return "FlightRecord [wcfcId=" + wcfcId + ", didnotfly=" + didnotfly + ", hoursTotal=" + hoursTotal + "]";
	}
}