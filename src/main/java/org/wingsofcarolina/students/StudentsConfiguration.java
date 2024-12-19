package org.wingsofcarolina.students;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.knowm.dropwizard.sundial.SundialConfiguration;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.dropwizard.Configuration;

public class StudentsConfiguration extends Configuration {
	private static StudentsConfiguration instance = null;

	@JsonProperty String mode;
	@JsonProperty String ssroot;
	@JsonProperty String mongodb;
	@JsonProperty String database;
	@JsonProperty Boolean mockAdmin;
	@JsonProperty String mockUser;
	@JsonProperty String slackNotify;
	@JsonProperty String slackContact;

	public StudentsConfiguration() {
		StudentsConfiguration.instance = this;
	}

	@Valid
	@NotNull
	public SundialConfiguration sundialConfiguration = new SundialConfiguration();
	
	@JsonProperty("sundial")
	public SundialConfiguration getSundialConfiguration() {

	  return sundialConfiguration;
	}
	
	public static StudentsConfiguration instance() {
		return instance;
	}
	
	public String getMongodb() {
		return mongodb;
	}
	
	public String getDatabase() {
		return database;
	}

	public Boolean getMockAdmin() {
		return mockAdmin;
	}
	
	public String getMockUser() {
		if (mockUser.equalsIgnoreCase("none")) {
			return null;
		} else {
			return mockUser;
		}
	}
	
	public String getSlackNotify() {
		return slackNotify;
	}

	public String getSlackContact() {
		return slackContact;
	}

	public String getMode() {
		return mode;
	}

	public String getGs() {
		if (getMode().equals("DEV")) {
			return "http://localhost:9323";
		} else {
			return "https://groundschool.wingsofcarolina.org";
		}
	}
}
