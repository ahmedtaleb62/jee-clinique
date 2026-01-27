package com.clinic.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

// Prescription.java
public class Prescription implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String consultationId;
    private String patientId;
    private String doctorId;
    private LocalDateTime prescriptionDate;
    private List<Medication> medications;
    private String specialInstructions;
    private LocalDateTime createdAt;
    
    public Prescription() {
        this.id = UUID.randomUUID().toString();
        this.medications = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.prescriptionDate = LocalDateTime.now();
    }
    
    public Prescription(String consultationId, String patientId, String doctorId) {
        this();
        this.consultationId = consultationId;
        this.patientId = patientId;
        this.doctorId = doctorId;
    }
    
    // Getters et Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getConsultationId() {
        return consultationId;
    }
    
    public void setConsultationId(String consultationId) {
        this.consultationId = consultationId;
    }
    
    public String getPatientId() {
        return patientId;
    }
    
    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }
    
    public String getDoctorId() {
        return doctorId;
    }
    
    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }
    
    public LocalDateTime getPrescriptionDate() {
        return prescriptionDate;
    }
    
    public void setPrescriptionDate(LocalDateTime prescriptionDate) {
        this.prescriptionDate = prescriptionDate;
    }
    
    public List<Medication> getMedications() {
        return medications;
    }
    
    public void setMedications(List<Medication> medications) {
        this.medications = medications;
    }
    
    public void addMedication(Medication medication) {
        this.medications.add(medication);
    }
    
    public String getSpecialInstructions() {
        return specialInstructions;
    }
    
    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "Prescription{" +
                "id='" + id + '\'' +
                ", patientId='" + patientId + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", prescriptionDate=" + prescriptionDate +
                ", medicationsCount=" + medications.size() +
                '}';
    }
}

