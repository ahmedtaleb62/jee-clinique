package com.clinic.model.enums;

public enum AppointmentStatus {
    SCHEDULED("Programmé"),
    CONFIRMED("Confirmé"),
    COMPLETED("Terminé"),
    CANCELLED("Annulé"),
    NO_SHOW("Absent");
    
    private final String displayName;
    
    AppointmentStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}