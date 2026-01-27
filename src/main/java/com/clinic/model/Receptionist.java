 

package com.clinic.model;

import com.clinic.model.enums.UserRole;

public class Receptionist extends User {
    private static final long serialVersionUID = 1L;
    
    private String employeeNumber;
    
    public Receptionist() {
        super();
        this.role = UserRole.RECEPTIONIST;
    }
    
    public Receptionist(String username, String password, String firstName, 
                       String lastName, String email, String phoneNumber,
                       String employeeNumber) {
        super(username, password, firstName, lastName, email, phoneNumber, 
              UserRole.RECEPTIONIST);
        this.employeeNumber = employeeNumber;
    }
    
    public String getEmployeeNumber() {
        return employeeNumber;
    }
    
    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }
}
