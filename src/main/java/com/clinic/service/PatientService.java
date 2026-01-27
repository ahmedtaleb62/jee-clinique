package com.clinic.service;

import com.clinic.model.MedicalRecord;
import com.clinic.model.Patient;
import com.clinic.storage.DataStorage;
import com.clinic.util.PasswordUtil;
import com.clinic.util.ValidationUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Service pour gérer les patients
 */
public class PatientService {
    
    private final DataStorage storage;
    
    public PatientService() {
        this.storage = DataStorage.getInstance();
    }
    
    /**
     * Inscrit un nouveau patient
     */
    public Patient registerPatient(Patient patient) {
        // Validations
        if (!ValidationUtil.isNotEmpty(patient.getUsername())) {
            throw new IllegalArgumentException("Nom d'utilisateur requis");
        }
        
        if (!ValidationUtil.isNotEmpty(patient.getFirstName())) {
            throw new IllegalArgumentException("Prénom requis");
        }
        
        if (!ValidationUtil.isNotEmpty(patient.getLastName())) {
            throw new IllegalArgumentException("Nom requis");
        }
        
        if (!ValidationUtil.isValidEmail(patient.getEmail())) {
            throw new IllegalArgumentException("Email invalide");
        }
        
        if (!ValidationUtil.isValidPhone(patient.getPhoneNumber())) {
            throw new IllegalArgumentException("Numéro de téléphone invalide");
        }
        
        if (patient.getDateOfBirth() == null || !ValidationUtil.isDateInPast(patient.getDateOfBirth())) {
            throw new IllegalArgumentException("Date de naissance invalide");
        }
        
        // Vérifier si le username existe déjà
        if (storage.getUserByUsername(patient.getUsername()) != null) {
            throw new IllegalArgumentException("Ce nom d'utilisateur existe déjà");
        }
        
        // Hash du mot de passe
        patient.setPassword(PasswordUtil.hashPassword(patient.getPassword()));
        
        // Ajouter le patient
        storage.addUser(patient);
        
        // Créer automatiquement un dossier médical
        MedicalRecord medicalRecord = new MedicalRecord(patient.getId());
        storage.addMedicalRecord(medicalRecord);
        
        // Associer le dossier au patient
        patient.setMedicalRecordId(medicalRecord.getId());
        storage.updateUser(patient);
        
        return patient;
    }
    
    /**
     * Récupère un patient par son ID
     */
    public Patient getPatientById(String patientId) {
        return storage.getPatientById(patientId);
    }
    
    /**
     * Récupère tous les patients
     */
    public List<Patient> getAllPatients() {
        return new ArrayList<>(storage.getAllPatients());
    }
    
    /**
     * Met à jour les informations d'un patient
     */
    public Patient updatePatient(Patient patient) {
        Patient existing = storage.getPatientById(patient.getId());
        
        if (existing == null) {
            throw new IllegalArgumentException("Patient non trouvé");
        }
        
        // Validations
        if (ValidationUtil.isNotEmpty(patient.getEmail()) && 
            !ValidationUtil.isValidEmail(patient.getEmail())) {
            throw new IllegalArgumentException("Email invalide");
        }
        
        if (ValidationUtil.isNotEmpty(patient.getPhoneNumber()) && 
            !ValidationUtil.isValidPhone(patient.getPhoneNumber())) {
            throw new IllegalArgumentException("Numéro de téléphone invalide");
        }
        
        // Mettre à jour les champs modifiables
        if (ValidationUtil.isNotEmpty(patient.getFirstName())) {
            existing.setFirstName(patient.getFirstName());
        }
        
        if (ValidationUtil.isNotEmpty(patient.getLastName())) {
            existing.setLastName(patient.getLastName());
        }
        
        if (ValidationUtil.isNotEmpty(patient.getEmail())) {
            existing.setEmail(patient.getEmail());
        }
        
        if (ValidationUtil.isNotEmpty(patient.getPhoneNumber())) {
            existing.setPhoneNumber(patient.getPhoneNumber());
        }
        
        if (ValidationUtil.isNotEmpty(patient.getAddress())) {
            existing.setAddress(patient.getAddress());
        }
        
        if (ValidationUtil.isNotEmpty(patient.getBloodType())) {
            existing.setBloodType(patient.getBloodType());
        }
        
        if (patient.getKnownAllergies() != null && !patient.getKnownAllergies().isEmpty()) {
            existing.setKnownAllergies(patient.getKnownAllergies());
        }
        
        storage.updateUser(existing);
        return existing;
    }
    
    /**
     * Recherche des patients par nom
     */
    public List<Patient> searchPatientsByName(String searchTerm) {
        List<Patient> results = new ArrayList<>();
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return results;
        }
        
        String lowerSearchTerm = searchTerm.toLowerCase();
        
        for (Patient patient : storage.getAllPatients()) {
            String fullName = patient.getFullName().toLowerCase();
            String ssn = patient.getSocialSecurityNumber();
            
            if (fullName.contains(lowerSearchTerm) || 
                (ssn != null && ssn.contains(searchTerm))) {
                results.add(patient);
            }
        }
        
        return results;
    }
    
    /**
     * Récupère le dossier médical d'un patient
     */
    public MedicalRecord getPatientMedicalRecord(String patientId) {
        Patient patient = storage.getPatientById(patientId);
        
        if (patient == null) {
            throw new IllegalArgumentException("Patient non trouvé");
        }
        
        MedicalRecord record = storage.getMedicalRecordByPatientId(patientId);
        
        if (record == null) {
            // Créer un dossier médical s'il n'existe pas
            record = new MedicalRecord(patientId);
            storage.addMedicalRecord(record);
            patient.setMedicalRecordId(record.getId());
            storage.updateUser(patient);
        }
        
        return record;
    }
    
    /**
     * Ajoute une allergie à un patient
     */
    public void addAllergy(String patientId, String allergy) {
        Patient patient = storage.getPatientById(patientId);
        
        if (patient == null) {
            throw new IllegalArgumentException("Patient non trouvé");
        }
        
        if (!ValidationUtil.isNotEmpty(allergy)) {
            throw new IllegalArgumentException("Allergie invalide");
        }
        
        patient.addAllergy(allergy);
        storage.updateUser(patient);
    }
    
    /**
     * Vérifie si un patient est mineur
     */
    public boolean isMinor(String patientId) {
        Patient patient = storage.getPatientById(patientId);
        return patient != null && patient.isMinor();
    }
}