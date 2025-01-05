package org.wingsofcarolina.students.resources;

import java.io.IOException;
import java.io.InputStream;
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
@Path("/stat/")	// Note that this is actually accessed as /api due to the setUrPattern() call in StudentsService
public class StatisticsResource {
	private static final Logger LOG = LoggerFactory.getLogger(StatisticsResource.class);
	
	private static StudentsConfiguration config;
	private DateTimeFormatter dateFormatGmt;

	private AuthUtils authUtils;
	
	@SuppressWarnings("static-access")
	public StatisticsResource(StudentsConfiguration config) throws IOException, ListFolderErrorException, DbxException {
		this.config = config;
		
		// Get authorization utils object instance
		authUtils = AuthUtils.instance();
		
		// Get the startup date/time format in GMT
		dateFormatGmt = DateTimeFormatter.ofPattern("yyyy/MM/dd - HH:mm:ss z");
	}
	
	
	//***************************************
	// Statistics APIs
	//***************************************
	@GET
	@Path("summary")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSummary(@CookieParam("wcfc.students.token") Cookie cookie) {
		
		Summary summary = Student.getSummary();
	
		return Response.ok().entity(summary).build();
	}

	@GET
	@Path("soloHours")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getSoloHours(@CookieParam("wcfc.students.token") Cookie cookie) {
		Integer[] reply = {0, 0, 0, 0, 0, 0, 0, 0 };
		
		List<Student> students = Student.getAll();
		Iterator<Student> it = students.iterator();
		while (it.hasNext()) {
			Student student = it.next();
			if (student.getSoloHours() != null) {
				int bucket = getTensPlusDigits(student.getSoloHours());
				if (bucket > 7) bucket = 7;
				reply[bucket]++;
			}
		}
		
		return Response.ok().entity(reply).build();
	}

	@GET
	@Path("certificateHours")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCertificateHours(@CookieParam("wcfc.students.token") Cookie cookie) {
		Integer[] reply = {0, 0, 0, 0, 0, 0, 0, 0 };
		
		List<Student> students = Student.getAll();
		Iterator<Student> it = students.iterator();
		while (it.hasNext()) {
			Student student = it.next();
			if (student.getCertificateHours() != null) {
				// We can never have less than 40 hours as per FAA
				Double hours = student.getCertificateHours();
				int bucket = getTensPlusDigits(hours) - 4;
				if (bucket > 7) bucket = 7;
				reply[bucket]++;
			}
		}
		
		return Response.ok().entity(reply).build();
	}
	
    public static int getTensPlusDigits(double number) {
        double absoluteNumber = Math.abs(number);
        int scaledNumber = (int) (absoluteNumber / 10.0);
        return scaledNumber;
    }
}