package org.wingsofcarolina.students.resources;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.dropbox.core.DbxException;
import com.dropbox.core.v2.files.ListFolderErrorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.StudentsConfiguration;
import org.wingsofcarolina.students.domain.Staff;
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
		
		List<Role> roles = new ArrayList<Role>();
		roles.add(Role.ADMIN);
		roles.add(Role.INSTRUCTOR);
		
		staff = new Staff("dfrye@planez.co", "Dwight", "Frye", roles);
		staff.setMemberNumber(1143);
		staff.save();
		staff = new Staff("george.scheer@gmail.com", "George", "Scheer", roles);
		staff.setMemberNumber(132);
		staff.save();
		new Staff("cfi@wingsofcarolina.org", staff).save();
		
		// Sue is staff, but not instructor
		roles = new ArrayList<Role>();
		roles.add(Role.ADMIN);
		staff = new Staff("sue.davis@wingsofcarolina.org", "Sue", "Davis", roles);
		staff.setMemberNumber(2412);
		staff.save();
		new Staff("bookkeeper@wingsofcarolina.org", staff).save();
		
		staff = new Staff("snowlprd018@gmail.com", "Admin", "Only", roles);
		staff.setMemberNumber(9998);
		staff.save();

		return Response.ok().entity("{}").build();
	}
	
	@GET
	@Path("makeUsers")
	@Produces(MediaType.APPLICATION_JSON)
	public Response makeUsers() {
		List<Role> roles = new ArrayList<Role>();
		roles.add(Role.INSTRUCTOR);
		new Staff("dwightrfrye@gmail.com", "John Q.", "Instructor", roles).save();

		return Response.ok().entity("{}").build();
	}
	
	@GET
	@Path("makeStudents")
	@Produces(MediaType.APPLICATION_JSON)
	public Response makeStudents() {
		Student student;
		Staff instructor = Staff.getByEmail("dfrye@planez.co");

        // Keith Woodie
		student = new Student("Keith", "Woodie", "kwoodie@gmail.com", 2888);
		student.setStart(instructor, "06/17/2023", 0.0);
		student.setSoloDate("12/15/2023");
		student.setSoloHours(46.1);
		student.setCertificateDate("09/11/2024");
		student.setCertificateHours(131.6);
		student.save();

        // Nicole and Junior only get one instructor
		student = new Student("Nicole", "Caruso", "nicole@gmail.com", 2911);
		student.setStart(instructor, "08/25/2023", 0.0);
		student.setSoloDate("07/02/2024");
		student.setSoloHours(50.2);
		student.save();

		student = new Student("Junior", "Stone", "junior@gmail.com", 3036);
		student.setStart(instructor, "10/10/2024", 0.0);
		student.save();

		// Houston gets two instructors
		student = new Student("Houston", "Elarbee", "houstone@gmail.com", 2942);
		student.setStart(instructor, "10/20/2023", 0.0);
		student.save();
		
		// Random gets one instructor, different from Nicole and Junior
		instructor = Staff.getByEmail("dwightrfrye@gmail.com");
		student = new Student("J. Random", "Student", "random@gmail.com", 9999);
		student.setStart(instructor, "10/20/2023", 0.0);
		student.save();

		return Response.ok().entity("{}").build();
	}

	public static Date convertToDate(LocalDate localDate) {
	    return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}
}