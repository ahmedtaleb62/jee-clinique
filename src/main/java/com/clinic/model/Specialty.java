package com.clinic.model;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.UUID;

// Specialty.java
public class Specialty implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private String description;
    private double consultationFee;
    private int defaultDurationMinutes;
    
    public Specialty() {
        this.id = UUID.randomUUID().toString();
        this.defaultDurationMinutes = 30;
    }
    
    public Specialty(String name, String description, double consultationFee) {
        this();
        this.name = name;
        this.description = description;
        this.consultationFee = consultationFee;
    }
    
    // Getters et Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public double getConsultationFee() {
        return consultationFee;
    }
    
    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }
    
    public int getDefaultDurationMinutes() {
        return defaultDurationMinutes;
    }
    
    public void setDefaultDurationMinutes(int defaultDurationMinutes) {
        this.defaultDurationMinutes = defaultDurationMinutes;
    }
    
    @Override
    public String toString() {
        return "Specialty{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", consultationFee=" + consultationFee +
                '}';
    }
}

