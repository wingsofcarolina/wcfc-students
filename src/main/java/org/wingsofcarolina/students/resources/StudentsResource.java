package org.wingsofcarolina.students.resources;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

import javax.ws.rs.CookieParam;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.NewCookie;
import javax.ws.rs.core.Response;

import com.palantir.roboslack.api.MessageRequest;
import com.palantir.roboslack.api.attachments.Attachment;
import com.palantir.roboslack.api.attachments.Attachment.Builder;
import com.palantir.roboslack.api.attachments.components.Author;
import com.palantir.roboslack.api.attachments.components.Color;
import com.palantir.roboslack.api.attachments.components.Field;
import com.palantir.roboslack.api.attachments.components.Footer;
import com.palantir.roboslack.api.attachments.components.Title;
import com.dropbox.core.DbxException;
import com.dropbox.core.v2.files.ListFolderErrorException;

import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.domain.Staff;
import org.wingsofcarolina.students.domain.FlightRecord;
import org.wingsofcarolina.students.domain.Role;
import org.wingsofcarolina.students.domain.Student;
import org.wingsofcarolina.students.domain.VerificationCode;
import org.wingsofcarolina.students.email.EmailUtils;
import org.wingsofcarolina.students.model.User;
import org.wingsofcarolina.students.slack.Slack;
import org.wingsofcarolina.students.slack.SlackAuthService;
import org.wingsofcarolina.students.StudentsConfiguration;
import org.wingsofcarolina.students.authentication.AuthUtils;

/**
 * @author dwight
 *
 */
@Path("/")	// Note that this is actually accessed as /api due to the setUrPattern() call in StudentsService
public class StudentsResource {
	private static final Logger LOG = LoggerFactory.getLogger(StudentsResource.class);
	
	private static StudentsConfiguration config;
	private static String versionOverride = null;
	private DateTimeFormatter dateFormatGmt;

    // Slack credentials
    private static final String CLIENT_ID = "REDACTED";
    private static final String CLIENT_SECRET = "REDACTED";
	@SuppressWarnings("unused")
	private SlackAuthService slackAuth;

	private AuthUtils authUtils;

	// Root location for storing uploaded data
	private String ssroot;
	
	@SuppressWarnings("static-access")
	public StudentsResource(StudentsConfiguration config) throws IOException, ListFolderErrorException, DbxException {
		this.config = config;
		
		// Get authorization utils object instance
		authUtils = AuthUtils.instance();
		
		// Get the startup date/time format in GMT
		dateFormatGmt = DateTimeFormatter.ofPattern("yyyy/MM/dd - HH:mm:ss z");
		
        // Create Slack authentication API service object
        slackAuth = new SlackAuthService(CLIENT_ID, CLIENT_SECRET);
        
        // Student server data storage root location
        ssroot = config.getSsroot();
        if ( ! ssroot.endsWith("/")) {
        	ssroot += "/";
        }
	}

	@GET
	@Path("version")
	@Produces(MediaType.APPLICATION_JSON)
	public Response version() {
		Map<String, String> version = getBuildMetadata();
		if (version == null) {
			return Response.status(404).build();
		} else {
			return Response.ok().entity(version).build();
		}
	}
	
	@GET
	@Path("user")
	@Produces(MediaType.APPLICATION_JSON)
	public Response user(@CookieParam("wcfc.students.token") Cookie cookie) {
        Map<String, Object> reply = new HashMap<String, Object>();

        User user = authUtils.getUserFromCookie(cookie);
        
        if (user != null) {
	        reply.put("name", user.getFirstName() + " " + user.getLastName());
	        reply.put("email", user.getEmail());
	        reply.put("admin", user.isAdmin());
	        reply.put("instructor", user.isInstructor());
	        reply.put("uuid", user.getUUID());
	        
	        return Response.ok().entity(reply).build();
        } else {
        	return Response.status(404).build();
        }
	}

	@POST
	@Path("contact")
	@Produces(MediaType.APPLICATION_JSON)
	public Response contact(Map<String, String> request) throws MalformedURLException {
        Slack.instance().sendMessage(Slack.Channel.CONTACT, contactMessage(request));
		return Response.ok().build();
	}
	
