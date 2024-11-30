package org.wingsofcarolina.students.domain;

public enum Role { 
	ADMIN(Names.ADMIN),
	INSTRUCTOR(Names.INSTRUCTOR); 

	public class Names {
        public static final String ADMIN = "ADMIN";
        public static final String INSTRUCTOR = "INSTRUCTOR";
	}

    private final String label;

    private Role(String label) {
        this.label = label;
    }

    public String toString() {
        return this.label;
    }
}
