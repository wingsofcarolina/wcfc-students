package org.wingsofcarolina.students.resources;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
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
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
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
import com.fasterxml.jackson.databind.ObjectMapper;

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
import org.wingsofcarolina.students.common.APIException;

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
	private SlackAuthService slackAuth;

	private AuthUtils authUtils;
	private boolean authEnabled = false;
	private boolean mockAdmin = false;
	private String mockUser = null;
	
	private ObjectMapper mapper;

	@SuppressWarnings("static-access")
	public StudentsResource(StudentsConfiguration config) throws IOException, ListFolderErrorException, DbxException {
		this.config = config;
		
		// See if we have turned auth on
		authEnabled = config.getAuth();
		mockAdmin = config.getMockAdmin();
		mockUser = config.getMockUser();
		
		// Get authorization utils object instance
		authUtils = AuthUtils.instance();
		
		// For JSON serialization/deserialization
		mapper = new ObjectMapper();
		
		// Get the startup date/time format in GMT
		dateFormatGmt = DateTimeFormatter.ofPattern("yyyy/MM/dd - HH:mm:ss z");
		
        // Create Slack authentication API service object
        slackAuth = new SlackAuthService(CLIENT_ID, CLIENT_SECRET);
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
	public Response contact(Map<String, String> request) {
        Slack.instance().sendMessage(Slack.Channel.CONTACT, contactMessage(request));
		return Response.ok().build();
	}
	
	private MessageRequest contactMessage(Map<String, String> request) {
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
				.link(url("mailto:" + email))
				.build())
				.footer(Footer.builder().text("Generated By WCFC Groundschool Server")
						.icon(url("https://platform.slack-edge.com/img/default_application_icon.png"))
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
			return Response.status(401).build();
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
			return Response.status(401).build();
		}
	}

	@GET
	@Path("statistics")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStatistics(@CookieParam("wcfc.students.token") Cookie cookie) {
		User user = AuthUtils.instance().getUserFromCookie(cookie);
		
		Statistics statistics = Student.getStatistics();
	
		return Response.ok().entity(statistics).build();
	}
	
	@GET
	@Path("students")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStudents(@CookieParam("wcfc.students.token") Cookie cookie) {
		Map<String, Object> reply = new HashMap<String, Object>();
		
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			reply.put("instructor", staff);
			reply.put("students", Student.getAll(staff));
			return Response.ok().entity(reply).build();
		} else {
			return Response.status(404).build();
		}
	}

	@GET
	@Path("student/{member}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getStudents(@CookieParam("wcfc.students.token") Cookie cookie,
			@PathParam("member") Integer member) {
		Staff staff = AuthUtils.instance().getStaffFromCookie(cookie);
		if (staff != null) {
			Student student = Student.getByMemberNumber(member);
			if (student != null && student.studentFor(staff)) {
				return Response.ok().entity(student).build();
			} else {
				return Response.status(404).build();
			}
		} else {
			return Response.status(404).build();
		}
	}

	@DELETE
	@Path("student/{member}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteStudent(@CookieParam("wcfc.students.token") Cookie cookie,
			@PathParam("member") Integer member) {
		User user = AuthUtils.instance().getUserFromCookie(cookie);
		if (user != null && user.isAdmin() == true) {
			Student student = Student.getByMemberNumber(member);
			if (student != null) {
				student.delete();
				return Response.ok().build();
			} else {
				return Response.status(404).build();
			}
		} else {
			return Response.status(401).build();
		}
	}
	
	
	@POST
	@Path("addStudent")
	@Produces(MediaType.APPLICATION_JSON)
	public Response addStudent(@CookieParam("wcfc.students.token") Cookie cookie,
			Map<String, String> request) {
		User user = AuthUtils.instance().getUserFromCookie(cookie);
		if (user != null && user.isAdmin() == true) {
			String instructor = request.get("instructor");
			String startDate = request.get("startDate");
			Double hours = Double.parseDouble(request.get("hours"));
			Integer member = Integer.parseInt(request.get("member"));
			String fname = request.get("firstname");
			String lname = request.get("lastname");
			
			Staff staff = Staff.getByEmail(instructor);
			Student student = Student.getByMemberNumber(member);
			if (student == null) {
				student = new Student(fname, lname, member);
				student.setStart(staff, startDate, 0.0);
				student.save();
				LOG.info("Student {} added with instructor {}", member, instructor);
			} else {
				LOG.info("Student {} already exists", member);
			}
			
			return Response.ok().build();
		} else {
			return Response.status(401).build();
		}
	}

	@POST
	@Path("upload")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Produces(MediaType.APPLICATION_JSON)
	public Response upload(
			@FormDataParam("member") Integer member,
			@FormDataParam("checkride") String checkride,
			@FormDataParam("file") InputStream uploadedInputStream,
			@FormDataParam("file") FormDataContentDisposition fileDetails)
			throws Exception {
		
		FlightRecord record = new FlightRecord(member, checkride, uploadedInputStream);
		record.save();

		return Response.ok().entity("{}").build();
	}
	
    private static URL url(String url) {
        try {
            return new URL(url);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException(e.getLocalizedMessage(), e);
        }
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