	private MessageRequest contactMessage(Map<String, String> request) throws MalformedURLException {
		String name = request.getOrDefault("name", "NONE");
		String phone = request.getOrDefault("phone", "NONE");
		String email = request.getOrDefault("email", "NONE");
		String message = request.getOrDefault("message", "NONE");
		
		ZoneId zoneId = ZoneId.of("US/Eastern");
		LOG.info("Zone : {}", zoneId);
		ZonedDateTime now = LocalDateTime.now().atZone(zoneId);
		
		Builder ab = Attachment.builder()
				.fallback("Gs : " + message)
				.author(Author.of(name))
				.color(Color.good())
				.title(Title.builder()
				.text(email)
				.link(new URL("mailto:" + email))
				.build())
				.footer(Footer.builder().text("Generated By WCFC Groundschool Server")
						.icon(new URL("https://platform.slack-edge.com/img/default_application_icon.png"))
						.timestamp(now.toEpochSecond()).build());
		if ( ! phone.equals("NONE")) {
				ab.addFields(Field.builder().isShort(true).title("Phone").value(phone).build());
		}
		ab.addFields(Field.builder().isShort(false).title("Message").value(message).build());
		
//		new EmailUtils().emailAdmins(name, phone, email, message);

		MessageRequest msg = MessageRequest.builder().username("Groundschool Contact")
				.channel("contact")
				.text("*Groundschool contact sent at : " + dateFormatGmt.format(now) + "*") // + SlackMarkdown.EMOJI.decorate("new"))
				.addAttachments(ab.build())
				.build();

		return msg;
	}

	@GET
	@Path("login/{email}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response email(@PathParam("email") String email) {
		Staff student = Staff.getByEmail(email.toLowerCase());
		if (student != null) {
			new EmailUtils().emailTo(email, student.getUUID());
			return Response.ok().build();
		} else {
			Staff admin = Staff.getByEmail(email.toLowerCase());
			if (admin !=null) {
				new EmailUtils().emailTo(email, admin.getUUID());
				return Response.ok().build();
			}
		}
		LOG.info("Authentication for {}, person not found", email);
		return Response.status(404).build();
	}
	
	@SuppressWarnings("unused")
	@GET
	@Path("verify/{code}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response verify(@PathParam("code") Integer code) {

		String redirect = "/";

		VerificationCode vc = VerificationCode.getByCode(code);
		if (vc != null) {
			Staff staff = Staff.getByUUID(vc.getUUID());
			LOG.info("Authenticated user {}, code {}, admin == {}",
					staff.getFirstName() + " " + staff.getLastName(),
					vc.getCode(), staff.isAdmin());
            Slack.instance().sendString(Slack.Channel.NOTIFY, "Authenticated staff user : " + staff.getName() +
            		" " + staff.getRoles().toString());

            NewCookie newcookie = authUtils.generateCookie(staff);
	
			// Remove used verification codes
			vc.delete();
			
			// User authenticated and identified. Save the info.
			Map<String, String> target = new HashMap<String, String>();
			target.put("target", redirect);
			NewCookie cookie = authUtils.generateCookie(staff);
			return Response.ok().entity(target).header("Set-Cookie", AuthUtils.sameSite(cookie)).build();
		}
		
		return Response.status(404).build();
	}
	
	@GET
	@Path("logout")
	public Response logout(@CookieParam("wcfc.students.token") Cookie cookie) throws URISyntaxException {
		User user = AuthUtils.instance().getUserFromCookie(cookie);
		if (user != null ) {
			LOG.info("User {} / {} logged out.", user.getFirstName() + " " + user.getLastName(), user.getEmail());
		}
		return Response.ok().header("Set-Cookie", AuthUtils.instance().removeCookie()).build();
	}
	
	@POST
	@Path("addAdmin")
	@Produces(MediaType.APPLICATION_JSON)
	public Response addAdmin(Map<String, String> request) {
		String fname = request.get("firstname");
		String lname = request.get("lastname");
		String email = request.get("email");
		
		List<Role> roles = new ArrayList<Role>();
		roles.add(Role.ADMIN);
		
		Staff admin = Staff.getByEmail(email);
		if (admin == null) {
			admin = new Staff(email, fname, lname, roles);
			admin.save();
			LOG.info("Admin {}/{} added to system", fname + " " + lname, email);
		} else {
			LOG.info("Admin {} already exists", email);
		}
		
		return Response.ok().build();
	}
	
