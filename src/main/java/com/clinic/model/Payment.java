package com.clinic.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

// Payment.java
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String appointmentId;
    private String patientId;
    private double amount;
    private String paymentMethod;
    private LocalDateTime paymentDate;
    private String receiptNumber;
    private String processedBy;
    private String notes;
    
    public Payment() {
        this.id = UUID.randomUUID().toString();
        this.paymentDate = LocalDateTime.now();
        this.receiptNumber = "REC-" + System.currentTimeMillis();
    }
    
    public Payment(String appointmentId, String patientId, double amount, 
                   String paymentMethod, String processedBy) {
        this();
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.processedBy = processedBy;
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
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    public String getReceiptNumber() {
        return receiptNumber;
    }
    
    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }
    
    public String getProcessedBy() {
        return processedBy;
    }
    
    public void setProcessedBy(String processedBy) {
        this.processedBy = processedBy;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    @Override
    public String toString() {
        return "Payment{" +
                "id='" + id + '\'' +
                ", receiptNumber='" + receiptNumber + '\'' +
                ", amount=" + amount +
                ", paymentDate=" + paymentDate +
                '}';
    }
}

