package org.wingsofcarolina.students.resources;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import javax.ws.rs.CookieParam;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.domain.FlightRecord;
import org.wingsofcarolina.students.domain.Staff;
import org.wingsofcarolina.students.domain.Student;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.DashedLine;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.IBlockElement;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import org.wingsofcarolina.students.StudentsConfiguration;
import org.wingsofcarolina.students.authentication.AuthUtils;

/**
 * @author dwight
 *
 */
@Path("/report/")	// Note that this is actually accessed as /api due to the setUrPattern() call in StudentsService
public class ReportsResource {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(ReportsResource.class);
	
	@SuppressWarnings("unused")
	private static StudentsConfiguration config;

	@SuppressWarnings("unused")
	private AuthUtils authUtils;
	
	private PdfFont normal;
	private PdfFont bold;
	private SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yyyy");

	@SuppressWarnings("static-access")
	public ReportsResource(StudentsConfiguration config) {
		this.config = config;
		
		// Get authorization utils object instance
		authUtils = AuthUtils.instance();
	}
	
	
	//***************************************
	// Report APIs
	//***************************************
	@GET
	@Path("students")
	@Produces(MediaType.TEXT_HTML)
	public Response getSummary(@CookieParam("wcfc.students.token") Cookie cookie) throws IOException, URISyntaxException {
		
		normal = PdfFontFactory.createFont(StandardFonts.HELVETICA);
		bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

		ByteArrayOutputStream inMemoryStream = new ByteArrayOutputStream();
		PdfWriter writer = new PdfWriter(inMemoryStream);
		PdfDocument pdf = new PdfDocument(writer);
		Document document = new Document(pdf);
		document.setBottomMargin(110.0f);
		document.setFont(normal).setFontSize(10);

		// First lets flesh out the document header
		addHeader(document, "All registered students");
		
		// Generate all the students
		List<Student> students = Student.getAll();
		Iterator<Student> it = students.iterator();
		
		Integer index = 1;
		while (it.hasNext()) {
			Student student = it.next();
			document.add(addStudent(student, index));
			index++;
		}
		
		// Finalize the document
		document.close();

		return Response.ok().type("application/pdf").entity(inMemoryStream.toByteArray()).build();
	}
	
	@GET
	@Path("students/completed")
	@Produces(MediaType.TEXT_HTML)
	public Response getCompletedStudents(@CookieParam("wcfc.students.token") Cookie cookie) throws IOException, URISyntaxException {
		
		normal = PdfFontFactory.createFont(StandardFonts.HELVETICA);
		bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

		ByteArrayOutputStream inMemoryStream = new ByteArrayOutputStream();
		PdfWriter writer = new PdfWriter(inMemoryStream);
		PdfDocument pdf = new PdfDocument(writer);
		Document document = new Document(pdf);
		document.setBottomMargin(110.0f);
		document.setFont(normal).setFontSize(10);

		// First lets flesh out the document header
		addHeader(document, "All completed students");
		
		// Generate all the students
		List<Student> students = Student.getAll();
		Iterator<Student> it = students.iterator();
		
		Integer index = 1;
		while (it.hasNext()) {
			Student student = it.next();
			if (student.getCertificateDate() != null && student.getUploaded() == true) {
				document.add(addCompletedStudent(student, index));
			}
			index++;
		}
		
		// Finalize the document
		document.close();

		return Response.ok().type("application/pdf").entity(inMemoryStream.toByteArray()).build();
	}
	
	@GET
	@Path("instructors")
	@Produces(MediaType.TEXT_HTML)
	public Response getInstructorsStudents(@CookieParam("wcfc.students.token") Cookie cookie) throws IOException, URISyntaxException {
		
		normal = PdfFontFactory.createFont(StandardFonts.HELVETICA);
		bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

		ByteArrayOutputStream inMemoryStream = new ByteArrayOutputStream();
		PdfWriter writer = new PdfWriter(inMemoryStream);
		PdfDocument pdf = new PdfDocument(writer);
		Document document = new Document(pdf);
		document.setBottomMargin(110.0f);
		document.setFont(normal).setFontSize(10);

		// First lets flesh out the document header
		addHeader(document, "All active instructors & students");
		
		// Generate all the students
		List<Staff> staff = Staff.getAll();
		Iterator<Staff> it = staff.iterator();
		
		Integer index = 1;
		while (it.hasNext()) {
			Staff instructor = it.next();
			if (instructor.getActive() == true) {
				document.add(addStaffWithStudents(instructor, index));
			}
			index++;
		}
		
		// Finalize the document
		document.close();

		return Response.ok().type("application/pdf").entity(inMemoryStream.toByteArray()).build();
	}
	
