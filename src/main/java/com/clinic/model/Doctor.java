package com.clinic.model;

import com.clinic.model.enums.UserRole;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class Doctor extends User {
    private static final long serialVersionUID = 1L;
    
    private String specialtyId;
    private String professionalOrderNumber;
    private Map<DayOfWeek, List<TimeSlot>> availabilitySchedule;
    private int maxAppointmentsPerDay;
    
    public Doctor() {
        super();
        this.role = UserRole.DOCTOR;
        this.availabilitySchedule = new HashMap<>();
        this.maxAppointmentsPerDay = 16;
    }
    
    public Doctor(String username, String password, String firstName, String lastName,
                  String email, String phoneNumber, String specialtyId, 
                  String professionalOrderNumber) {
        super(username, password, firstName, lastName, email, phoneNumber, UserRole.DOCTOR);
        this.specialtyId = specialtyId;
        this.professionalOrderNumber = professionalOrderNumber;
        this.availabilitySchedule = new HashMap<>();
        this.maxAppointmentsPerDay = 16;
    }
    
    // Getters et Setters
    public String getSpecialtyId() {
        return specialtyId;
    }
    
    public void setSpecialtyId(String specialtyId) {
        this.specialtyId = specialtyId;
    }
    
    public String getProfessionalOrderNumber() {
        return professionalOrderNumber;
    }
    
    public void setProfessionalOrderNumber(String professionalOrderNumber) {
        this.professionalOrderNumber = professionalOrderNumber;
    }
    
    public Map<DayOfWeek, List<TimeSlot>> getAvailabilitySchedule() {
        return availabilitySchedule;
    }
    
    public void setAvailabilitySchedule(Map<DayOfWeek, List<TimeSlot>> availabilitySchedule) {
        this.availabilitySchedule = availabilitySchedule;
    }
    
    public int getMaxAppointmentsPerDay() {
        return maxAppointmentsPerDay;
    }
    
    public void setMaxAppointmentsPerDay(int maxAppointmentsPerDay) {
        this.maxAppointmentsPerDay = maxAppointmentsPerDay;
    }
    
    // Méthodes utilitaires
    public void addAvailability(DayOfWeek day, LocalTime startTime, LocalTime endTime) {
        if (!availabilitySchedule.containsKey(day)) {
            availabilitySchedule.put(day, new ArrayList<>());
        }
        availabilitySchedule.get(day).add(new TimeSlot(startTime, endTime));
    }
    
    public boolean isAvailableOn(DayOfWeek day) {
        return availabilitySchedule.containsKey(day) && 
               !availabilitySchedule.get(day).isEmpty();
    }
    
    @Override
    public String toString() {
        return "Doctor{" +
                "id='" + id + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", specialtyId='" + specialtyId + '\'' +
                ", professionalOrderNumber='" + professionalOrderNumber + '\'' +
                '}';
    }
}