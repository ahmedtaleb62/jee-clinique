package com.clinic.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

public class Consultation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String appointmentId;
    private String patientId;
    private String doctorId;
    private LocalDateTime consultationDate;
    private String symptoms;
    private String diagnosis;
    private String treatment;
    private String requestedExams;
    private String medicalObservations;
    private String nextAppointmentRecommendation;
    private List<String> prescriptionIds;
    private double vitalSigns_temperature;
    private int vitalSigns_bloodPressureSystolic;
    private int vitalSigns_bloodPressureDiastolic;
    private int vitalSigns_heartRate;
    private double vitalSigns_weight;
    private double vitalSigns_height;
    private LocalDateTime createdAt;
    
    public Consultation() {
        this.id = UUID.randomUUID().toString();
        this.prescriptionIds = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.consultationDate = LocalDateTime.now();
    }
    
    public Consultation(String appointmentId, String patientId, String doctorId) {
        this();
        this.appointmentId = appointmentId;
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
    
    public String getAppointmentId() {
        return appointmentId;
    }
    
    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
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
    
    public LocalDateTime getConsultationDate() {
        return consultationDate;
    }
    
    public void setConsultationDate(LocalDateTime consultationDate) {
        this.consultationDate = consultationDate;
    }
    
    public String getSymptoms() {
        return symptoms;
    }
    
    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }
    
    public String getDiagnosis() {
        return diagnosis;
    }
    
    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }
    
    public String getTreatment() {
        return treatment;
    }
    
    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }
    
    public String getRequestedExams() {
        return requestedExams;
    }
    
    public void setRequestedExams(String requestedExams) {
        this.requestedExams = requestedExams;
    }
    
    public String getMedicalObservations() {
        return medicalObservations;
    }
    
    public void setMedicalObservations(String medicalObservations) {
        this.medicalObservations = medicalObservations;
    }
    
    public String getNextAppointmentRecommendation() {
        return nextAppointmentRecommendation;
    }
    
    public void setNextAppointmentRecommendation(String nextAppointmentRecommendation) {
        this.nextAppointmentRecommendation = nextAppointmentRecommendation;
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
        }
    }
    
    public double getVitalSigns_temperature() {
        return vitalSigns_temperature;
    }
    
    public void setVitalSigns_temperature(double vitalSigns_temperature) {
        this.vitalSigns_temperature = vitalSigns_temperature;
    }
    
    public int getVitalSigns_bloodPressureSystolic() {
        return vitalSigns_bloodPressureSystolic;
    }
    
    public void setVitalSigns_bloodPressureSystolic(int vitalSigns_bloodPressureSystolic) {
        this.vitalSigns_bloodPressureSystolic = vitalSigns_bloodPressureSystolic;
    }
    
    public int getVitalSigns_bloodPressureDiastolic() {
        return vitalSigns_bloodPressureDiastolic;
    }
    
    public void setVitalSigns_bloodPressureDiastolic(int vitalSigns_bloodPressureDiastolic) {
        this.vitalSigns_bloodPressureDiastolic = vitalSigns_bloodPressureDiastolic;
    }
    
    public int getVitalSigns_heartRate() {
        return vitalSigns_heartRate;
    }
    
    public void setVitalSigns_heartRate(int vitalSigns_heartRate) {
        this.vitalSigns_heartRate = vitalSigns_heartRate;
    }
    
    public double getVitalSigns_weight() {
        return vitalSigns_weight;
    }
    
    public void setVitalSigns_weight(double vitalSigns_weight) {
        this.vitalSigns_weight = vitalSigns_weight;
    }
    
    public double getVitalSigns_height() {
        return vitalSigns_height;
    }
    
    public void setVitalSigns_height(double vitalSigns_height) {
        this.vitalSigns_height = vitalSigns_height;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "Consultation{" +
                "id='" + id + '\'' +
                ", patientId='" + patientId + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", consultationDate=" + consultationDate +
                ", diagnosis='" + diagnosis + '\'' +
                '}';
    }
}