	private void addHeader(Document document, String subtitle) throws URISyntaxException, MalformedURLException, IOException {
		// Generate header
		byte[] bytes = this.getClass().getClassLoader()
			        .getResourceAsStream("WCFC-logo-transparent.jpg").readAllBytes();
		Image img = new Image(ImageDataFactory.create(bytes));
		img.setWidth(150.0f);
		
		Table table = new Table(new float[]{1, 2});
		table.setWidth(UnitValue.createPercentValue(100));

		// Add WCFC Logo
		Cell cell = new Cell();
		cell.add(img);
		cell.setBorder(Border.NO_BORDER);
		table.addCell(cell);

		// Add quiz details
		Cell cell1 = new Cell();
		cell1.setBorder(Border.NO_BORDER);
		Paragraph p = new Paragraph("WCFC Student Statistics").setFontSize(24.0f);
		p.setTextAlignment(TextAlignment.RIGHT);
		cell1.add(p);
		
		Paragraph p2 = new Paragraph(subtitle).setFontSize(14.0f);
		p2.setTextAlignment(TextAlignment.RIGHT);
		cell1.add(p2);
		
		Paragraph p1 = new Paragraph("Created : " + sdf.format(new Date()));
		p1.setTextAlignment(TextAlignment.RIGHT);
		p1.setFontSize(12);
		cell1.add(p1);
		cell1.setVerticalAlignment(VerticalAlignment.MIDDLE);
		table.addCell(cell1);

		document.add(table);

		SolidLine line = new SolidLine(1f);
		LineSeparator ls = new LineSeparator(line);
		ls.setMargin(5);
		document.add(ls);
	}

	private IBlockElement addStudent(Student student, Integer index) {
		SolidLine line = new SolidLine(1.0f);
		LineSeparator ls = new LineSeparator(line);
		
		Table table = new Table(UnitValue.createPercentArray(3));
		table.setWidth(UnitValue.createPercentValue(100));
		table.setKeepTogether(true);
		table.setFont(normal);

		Cell cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(12);
		cell.setFont(bold);
		Paragraph graph = new Paragraph(student.getFirstName() + " " + student.getLastName() + "   (" + student.getWcfcId() + ")");
		cell.add(graph);
		if (student.getActive() == false && student.getUploaded() == false) {
			Text text = new Text("    Ended Training");
			text.setFontColor(new DeviceRgb(250,2,2));
			graph.add(text);
		}
		table.addCell(cell);

		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Active : " + student.getActive());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Uploaded : " + student.getUploaded());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Excluded : " + student.getExclude());
		cell.add(graph);
		table.addCell(cell);	
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Started : " + sdf.format(student.getStartDate()) + " / " + round(student.getStartHours()));
		cell.add(graph);
		table.addCell(cell);	
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		if (student.getSoloDate() != null) {
			graph = new Paragraph("Solo : " + sdf.format(student.getSoloDate()) + " / " + round(student.getSoloHours()));
		} else {
			graph = new Paragraph("Solo : Not Completed");
		}
		cell.add(graph);
		table.addCell(cell);		
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		if (student.getCertificateDate() != null) {
			graph = new Paragraph("Certificate : " + sdf.format(student.getCertificateDate()) + " / " + round(student.getCertificateHours()));
		} else {
			graph = new Paragraph("Certificate : Not Completed");
		}
		cell.add(graph);
		table.addCell(cell);			
		
		cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Instructor : " + student.getInstructor().getName());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.add(ls);
		table.addCell(cell);
		
