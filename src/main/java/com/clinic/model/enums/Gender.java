package com.clinic.model.enums;

// Gender.java
public enum Gender {
    MALE("Masculin"),
    FEMALE("Féminin"),
    OTHER("Autre");
    
    private final String displayName;
    
    Gender(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}



