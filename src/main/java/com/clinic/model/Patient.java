package com.clinic.model;

import com.clinic.model.enums.Gender;
import com.clinic.model.enums.UserRole;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class Patient extends User {
    private static final long serialVersionUID = 1L;
    
    private LocalDate dateOfBirth;
    private Gender gender;
    private String socialSecurityNumber;
    private String address;
    private String bloodType;
    private List<String> knownAllergies;
    private String medicalRecordId;
    
    public Patient() {
        super();
        this.role = UserRole.PATIENT;
        this.knownAllergies = new ArrayList<>();
    }
    
    public Patient(String username, String password, String firstName, String lastName,
                   String email, String phoneNumber, LocalDate dateOfBirth, Gender gender,
                   String socialSecurityNumber, String address, String bloodType) {
        super(username, password, firstName, lastName, email, phoneNumber, UserRole.PATIENT);
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.socialSecurityNumber = socialSecurityNumber;
        this.address = address;
        this.bloodType = bloodType;
        this.knownAllergies = new ArrayList<>();
    }
    
    // Getters et Setters
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    public Gender getGender() {
        return gender;
    }
    
    public void setGender(Gender gender) {
        this.gender = gender;
    }
    
    public String getSocialSecurityNumber() {
        return socialSecurityNumber;
    }
    
    public void setSocialSecurityNumber(String socialSecurityNumber) {
        this.socialSecurityNumber = socialSecurityNumber;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getBloodType() {
        return bloodType;
    }
    
    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }
    
    public List<String> getKnownAllergies() {
        return knownAllergies;
    }
    
    public void setKnownAllergies(List<String> knownAllergies) {
        this.knownAllergies = knownAllergies;
    }
    
    public void addAllergy(String allergy) {
        if (!this.knownAllergies.contains(allergy)) {
            this.knownAllergies.add(allergy);
        }
    }
    
    public String getMedicalRecordId() {
        return medicalRecordId;
    }
    
    public void setMedicalRecordId(String medicalRecordId) {
        this.medicalRecordId = medicalRecordId;
    }
    
    // Méthode utilitaire pour calculer l'âge
    public int getAge() {
        if (dateOfBirth == null) {
            return 0;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
    
    public boolean isMinor() {
        return getAge() < 18;
    }
    
    @Override
    public String toString() {
        return "Patient{" +
                "id='" + id + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", age=" + getAge() +
                ", gender=" + gender +
                ", socialSecurityNumber='" + socialSecurityNumber + '\'' +
                '}';
    }
}