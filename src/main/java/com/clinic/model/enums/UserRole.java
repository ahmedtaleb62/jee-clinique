package com.clinic.model.enums;

public enum UserRole {
    ADMINISTRATOR("Administrateur"),
    DOCTOR("Médecin"),
    RECEPTIONIST("Réceptionniste"),
    PATIENT("Patient");
    
    private final String displayName;
    
    UserRole(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}