package com.clinic.model;

import com.clinic.model.enums.AppointmentStatus;
import com.clinic.model.enums.AppointmentType;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String patientId;
    private String doctorId;
    private String specialtyId;
    private LocalDateTime appointmentDateTime;
    private int durationMinutes;
    private String reason;
    private AppointmentType type;
    private AppointmentStatus status;
    private String consultationRoomId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String cancelledBy;
    private String cancellationReason;
    private boolean notificationSent;
    
    public Appointment() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = AppointmentStatus.SCHEDULED;
        this.durationMinutes = 30;
        this.notificationSent = false;
    }
    
    public Appointment(String patientId, String doctorId, LocalDateTime appointmentDateTime,
                      String reason, AppointmentType type) {
        this();
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDateTime = appointmentDateTime;
        this.reason = reason;
        this.type = type;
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
    
    public String getDoctorId() {
        return doctorId;
    }
    
    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }
    
    public String getSpecialtyId() {
        return specialtyId;
    }
    
    public void setSpecialtyId(String specialtyId) {
        this.specialtyId = specialtyId;
    }
    
    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }
    
    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) {
        this.appointmentDateTime = appointmentDateTime;
    }
    
    public int getDurationMinutes() {
        return durationMinutes;
    }
    
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public AppointmentType getType() {
        return type;
    }
    
    public void setType(AppointmentType type) {
        this.type = type;
    }
    
    public AppointmentStatus getStatus() {
        return status;
    }
    
    public void setStatus(AppointmentStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getConsultationRoomId() {
        return consultationRoomId;
    }
    
    public void setConsultationRoomId(String consultationRoomId) {
        this.consultationRoomId = consultationRoomId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getCancelledBy() {
        return cancelledBy;
    }
    
    public void setCancelledBy(String cancelledBy) {
        this.cancelledBy = cancelledBy;
    }
    
    public String getCancellationReason() {
        return cancellationReason;
    }
    
    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }
    
    public boolean isNotificationSent() {
        return notificationSent;
    }
    
    public void setNotificationSent(boolean notificationSent) {
        this.notificationSent = notificationSent;
    }
    
    // Méthodes utilitaires
    public boolean canBeCancelled() {
        LocalDateTime cancellationDeadline = appointmentDateTime.minusHours(24);
        return LocalDateTime.now().isBefore(cancellationDeadline) && 
               status == AppointmentStatus.SCHEDULED;
    }
    
    public LocalDateTime getEndDateTime() {
        return appointmentDateTime.plusMinutes(durationMinutes);
    }
    
    @Override
    public String toString() {
        return "Appointment{" +
                "id='" + id + '\'' +
                ", patientId='" + patientId + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", appointmentDateTime=" + appointmentDateTime +
                ", status=" + status +
                ", type=" + type +
                '}';
    }
}