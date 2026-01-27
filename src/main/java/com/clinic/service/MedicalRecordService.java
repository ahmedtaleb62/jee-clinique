package com.clinic.service;

import com.clinic.model.*;
import com.clinic.storage.DataStorage;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour gérer les dossiers médicaux et consultations
 */
public class MedicalRecordService {
    
    private final DataStorage storage;
    
    public MedicalRecordService() {
        this.storage = DataStorage.getInstance();
    }
    
    /**
     * Récupère le dossier médical d'un patient
     */
    public MedicalRecord getMedicalRecord(String patientId) {
        MedicalRecord record = storage.getMedicalRecordByPatientId(patientId);
        
        if (record == null) {
            throw new IllegalArgumentException("Dossier médical non trouvé");
        }
        
        return record;
    }
    
    /**
     * Vérifie si un médecin peut accéder au dossier d'un patient
     */
    public boolean canDoctorAccessRecord(String doctorId, String patientId) {
        // Un médecin peut accéder au dossier s'il a déjà consulté le patient
        List<Consultation> consultations = storage.getConsultationsByPatient(patientId);
        
        return consultations.stream()
            .anyMatch(c -> c.getDoctorId().equals(doctorId));
    }
    
    /**
     * Ajoute une consultation au dossier médical
     */
    public Consultation addConsultation(String appointmentId, String patientId, String doctorId, 
                                       String symptoms, String diagnosis, String treatment) {
        
        // Vérifier que le rendez-vous existe
        Appointment appointment = storage.getAppointmentById(appointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("Rendez-vous non trouvé");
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
        
        // Créer la consultation
        Consultation consultation = new Consultation(appointmentId, patientId, doctorId);
        consultation.setSymptoms(symptoms);
        consultation.setDiagnosis(diagnosis);
        consultation.setTreatment(treatment);
        consultation.setConsultationDate(LocalDateTime.now());
        
        storage.addConsultation(consultation);
        
        // Ajouter au dossier médical
        MedicalRecord record = storage.getMedicalRecordByPatientId(patientId);
        if (record != null) {
            record.addConsultation(consultation.getId());
            storage.updateMedicalRecord(record);
        }
        
        // Marquer le rendez-vous comme terminé
        appointment.setStatus(com.clinic.model.enums.AppointmentStatus.COMPLETED);
        storage.updateAppointment(appointment);
        
        return consultation;
    }
    
    /**
     * Met à jour une consultation
     */
    public Consultation updateConsultation(String consultationId, Consultation updatedData) {
        Consultation existing = storage.getConsultationById(consultationId);
        
        if (existing == null) {
            throw new IllegalArgumentException("Consultation non trouvée");
        }
        
        // Mise à jour des champs
        if (updatedData.getSymptoms() != null) {
            existing.setSymptoms(updatedData.getSymptoms());
        }
        
        if (updatedData.getDiagnosis() != null) {
            existing.setDiagnosis(updatedData.getDiagnosis());
        }
        
        if (updatedData.getTreatment() != null) {
            existing.setTreatment(updatedData.getTreatment());
        }
        
        if (updatedData.getRequestedExams() != null) {
            existing.setRequestedExams(updatedData.getRequestedExams());
        }
        
        if (updatedData.getMedicalObservations() != null) {
            existing.setMedicalObservations(updatedData.getMedicalObservations());
        }
        
        if (updatedData.getNextAppointmentRecommendation() != null) {
            existing.setNextAppointmentRecommendation(updatedData.getNextAppointmentRecommendation());
        }
        
        // Signes vitaux
        if (updatedData.getVitalSigns_temperature() > 0) {
            existing.setVitalSigns_temperature(updatedData.getVitalSigns_temperature());
        }
        
        if (updatedData.getVitalSigns_bloodPressureSystolic() > 0) {
            existing.setVitalSigns_bloodPressureSystolic(updatedData.getVitalSigns_bloodPressureSystolic());
        }
        
        if (updatedData.getVitalSigns_bloodPressureDiastolic() > 0) {
            existing.setVitalSigns_bloodPressureDiastolic(updatedData.getVitalSigns_bloodPressureDiastolic());
        }
        
        if (updatedData.getVitalSigns_heartRate() > 0) {
            existing.setVitalSigns_heartRate(updatedData.getVitalSigns_heartRate());
        }
        
        if (updatedData.getVitalSigns_weight() > 0) {
            existing.setVitalSigns_weight(updatedData.getVitalSigns_weight());
        }
        
        if (updatedData.getVitalSigns_height() > 0) {
            existing.setVitalSigns_height(updatedData.getVitalSigns_height());
        }
        
        storage.addConsultation(existing);
        
        return existing;
    }
    
    /**
     * Récupère l'historique des consultations d'un patient
     */
    public List<Consultation> getPatientConsultationHistory(String patientId) {
        return storage.getConsultationsByPatient(patientId).stream()
            .sorted(Comparator.comparing(Consultation::getConsultationDate).reversed())
            .collect(Collectors.toList());
    }
    
    /**
     * Récupère une consultation par ID
     */
    public Consultation getConsultationById(String consultationId) {
        Consultation consultation = storage.getConsultationById(consultationId);
        
        if (consultation == null) {
            throw new IllegalArgumentException("Consultation non trouvée");
        }
        
        return consultation;
    }
    
    /**
     * Met à jour les antécédents médicaux
     */
    public void updateMedicalHistory(String patientId, String medicalHistory, 
                                     String chronicDiseases, String surgicalHistory, 
                                     String familyHistory) {
        
        MedicalRecord record = storage.getMedicalRecordByPatientId(patientId);
        
        if (record == null) {
            throw new IllegalArgumentException("Dossier médical non trouvé");
        }
        
        if (medicalHistory != null) {
            record.setMedicalHistory(medicalHistory);
        }
        
        if (chronicDiseases != null) {
            record.setChronicDiseases(chronicDiseases);
        }
        
        if (surgicalHistory != null) {
            record.setSurgicalHistory(surgicalHistory);
        }
        
        if (familyHistory != null) {
            record.setFamilyHistory(familyHistory);
        }
        
        storage.updateMedicalRecord(record);
    }
    
    /**
     * Vérifie si une consultation a été documentée pour un rendez-vous
     */
    public boolean isConsultationDocumented(String appointmentId) {
        Collection<Consultation> consultations = storage.getConsultationsByPatient("");
        
        return consultations.stream()
            .anyMatch(c -> appointmentId.equals(c.getAppointmentId()));
    }
}