		return table;
	}

	private IBlockElement addCompletedStudent(Student student, Integer index) {
		FlightRecord record = FlightRecord.getByWcfcId(student.getWcfcId());
		
		SolidLine line = new SolidLine(1.0f);
		LineSeparator ls = new LineSeparator(line);
		
		Table table = new Table(UnitValue.createPercentArray(3));
		table.setWidth(UnitValue.createPercentValue(100));
		table.setKeepTogether(true);
		table.setFont(normal);

		Cell cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(12);
		cell.setFont(bold);
		Paragraph graph = new Paragraph(student.getFirstName() + " " + student.getLastName() + "   (" + student.getWcfcId() + ")");
		cell.add(graph);
		if (student.getActive() == false && student.getUploaded() == false) {
			Text text = new Text("    Ended Training");
			text.setFontColor(new DeviceRgb(250,2,2));
			graph.add(text);
		}
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Started : " + sdf.format(student.getStartDate()) + " / " + round(student.getStartHours()));
		cell.add(graph);
		table.addCell(cell);	
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		if (student.getSoloDate() != null) {
			graph = new Paragraph("Solo : " + sdf.format(student.getSoloDate()) + " / " + round(student.getSoloHours()));
		} else {
			graph = new Paragraph("Solo : Not Completed");
		}
		cell.add(graph);
		table.addCell(cell);		
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		if (student.getCertificateDate() != null) {
			graph = new Paragraph("Certificate : " + sdf.format(student.getCertificateDate()) + " / " + round(student.getCertificateHours()));
		} else {
			graph = new Paragraph("Certificate : Not Completed");
		}
		cell.add(graph);
		table.addCell(cell);			
		
		cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Instructor : " + student.getInstructor().getName());
		cell.add(graph);
		table.addCell(cell);
		

		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Hours : " + round(record.getHoursTotal()));
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Flights : " + record.getFlights().size());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Did Not Fly : " + record.getDidnotfly());
		cell.add(graph);
		table.addCell(cell);	
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Median/Flights : " + record.getMedian());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Mean/Flights : " + record.getMean());
		cell.add(graph);
		table.addCell(cell);

		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("");
		cell.add(graph);
		table.addCell(cell);	

		cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.add(ls);
		table.addCell(cell);
		
		return table;
	}

	private String round(Double number) {
		return String.format("%.2f", number);
	}
	
	@SuppressWarnings("unused")
	private IBlockElement addStaff(Staff instructor, Integer index) {
		SolidLine line = new SolidLine(1.0f);
		LineSeparator ls = new LineSeparator(line);
		
		float[] widths = { 2, 1, 1 };
		Table table = new Table(UnitValue.createPercentArray(widths));
		table.setWidth(UnitValue.createPercentValue(100));
		table.setKeepTogether(true);
		table.setFont(normal);

		Cell cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(12);
		cell.setFont(bold);
		String text = instructor.getFirstName() + " " + instructor.getLastName() + "   (" + instructor.getWcfcId() + ")";
		Paragraph graph = new Paragraph(text + (instructor.isAdmin() ? " *" : ""));
		if (instructor.isInstructor()) {
			graph.setFontColor(new DeviceRgb(3,3,190));
		}
		cell.add(graph);
		table.addCell(cell);

		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Email : " + instructor.getEmail());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Active : " + instructor.getActive());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		if (instructor.isInstructor()) {
			graph = new Paragraph("Students : " + instructor.getStudentCount());
		} else {
			graph = new Paragraph("");
		}
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.add(ls);
		table.addCell(cell);
		
		return table;
	}

	
	private IBlockElement addStaffWithStudents(Staff instructor, Integer index) {
		DashedLine dashed_line = new DashedLine(1.0f);
		LineSeparator dashed_ls = new LineSeparator(dashed_line);

		float[] widths = { 2, 1, 1 };
		Table table = new Table(UnitValue.createPercentArray(widths));
		table.setWidth(UnitValue.createPercentValue(100));
		table.setKeepTogether(true);
		table.setFont(normal);

		Cell cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(12);
		cell.setFont(bold);
		String text = instructor.getFirstName() + " " + instructor.getLastName() + "   (" + instructor.getWcfcId() + ")";
		Paragraph graph = new Paragraph(text + (instructor.isAdmin() ? " *" : ""));
		if (instructor.isInstructor()) {
			graph.setFontColor(new DeviceRgb(3,3,190));
		}
		cell.add(graph);
		table.addCell(cell);

		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Email : " + instructor.getEmail());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		graph = new Paragraph("Active : " + instructor.getActive());
		cell.add(graph);
		table.addCell(cell);
		
		cell = new Cell(1,1);
		cell.setBorder(Border.NO_BORDER);
		cell.setTextAlignment(TextAlignment.LEFT);
		cell.setFontSize(10);
		if (instructor.isInstructor()) {
			graph = new Paragraph("Students : " + instructor.getStudentCount());
		} else {
			graph = new Paragraph("");
		}
		cell.add(graph);
		table.addCell(cell);
		
		List<Student> students = instructor.getActiveStudents();
		if (students != null && students.size() > 0) {
			float[] inner_widths = { 1, 1, 1, 1 };
			Table inner = new Table(UnitValue.createPercentArray(inner_widths));
			inner.setWidth(UnitValue.createPercentValue(100));
			inner.setKeepTogether(true);
			inner.setFont(normal);
			
			cell = new Cell(1,3);
			cell.setBorder(Border.NO_BORDER);
			cell.add(dashed_ls);
			table.addCell(cell);
			
			Iterator<Student> it = students.iterator();
			int count = 0;
			while (it.hasNext()) {
				Student student = it.next();
				if (student.getActive() == true) {
					cell = new Cell(1,1);
					cell.setBorder(Border.NO_BORDER);
					cell.setTextAlignment(TextAlignment.LEFT);
					cell.setFontSize(10);
					graph = new Paragraph(student.getFirstName() + " " + student.getLastName() +
							" (" + student.getWcfcId() + ")");
					if (student.getSoloDate() != null) {
						graph.setFontColor(new DeviceRgb(9, 102, 51));
					}
					cell.add(graph);
					inner.addCell(cell);
					count++;
				}
			}
			
			if (count %4 != 0) {
				cell = new Cell(1,(4 - (count % 4)));
				cell.setBorder(Border.NO_BORDER);
				cell.add(new Paragraph(" "));
				inner.addCell(cell);
			}
			
			cell = new Cell(1, 3);
			cell.setBorder(Border.NO_BORDER);
			cell.add(inner);
			table.addCell(cell);
		}
		
//		cell = new Cell(1,3);
//		cell.setBorder(Border.NO_BORDER);
//		cell.add(solid_ls);
//		table.addCell(cell);
		
		cell = new Cell(1,3);
		cell.setBorder(Border.NO_BORDER);
		cell.setMinHeight(15);
		cell.add(new Paragraph(" "));
		table.addCell(cell);
		
		return table;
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