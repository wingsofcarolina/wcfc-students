package org.wingsofcarolina.students.resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.dropbox.core.DbxException;
import com.dropbox.core.v2.files.ListFolderErrorException;
import com.github.javafaker.Faker;
import com.github.javafaker.Lorem;
import com.opencsv.CSVReader;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.StudentsConfiguration;
import org.wingsofcarolina.students.domain.Staff;
import org.wingsofcarolina.students.domain.Alias;
import org.wingsofcarolina.students.domain.Flight;
import org.wingsofcarolina.students.domain.FlightRecord;
import org.wingsofcarolina.students.domain.Role;
import org.wingsofcarolina.students.domain.Student;

/**
 * @author dwight
 *
 */
@Path("/test")	// Note that this is actually accessed as /api due to the setUrPattern() call in StudentsService
public class TestResource {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(TestResource.class);
	
	@SuppressWarnings("unused")
	private static StudentsConfiguration config;

	@SuppressWarnings("static-access")
	public TestResource(StudentsConfiguration config) throws IOException, ListFolderErrorException, DbxException {
		this.config = config;
	}
	
	@GET
	@Path("makeAll")
	@Produces(MediaType.APPLICATION_JSON)
	public Response makeAll() {
		makeAdmins();
		makeUsers();
		makeStudents();

		return Response.ok().entity("{}").build();
	}

	@GET
	@Path("makeAdmins")
	@Produces(MediaType.APPLICATION_JSON)
	public Response makeAdmins() {
		Staff staff;
		Alias alias;
		
		List<Role> roles = new ArrayList<Role>();
		roles.add(Role.ADMIN);
		roles.add(Role.INSTRUCTOR);
		
		staff = new Staff("dfrye@planez.co", "Dwight", "Frye", roles);
		staff.setWcfcId(1143);
		staff.save();
		staff = new Staff("george.scheer@gmail.com", "George", "Scheer", roles);
		staff.setWcfcId(132);
		staff.save();
		alias = new Alias("cfi@wingsofcarolina.org", staff);
		alias.save();
		staff = new Staff("sue@mydavis.com", "Sue", "Instructor", roles);
		staff.setWcfcId(2412);
		staff.save();
		
		// Sue as staff, but not instructor
		roles = new ArrayList<Role>();
		roles.add(Role.ADMIN);
		staff = new Staff("sue.davis@wingsofcarolina.org", "Sue", "Davis", roles);
		staff.setWcfcId(2412);
		staff.save();
		
		staff = new Staff("snowlprd018@gmail.com", "Admin", "Only", roles);
		staff.setWcfcId(9998);
		staff.save();

		return Response.ok().entity("{}").build();
	}
	
	@GET
	@Path("makeUsers")
	@Produces(MediaType.APPLICATION_JSON)
	public Response makeUsers() {
		List<Role> roles = new ArrayList<Role>();
		roles.add(Role.INSTRUCTOR);
		Staff staff = new Staff("dwightrfrye@gmail.com", "John Q.", "Instructor", roles);
		staff.setWcfcId(9997);
		staff.save();

		return Response.ok().entity("{}").build();
	}
	
	@GET
	@Path("makeStudents")
	@Produces(MediaType.APPLICATION_JSON)
	public Response makeStudents() {
		Student student;
		Staff instructor = Staff.getByEmail("dfrye@planez.co");

        // Keith Woodie
		student = new Student("Keith", "Woodie", 2888);
		student.setStart(instructor, "06/17/2023", 0.0);
		student.setSoloDate("12/15/2023");
		student.setSoloHours(46.1);
		student.setCertificateDate("09/11/2024");
		student.setCertificateHours(131.6);
		student.save();
		
		// Hao Zhang
		student = new Student("Hao", "Zhang", 2662);
		student.setStart(instructor, "6/11/2021", 0.0);
		student.setSoloDate("4/15/2022");
		student.setSoloHours(49.7);
		student.setCertificateDate("4/11/2023");
		student.setCertificateHours(121.3);
		student.setNote("Checkride rescheduled twice due to COVID");
		student.save();

        // Nicole and Junior only get one instructor
		student = new Student("Nicole", "Caruso", 2911);
		student.setStart(instructor, "08/25/2023", 0.0);
		student.setSoloDate("07/02/2024");
		student.setSoloHours(50.2);
		student.save();

		student = new Student("Junior", "Stone", 3036);
		student.setStart(instructor, "10/10/2024", 0.0);
		student.save();

		// Houston gets two instructors
		student = new Student("Houston", "Elarbee", 2942);
		student.setStart(instructor, "10/20/2023", 0.0);
		student.save();
		
		// Random gets one instructor, different from Nicole and Junior
		instructor = Staff.getByEmail("dwightrfrye@gmail.com");
		student = new Student("J. Random", "Student", 9999);
		student.setStart(instructor, "10/20/2023", 0.0);
		student.save();

		// Now fabricate more dummy data
		makeData();
		
		return Response.ok().entity("{}").build();
	}

	public static Date convertToDate(LocalDate localDate) {
	    return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}
	
	private Double[] hours = { 70.87, 106.92, 77.75, 59.03, 84.7, 64.04, 70.99, 80.24,
	        65.18, 67.86, 69.23, 94.61, 71.47, 82.57, 86.13, 74.96, 73.43, 86.54,
	        69.96, 68.65, 79.25, 107.55, 87.73, 81.88, 63.68 };
	
	@GET
	@Path("makeData")
	@Produces(MediaType.APPLICATION_JSON)
	public Response makeData() {
		String[] instructors = { "dfrye@planez.co", "george.scheer@gmail.com", "dwightrfrye@gmail.com", "sue@mydavis.com" };
		Staff instructor = Staff.getByEmail(instructors[0]);
	
		Integer member = 9000;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

		Random r = new Random();
		double low = 3.0;
		double high = 10.0;
		
		Faker faker = new Faker();

		for (int i = 0; i < hours.length; i++) {
			instructor = Staff.getByEmail(instructors[i % 4]);

			String fname = faker.name().firstName();
			String lname = faker.name().lastName();
			Date date = faker.date().past(365, TimeUnit.DAYS);
			LocalDate ldate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
			Student student = new Student(fname, lname, member++);
			student.setStart(instructor, ldate.format(formatter), 0.0);

			double noise = r.nextDouble(high-low) + low;
			student.setSoloHours(hours[i]-40+noise);
			student.setSoloDate(ldate.plusMonths(7).format(formatter));
			student.setCertificateHours(hours[i]);
			student.setCertificateDate(ldate.plusMonths(12).format(formatter));
			
			student.setNote(faker.lorem().sentence());
			
			student.save();
			
			System.out.println(student);
		}
		return Response.ok().entity("{}").build();
	}
	
	@GET
	@Path("clearData/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response clearData(@PathParam("id") Integer wcfcId) {
		
		Student student = Student.getByWcfcId(wcfcId);
		FlightRecord record = FlightRecord.getByWcfcId(wcfcId);
		
		if (student != null && record != null) {
			student.setUploaded(false);
			student.save();
			record.delete();
		}
		
		return Response.ok().entity("{}").build();
	}
}