	@GET
	@Path("staff")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStaff(@CookieParam("wcfc.students.token") Cookie cookie) {
		Staff user = AuthUtils.instance().getStaffFromCookie(cookie);
		if (user != null && user.isAdmin()) {
			List<Staff> staff = Staff.getAll();
			return Response.ok().entity(staff).build();
		} else {
			return Response.status(403).build();
		}
	}
	
	@GET
	@Path("instructors")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getInstructors(@CookieParam("wcfc.students.token") Cookie cookie) {
		Staff user = AuthUtils.instance().getStaffFromCookie(cookie);
		if (user != null && user.isAdmin()) {
			List<Staff> staff = Staff.getAll();
			Iterator<Staff> it = staff.iterator();
			while (it.hasNext()) {
				Staff person = it.next();
				if ( ! person.getRoles().contains(Role.INSTRUCTOR)) {
					it.remove();
				}
			}
			return Response.ok().entity(staff).build();
		} else {
			return Response.status(403).build();
		}
	}

	@GET
	@Path("instructor/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getInstructor(@CookieParam("wcfc.students.token") Cookie cookie,
			@PathParam("id") Integer wcfcId) {
		Staff user = AuthUtils.instance().getStaffFromCookie(cookie);
		if (user != null && user.isAdmin()) {
			Staff staff = Staff.getByWcfcId(wcfcId);
			if (staff != null) {
				return Response.ok().entity(staff).build();
			} else {
				return Response.status(404).build();
			}
		} else {
			return Response.status(403).build();
		}
	}

	@POST
	@Path("instructor")
	@Produces(MediaType.APPLICATION_JSON)
	public Response createInstructor(@CookieParam("wcfc.students.token") Cookie cookie,
			Map<String, String> request) {

		List<Role> roles = new ArrayList<Role>();
		roles.add(Role.INSTRUCTOR);
		
		Staff user = AuthUtils.instance().getStaffFromCookie(cookie);
		if (user != null && user.isAdmin()) {
			Integer wcfcId = Integer.parseInt(request.get("wcfcId"));
			String fname = request.get("fname");
			String lname = request.get("lname");
			String email = request.get("email");
			String note = request.get("note");
			Boolean active = Boolean.valueOf(request.get("active"));
			
			Staff staff = Staff.getByWcfcId(wcfcId);
			if (staff == null) {
				staff = new Staff(email, fname, lname, roles);
				staff.setWcfcId(wcfcId);
				staff.setActive(active);
				if (note != null) staff.setNote(note);
				
				// Commit the instructor to the database
				staff.save();
				LOG.info("Instructor {} added", wcfcId);
				return Response.ok().entity(staff).build();
			} else {
				LOG.info("Instructor {} already exists", wcfcId);
				return Response.status(409).build();
			}
		} else {
			return Response.status(403).build();
		}
	}
	
	@PUT
	@Path("instructor")
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateInstructor(@CookieParam("wcfc.students.token") Cookie cookie,
			Map<String, String> request) {

		List<Role> roles = new ArrayList<Role>();
		roles.add(Role.INSTRUCTOR);
		
		Staff user = AuthUtils.instance().getStaffFromCookie(cookie);
		if (user != null && user.isAdmin()) {
			Integer wcfcId = Integer.parseInt(request.get("wcfcId"));
			String fname = request.get("fname");
			String lname = request.get("lname");
			String email = request.get("email");
			String note = request.get("note");
			Boolean active = Boolean.valueOf(request.get("active"));

			Staff staff = Staff.getByWcfcId(wcfcId);
			if (staff != null) {
				if (fname != null) staff.setFirstName(fname);
				if (lname != null) staff.setLastName(lname);
				if (email != null) staff.setEmail(email);
				if (note != null) staff.setNote(note);
				staff.setActive(active);
				staff.save();
				return Response.ok().entity(staff).build();
			} else {
				return Response.status(404).build();
			}
		} else {
			return Response.status(403).build();
		}
	}
	
