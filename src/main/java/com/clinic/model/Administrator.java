package com.clinic.model;

import com.clinic.model.enums.UserRole;

// Administrator.java
public class Administrator extends User {
    private static final long serialVersionUID = 1L;

    public Administrator() {
        super();
        this.role = UserRole.ADMINISTRATOR;
    }

    public Administrator(String username, String password, String firstName,
                         String lastName, String email, String phoneNumber) {
        super(username, password, firstName, lastName, email, phoneNumber,
              UserRole.ADMINISTRATOR);
    }
}
