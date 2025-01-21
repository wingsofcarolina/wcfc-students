package org.wingsofcarolina.students;

import java.text.SimpleDateFormat;
import java.util.EnumSet;
import java.util.TimeZone;
import javax.servlet.DispatcherType;
import javax.servlet.FilterRegistration;

import org.eclipse.jetty.servlets.CrossOriginFilter;
import org.knowm.dropwizard.sundial.SundialBundle;
import org.knowm.dropwizard.sundial.SundialConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wingsofcarolina.students.authentication.AuthUtils;
import org.wingsofcarolina.students.common.RuntimeExceptionMapper;
import org.wingsofcarolina.students.healthcheck.MinimalHealthCheck;
import org.wingsofcarolina.students.persistence.Persistence;
import org.wingsofcarolina.students.resources.ReportsResource;
import org.wingsofcarolina.students.resources.StudentsResource;
import org.wingsofcarolina.students.resources.StatisticsResource;
import org.wingsofcarolina.students.resources.TestResource;
import org.wingsofcarolina.students.slack.Slack;

import de.thomaskrille.dropwizard_template_config.TemplateConfigBundle;
import de.thomaskrille.dropwizard_template_config.TemplateConfigBundleConfiguration;
import io.dropwizard.Application;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.forms.MultiPartBundle;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

public class StudentsService extends Application<StudentsConfiguration> {
	private static final Logger LOG = LoggerFactory.getLogger(StudentsService.class);
	
	public static void main(String[] args) throws Exception {
		LOG.info("Starting : WCFC Student Statistics Server");
        if (args.length < 2) {
            new StudentsService().run(new String[]{"server", "configuration.ftl"});
        } else {
            new StudentsService().run(args);
        }
	}

	@Override
	public void initialize(Bootstrap<StudentsConfiguration> bootstrap) {
		// bootstrap.addBundle(new AssetsBundle("/doc", "/doc", "index.html","html"));
		bootstrap.addBundle(new TemplateConfigBundle(new TemplateConfigBundleConfiguration()));
		bootstrap.addBundle(new AssetsBundle("/assets/", "/", "index.html"));
		bootstrap.addBundle(new MultiPartBundle());
		bootstrap.addBundle(new SundialBundle<StudentsConfiguration>() {
			@Override
			public SundialConfiguration getSundialConfiguration(StudentsConfiguration configuration) {
				return configuration.getSundialConfiguration();
			}
		});
	}

	@Override
	public String getName() {
		return "wcfc-students";
	}
	
	@Override
	public void run(StudentsConfiguration config, Environment env) throws Exception {
		env.jersey().setUrlPattern("/api/*");
		
        // Set up Slack communications
        new Slack(config);

        // Let those who care know we started
		Slack.instance().sendString(Slack.Channel.NOTIFY, "Student Statistics server started.");

		// Get the startup date/time in GMT
		SimpleDateFormat dateFormatGmt = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
		dateFormatGmt.setTimeZone(TimeZone.getTimeZone("GMT"));

		// Configure to allow CORS
		configureCors(env);
		
		// Set up the Persistence singleton
		new Persistence().initialize(config.getMongodb(), config.getDatabase());
		
		// See if we want a mock user
		if (config.getMockAdmin()) {
			AuthUtils.setMockUser(config.getMockUser());
		}

		// Set exception mappers
//		if (config.getMode().contentEquals("PROD")) {
			env.jersey().register(new RuntimeExceptionMapper());
//		}

		// Now set up the API
		env.jersey().register(new StudentsResource(config));
		env.jersey().register(new StatisticsResource(config));
		env.jersey().register(new ReportsResource(config));
//		env.jersey().register(new TestResource(config));
		env.healthChecks().register("check", new MinimalHealthCheck());
	}
	
	private void configureCors(Environment environment) {
        final FilterRegistration.Dynamic cors =
                environment.servlets().addFilter("CORS", CrossOriginFilter.class);

        // Configure CORS parameters
        cors.setInitParameter(CrossOriginFilter.ALLOWED_ORIGINS_PARAM, "*");
        cors.setInitParameter(CrossOriginFilter.ALLOWED_HEADERS_PARAM, "X-Requested-With,Content-Type,Accept,Origin,Authorization");
        cors.setInitParameter(CrossOriginFilter.ALLOWED_METHODS_PARAM, "OPTIONS,GET,PUT,POST,DELETE,HEAD");
        cors.setInitParameter(CrossOriginFilter.ALLOW_CREDENTIALS_PARAM, "true");
        cors.setInitParameter(CrossOriginFilter.ACCESS_CONTROL_ALLOW_CREDENTIALS_HEADER, "true");
        cors.setInitParameter(CrossOriginFilter.ACCESS_CONTROL_ALLOW_ORIGIN_HEADER, "/");
        cors.setInitParameter(CrossOriginFilter.ACCESS_CONTROL_ALLOW_HEADERS_HEADER, "*");
        // Add URL mapping
        cors.addMappingForUrlPatterns(EnumSet.allOf(DispatcherType.class), true, "/*");
    }
}
