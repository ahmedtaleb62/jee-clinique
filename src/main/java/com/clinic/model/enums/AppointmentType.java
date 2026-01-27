package com.clinic.model.enums;

public enum AppointmentType {
    FIRST_CONSULTATION("Première consultation"),
    FOLLOW_UP("Suivi"),
    EMERGENCY("Urgence");
    
    private final String displayName;
    
    AppointmentType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}