package com.clinic.service;

import com.clinic.model.*;
import com.clinic.storage.DataStorage;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour gérer les prescriptions
 */
public class PrescriptionService {
    
    private final DataStorage storage;
    
    public PrescriptionService() {
        this.storage = DataStorage.getInstance();
    }
    
    /**
     * Crée une nouvelle prescription
     */
    public Prescription createPrescription(String consultationId, String patientId, 
                                          String doctorId, List<Medication> medications, 
                                          String specialInstructions) {
        
        // Vérifier que la consultation existe
        Consultation consultation = storage.getConsultationById(consultationId);
        if (consultation == null) {
            throw new IllegalArgumentException("Consultation non trouvée");
        }
        
        // Vérifier que le patient existe
        Patient patient = storage.getPatientById(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient non trouvé");
        }
        
        // Vérifier que le médecin existe
        Doctor doctor = storage.getDoctorById(doctorId);
        if (doctor == null) {
            throw new IllegalArgumentException("Médecin non trouvé");
        }
        
        // Créer la prescription
        Prescription prescription = new Prescription(consultationId, patientId, doctorId);
        
        if (medications != null && !medications.isEmpty()) {
            prescription.setMedications(medications);
        }
        
        if (specialInstructions != null) {
            prescription.setSpecialInstructions(specialInstructions);
        }
        
        storage.addPrescription(prescription);
        
        // Ajouter à la consultation
        consultation.addPrescription(prescription.getId());
        storage.addConsultation(consultation);
        
        // Ajouter au dossier médical
        MedicalRecord record = storage.getMedicalRecordByPatientId(patientId);
        if (record != null) {
            record.addPrescription(prescription.getId());
            storage.updateMedicalRecord(record);
        }
        
        return prescription;
    }
    
    /**
     * Récupère une prescription par ID
     */
    public Prescription getPrescriptionById(String prescriptionId) {
        Prescription prescription = storage.getPrescriptionById(prescriptionId);
        
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription non trouvée");
        }
        
        return prescription;
    }
    
    /**
     * Récupère toutes les prescriptions d'un patient
     */
    public List<Prescription> getPatientPrescriptions(String patientId) {
        return storage.getPrescriptionsByPatient(patientId).stream()
            .sorted(Comparator.comparing(Prescription::getPrescriptionDate).reversed())
            .collect(Collectors.toList());
    }
    
    /**
     * Récupère les prescriptions d'une consultation
     */
    public List<Prescription> getPrescriptionsByConsultation(String consultationId) {
        List<Prescription> allPrescriptions = new ArrayList<>();
        
        // Parcourir toutes les prescriptions pour trouver celles de la consultation
        for (Prescription prescription : storage.getPrescriptionsByPatient("")) {
            if (consultationId.equals(prescription.getConsultationId())) {
                allPrescriptions.add(prescription);
            }
        }
        
        return allPrescriptions;
    }
    
    /**
     * Ajoute un médicament à une prescription
     */
    public void addMedicationToPrescription(String prescriptionId, Medication medication) {
        Prescription prescription = storage.getPrescriptionById(prescriptionId);
        
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription non trouvée");
        }
        
        if (medication == null) {
            throw new IllegalArgumentException("Médicament invalide");
        }
        
        prescription.addMedication(medication);
        storage.addPrescription(prescription);
    }
    
    /**
     * Génère le contenu PDF d'une prescription (format texte)
     */
    public String generatePrescriptionPDF(String prescriptionId) {
        Prescription prescription = storage.getPrescriptionById(prescriptionId);
        
        if (prescription == null) {
            throw new IllegalArgumentException("Prescription non trouvée");
        }
        
        Patient patient = storage.getPatientById(prescription.getPatientId());
        Doctor doctor = storage.getDoctorById(prescription.getDoctorId());
        
        StringBuilder pdf = new StringBuilder();
        pdf.append("==========================================\n");
        pdf.append("           ORDONNANCE MÉDICALE            \n");
        pdf.append("==========================================\n\n");
        
        if (doctor != null) {
            Specialty specialty = storage.getSpecialtyById(doctor.getSpecialtyId());
            pdf.append("Dr. ").append(doctor.getFullName()).append("\n");
            if (specialty != null) {
                pdf.append(specialty.getName()).append("\n");
            }
            pdf.append("N° Ordre: ").append(doctor.getProfessionalOrderNumber()).append("\n");
            pdf.append("Email: ").append(doctor.getEmail()).append("\n");
            pdf.append("Tél: ").append(doctor.getPhoneNumber()).append("\n\n");
        }
        
        pdf.append("Date: ").append(prescription.getPrescriptionDate()).append("\n\n");
        
        if (patient != null) {
            pdf.append("PATIENT:\n");
            pdf.append("Nom: ").append(patient.getFullName()).append("\n");
            pdf.append("Date de naissance: ").append(patient.getDateOfBirth()).append("\n");
            pdf.append("Âge: ").append(patient.getAge()).append(" ans\n\n");
        }
        
        pdf.append("------------------------------------------\n");
        pdf.append("PRESCRIPTION:\n");
        pdf.append("------------------------------------------\n\n");
        
        int counter = 1;
        for (Medication med : prescription.getMedications()) {
            pdf.append(counter++).append(". ").append(med.getName()).append("\n");
            pdf.append("   Dosage: ").append(med.getDosage()).append("\n");
            pdf.append("   Fréquence: ").append(med.getFrequency()).append("\n");
            pdf.append("   Durée: ").append(med.getDurationDays()).append(" jours\n");
            if (med.getInstructions() != null && !med.getInstructions().isEmpty()) {
                pdf.append("   Instructions: ").append(med.getInstructions()).append("\n");
            }
            pdf.append("\n");
        }
        
        if (prescription.getSpecialInstructions() != null && 
            !prescription.getSpecialInstructions().isEmpty()) {
            pdf.append("------------------------------------------\n");
            pdf.append("INSTRUCTIONS SPÉCIALES:\n");
            pdf.append(prescription.getSpecialInstructions()).append("\n\n");
        }
        
        pdf.append("------------------------------------------\n");
        if (doctor != null) {
            pdf.append("\nSignature: Dr. ").append(doctor.getFullName()).append("\n");
        }
        pdf.append("==========================================\n");
        
        return pdf.toString();
    }
}