	@GET
	@Path("students")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAllStudents(@CookieParam("wcfc.students.token") Cookie cookie) {
		
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			List<Student> students = Student.getAll(staff);
			return Response.ok().entity(students).build();
		} else {
			return Response.status(404).build();
		}
	}
	
	@GET
	@Path("students/unfinished")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStudents(@CookieParam("wcfc.students.token") Cookie cookie) {
		Map<String, Object> reply = new HashMap<String, Object>();
		
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			reply.put("instructor", staff);
			List<Student> students = Student.getAll(staff);
			Iterator<Student> it = students.iterator();
			while (it.hasNext()) {
				Student student = it.next();
				if (student.getCertificateDate() != null || student.getUploaded() == true) {
					it.remove();
				}
			}
			reply.put("students", students);
			return Response.ok().entity(reply).build();
		} else {
			return Response.status(404).build();
		}
	}

	@GET
	@Path("students/incomplete")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getIncomplete(@CookieParam("wcfc.students.token") Cookie cookie) {
		Map<String, Object> reply = new HashMap<String, Object>();
		
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			List<Student> students = Student.getAll();
			Iterator<Student> it = students.iterator();
			while (it.hasNext()) {
				Student student = it.next();
				if ( ! (student.getActive() == true &&
					    student.getUploaded() == false &&
					    student.getCertificateDate() != null))
				{
					it.remove();
				}
			}
			reply.put("students", students);
			return Response.ok().entity(reply).build();
		} else {
			return Response.status(404).build();
		}
	}

	@GET
	@Path("students/uploaded")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getUploaded(@CookieParam("wcfc.students.token") Cookie cookie) {
		
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			List<Student> students = Student.getAll();
			Iterator<Student> it = students.iterator();
			while (it.hasNext()) {
				Student student = it.next();
				if ( ! student.getUploaded() == true) {
					it.remove();
				}
			}
			return Response.ok().entity(students).build();
		} else {
			return Response.status(404).build();
		}
	}
	
	@GET
	@Path("students/active")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getActive(@CookieParam("wcfc.students.token") Cookie cookie) {
		Map<Integer,List<Student>> result = new HashMap<Integer,List<Student>>();
		
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			List<Student> students = Student.getAll();
			Iterator<Student> it = students.iterator();
			while (it.hasNext()) {
				Student student = it.next();
				boolean a = student.isActive();
				boolean b = student.getCertificateDate() == null;
				if ( a && b ) {
					if (result.get(student.getInstructor().getWcfcId()) == null) {
						result.put(student.getInstructor().getWcfcId(), new ArrayList<Student>());
					}
					List<Student> list = result.get(student.getInstructor().getWcfcId());
					list.add(student);
				}
			}

			Map<String, List<Student>> output = new HashMap<String, List<Student>> ();
	        for (Map.Entry<Integer, List<Student>> entry : result.entrySet()) {
	            Staff instructor = Staff.getByWcfcId(entry.getKey());
	            List<Student> bucket = entry.getValue();
	            String name = instructor.getFirstName() + " " + instructor.getLastName();
	            output.put(name, bucket);
	        }
	        
			return Response.ok().entity(output).build();
		} else {
			return Response.status(404).build();
		}
	}
	
	@GET
	@Path("student/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStudent(@CookieParam("wcfc.students.token") Cookie cookie,
			@PathParam("id") Integer wcfcId) {
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			Student student = Student.getByWcfcId(wcfcId);
			if (student != null) {
				if (staff.isAdmin() || student.studentFor(staff)) {
					return Response.ok().entity(student).build();
				} else {
					return Response.status(404).entity("{ \"message\" : \"Not the current instructor's student.\" }").build();
				}
			}
		}
		return Response.status(404).build();
	}

	@GET
	@Path("student/{id}/instructors")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStudentInstructors(@CookieParam("wcfc.students.token") Cookie cookie,
			@PathParam("id") Integer wcfcId) {
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			Student student = Student.getByWcfcId(wcfcId);
			if (student != null) {
				if (staff.isAdmin() || student.studentFor(staff)) {
					return Response.ok().entity(student.getInstructors()).build();
				} else {
					return Response.status(404).entity("{ \"message\" : \"Not the current instructor's student.\" }").build();
				}
			}
		}
		return Response.status(404).build();
	}
	

	@GET
	@Path("student/{id}/flights")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStudentFlights(@CookieParam("wcfc.students.token") Cookie cookie,
			@PathParam("id") Integer wcfcId) {
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			Student student = Student.getByWcfcId(wcfcId);
			if (student != null) {
				if (staff.isAdmin() || student.studentFor(staff)) {
					FlightRecord record = FlightRecord.getByWcfcId(student.getWcfcId());
					if (record != null) {
						return Response.ok().entity(record).build();
					} else {
						return Response.status(404).entity("{ \"message\" : \"No flight record exists for student.\" }").build();
					}
				} else {
					return Response.status(404).entity("{ \"message\" : \"Not the current instructor's student.\" }").build();
				}
			}
		}
		return Response.status(404).build();
	}
	
	@DELETE
	@Path("student/{id}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteStudent(@CookieParam("wcfc.students.token") Cookie cookie,
			@PathParam("id") Integer wcfcId) {
		Staff user = AuthUtils.instance().getStaffFromCookie(cookie);
		if (user != null && user.isAdmin() == true) {
			Student student = Student.getByWcfcId(wcfcId);
			if (student != null) {
				student.delete();
				return Response.ok().build();
			} else {
				return Response.status(404).build();
			}
		} else {
			return Response.status(403).build();
		}
	}
	
	@POST
	@Path("student")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response createStudent(@CookieParam("wcfc.students.token") Cookie cookie,
			Map<String, String> request) {
		Staff user = AuthUtils.instance().getStaffFromCookie(cookie);
		if (user != null && user.isAdmin() == true) {
			Integer wcfcId = Integer.parseInt(request.get("wcfcId"));
			Integer instructorId = Integer.parseInt(request.get("instructor"));

			Staff instructor = Staff.getByWcfcId(instructorId);
			Student student = Student.getByWcfcId(wcfcId);
			if (student == null) {
				// Fill up the student with all the passed values
				student = populateStudent(instructor, wcfcId, request);
				
				// Commit the student to the database
				student.save();
				LOG.info("Student {} added with instructor {}", wcfcId, instructor.getName());
				return Response.ok().entity(student).build();
			} else {
				LOG.info("Student {} already exists", wcfcId);
				return Response.status(409).build();
			}
		} else {
			return Response.status(403).build();
		}
	}

	@PUT
	@Path("student")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateStudent(@CookieParam("wcfc.students.token") Cookie cookie,
			Map<String, String> request) {
		Staff user = AuthUtils.instance().getStaffFromCookie(cookie);
		if (user != null && user.isAdmin() == true) {
			Integer wcfcId = Integer.parseInt(request.get("wcfcId"));
			Integer instructorId = Integer.parseInt(request.get("instructor"));

			Staff instructor = Staff.getByWcfcId(instructorId);
			Student student = Student.getByWcfcId(wcfcId);
			if (student != null) {
				// Fill up the student with all the passed values
				student = populateStudent(student, instructor, wcfcId, request);
				
				// Commit the student to the database
				student.save();
				LOG.info("Student {} updated, instructor {}", wcfcId, instructor.getName());
				return Response.ok().entity(student).build();
			} else {
				LOG.info("Student {} doesn't exist, so can't update.", wcfcId);
				return Response.status(405).build();
			}
		} else {
			return Response.status(403).build();
		}
	}
	
	private Student populateStudent(Staff instructor, Integer wcfcId, Map<String, String> request) {
		return this.populateStudent(null, instructor, wcfcId, request);
	}
	
	private Student populateStudent(Student student, Staff instructor, Integer wcfcId, Map<String, String> request) {
		String fname = request.get("fname");
		String lname = request.get("lname");
		String startDate = request.get("startDate");
		Double startHours = 0.0;
		if (request.get("startHours") != null) {
			startHours = Double.parseDouble(request.get("startHours"));
		}

		// Set the starting state for a new student, otherwise just update
		if (student == null) {
			student = new Student(fname, lname, wcfcId);
			student.setStart(instructor, startDate, startHours);
		} else {
			// If the instructor has changed, add the new one, otherwise skip this
			Integer instructorId = instructor.getWcfcId();
			Integer currentId = student.getInstructor().getWcfcId();
			if (instructorId.compareTo(currentId) != 0) {
				student.addInstructor(instructor);
			}
		}
		
		String soloDate = request.get("soloDate");
		if (soloDate != null&& ( ! soloDate.isEmpty())) {
			student.setSoloDate(soloDate);
			if (request.get("soloHours") != null) {
				student.setSoloHours(Double.parseDouble(request.get("soloHours")));
			}
		} else {
			student.setSoloDate(null);
			student.setSoloHours(null);
		}
		String certificateDate = request.get("certificateDate");
		if (certificateDate != null && ( ! certificateDate.isEmpty())) {
			student.setCertificateDate(certificateDate);
			if (request.get("certificateHours") != null) {
				student.setCertificateHours(Double.parseDouble(request.get("certificateHours")));
			}
		} else {
			student.setCertificateDate(null);
			student.setCertificateHours(null);
		}
		String note = request.get("note");
		if (note != null) {
			student.setNote(note);
		}
		student.setActive(Boolean.valueOf(request.get("active")));
		student.setExclude(Boolean.valueOf(request.get("exclude")));

		return student;
	}
	
	@POST
	@Path("upload")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Produces(MediaType.APPLICATION_JSON)
	public Response upload(@CookieParam("wcfc.students.token") Cookie cookie,
			@FormDataParam("wcfcId") Integer wcfcId,
			@FormDataParam("checkride") String checkride,
			@FormDataParam("file") InputStream uploadedInputStream,
			@FormDataParam("file") FormDataContentDisposition fileDetails)
			throws Exception {
		
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff.isAdmin()) {
			FlightRecord record = FlightRecord.getByWcfcId(wcfcId);
			if (record != null) {
				// Any existing record is being replaced, wholesale, by the new
				record.delete();
			}
			
			Student student = Student.getByWcfcId(wcfcId);

			String fileName = ssroot + wcfcId + "-" + student.getFirstName() + "-" + student.getLastName() + ".data";
			File file = new File(fileName);
			try(OutputStream outputStream = new FileOutputStream(file)){
			    IOUtils.copy(uploadedInputStream, outputStream);
			    IOUtils.closeQuietly(outputStream);
			} catch (IOException e) {
			    LOG.debug("Could not create upload save file : {}", fileName);
			}

			FileInputStream savedInputStream = new FileInputStream(file);
			record = new FlightRecord(wcfcId, checkride, savedInputStream);
			record.save();
			savedInputStream.close();
			
			// Mark the student as having completed training
			student.setUploaded(true);
			student.setActive(false);
			student.save();
		}

		return Response.ok().entity("{}").build();
	}

	public static Map<String, String> getBuildMetadata() {
		Map<String, String> version = new HashMap<String, String>();
		
		if (config.getMode().equals("DEV")) {
            if (versionOverride != null) {
            	version.put("version", versionOverride);
            } else {
            	version.put("version", "DEV");
            }
            version.put("build", "DEV");
            return version;
		} else {
		    Enumeration<URL> resEnum;
		    try {
		        resEnum = StudentsResource.class.getClassLoader().getResources(JarFile.MANIFEST_NAME);
		        while (resEnum.hasMoreElements()) {
		            URL url = resEnum.nextElement();
		            InputStream is = url.openStream();
		            if (is != null) {
		                Manifest manifest = new Manifest(is);
		                Attributes mainAttribs = manifest.getMainAttributes();
		                version.put("version", mainAttribs.getValue("Git-Build-Version"));
		                version.put("build", mainAttribs.getValue("Git-Commit-Id"));
		                if (version != null) {
		                    return version;
		                }
		            }
		        }
		    } catch (IOException e1) {
		        // Silently ignore wrong manifests on classpath?
		    	LOG.info("IOException during manifest retrieval : {}", e1);
		    }
		    return null; 
		}
	}
}