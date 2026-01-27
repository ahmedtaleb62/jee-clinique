package com.clinic.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String patientId;
    private List<String> consultationIds;
    private List<String> prescriptionIds;
    private String medicalHistory;
    private String chronicDiseases;
    private String surgicalHistory;
    private String familyHistory;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;
    
    public MedicalRecord() {
        this.id = UUID.randomUUID().toString();
        this.consultationIds = new ArrayList<>();
        this.prescriptionIds = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }
    
    public MedicalRecord(String patientId) {
        this();
        this.patientId = patientId;
    }
    
    // Getters et Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getPatientId() {
        return patientId;
    }
    
    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }
    
    public List<String> getConsultationIds() {
        return consultationIds;
    }
    
    public void setConsultationIds(List<String> consultationIds) {
        this.consultationIds = consultationIds;
    }
    
    public void addConsultation(String consultationId) {
        if (!this.consultationIds.contains(consultationId)) {
            this.consultationIds.add(consultationId);
            this.lastUpdated = LocalDateTime.now();
        }
    }
    
    public List<String> getPrescriptionIds() {
        return prescriptionIds;
    }
    
    public void setPrescriptionIds(List<String> prescriptionIds) {
        this.prescriptionIds = prescriptionIds;
    }
    
    public void addPrescription(String prescriptionId) {
        if (!this.prescriptionIds.contains(prescriptionId)) {
            this.prescriptionIds.add(prescriptionId);
            this.lastUpdated = LocalDateTime.now();
        }
    }
    
    public String getMedicalHistory() {
        return medicalHistory;
    }
    
    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
        this.lastUpdated = LocalDateTime.now();
    }
    
    public String getChronicDiseases() {
        return chronicDiseases;
    }
    
    public void setChronicDiseases(String chronicDiseases) {
        this.chronicDiseases = chronicDiseases;
        this.lastUpdated = LocalDateTime.now();
    }
    
    public String getSurgicalHistory() {
        return surgicalHistory;
    }
    
    public void setSurgicalHistory(String surgicalHistory) {
        this.surgicalHistory = surgicalHistory;
        this.lastUpdated = LocalDateTime.now();
    }
    
    public String getFamilyHistory() {
        return familyHistory;
    }
    
    public void setFamilyHistory(String familyHistory) {
        this.familyHistory = familyHistory;
        this.lastUpdated = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    @Override
    public String toString() {
        return "MedicalRecord{" +
                "id='" + id + '\'' +
                ", patientId='" + patientId + '\'' +
                ", consultationsCount=" + consultationIds.size() +
                ", prescriptionsCount=" + prescriptionIds.size() +
                '}';
    }
}