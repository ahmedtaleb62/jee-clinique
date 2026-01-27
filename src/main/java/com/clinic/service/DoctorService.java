package com.clinic.service;

import com.clinic.model.*;
import com.clinic.storage.DataStorage;
import com.clinic.util.PasswordUtil;
import com.clinic.util.ValidationUtil;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour gérer les médecins
 */
public class DoctorService {
    
    private final DataStorage storage;
    
    public DoctorService() {
        this.storage = DataStorage.getInstance();
    }
    
    /**
     * Ajoute un nouveau médecin
     */
    public Doctor addDoctor(Doctor doctor) {
        // Validations
        if (!ValidationUtil.isNotEmpty(doctor.getUsername())) {
            throw new IllegalArgumentException("Nom d'utilisateur requis");
        }
        
        if (!ValidationUtil.isNotEmpty(doctor.getFirstName())) {
            throw new IllegalArgumentException("Prénom requis");
        }
        
        if (!ValidationUtil.isNotEmpty(doctor.getLastName())) {
            throw new IllegalArgumentException("Nom requis");
        }
        
        if (!ValidationUtil.isValidEmail(doctor.getEmail())) {
            throw new IllegalArgumentException("Email invalide");
        }
        
        if (!ValidationUtil.isNotEmpty(doctor.getProfessionalOrderNumber())) {
            throw new IllegalArgumentException("Numéro d'ordre professionnel requis");
        }
        
        if (doctor.getSpecialtyId() == null) {
            throw new IllegalArgumentException("Spécialité requise");
        }
        
        // Vérifier que la spécialité existe
        if (storage.getSpecialtyById(doctor.getSpecialtyId()) == null) {
            throw new IllegalArgumentException("Spécialité non trouvée");
        }
        
        // Vérifier si le username existe déjà
        if (storage.getUserByUsername(doctor.getUsername()) != null) {
            throw new IllegalArgumentException("Ce nom d'utilisateur existe déjà");
        }
        
        // Hash du mot de passe
        doctor.setPassword(PasswordUtil.hashPassword(doctor.getPassword()));
        
        storage.addUser(doctor);
        
        return doctor;
    }
    
    /**
     * Récupère tous les médecins
     */
    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(storage.getAllDoctors());
    }
    
    /**
     * Récupère un médecin par ID
     */
    public Doctor getDoctorById(String doctorId) {
        return storage.getDoctorById(doctorId);
    }
    
    /**
     * Récupère les médecins par spécialité
     */
    public List<Doctor> getDoctorsBySpecialty(String specialtyId) {
        return storage.getAllDoctors().stream()
            .filter(doctor -> specialtyId.equals(doctor.getSpecialtyId()))
            .collect(Collectors.toList());
    }
    
    /**
     * Met à jour un médecin
     */
    public Doctor updateDoctor(Doctor doctor) {
        Doctor existing = storage.getDoctorById(doctor.getId());
        
        if (existing == null) {
            throw new IllegalArgumentException("Médecin non trouvé");
        }
        
        // Mise à jour des champs
        if (ValidationUtil.isNotEmpty(doctor.getFirstName())) {
            existing.setFirstName(doctor.getFirstName());
        }
        
        if (ValidationUtil.isNotEmpty(doctor.getLastName())) {
            existing.setLastName(doctor.getLastName());
        }
        
        if (ValidationUtil.isValidEmail(doctor.getEmail())) {
            existing.setEmail(doctor.getEmail());
        }
        
        if (ValidationUtil.isValidPhone(doctor.getPhoneNumber())) {
            existing.setPhoneNumber(doctor.getPhoneNumber());
        }
        
        if (doctor.getSpecialtyId() != null) {
            existing.setSpecialtyId(doctor.getSpecialtyId());
        }
        
        if (ValidationUtil.isNotEmpty(doctor.getProfessionalOrderNumber())) {
            existing.setProfessionalOrderNumber(doctor.getProfessionalOrderNumber());
        }
        
        storage.updateUser(existing);
        return existing;
    }
    
    /**
     * Supprime un médecin
     */
    public void deleteDoctor(String doctorId) {
        Doctor doctor = storage.getDoctorById(doctorId);
        
        if (doctor == null) {
            throw new IllegalArgumentException("Médecin non trouvé");
        }
        
        // Vérifier qu'il n'y a pas de rendez-vous futurs
        List<Appointment> futureAppointments = storage.getAppointmentsByDoctor(doctorId).stream()
            .filter(apt -> apt.getAppointmentDateTime().isAfter(java.time.LocalDateTime.now()))
            .collect(Collectors.toList());
        
        if (!futureAppointments.isEmpty()) {
            throw new IllegalArgumentException("Impossible de supprimer un médecin avec des rendez-vous futurs");
        }
        
        // Désactiver plutôt que supprimer
        doctor.setActive(false);
        storage.updateUser(doctor);
    }
    
    /**
     * Définit les horaires de disponibilité d'un médecin
     */
    public void setDoctorAvailability(String doctorId, DayOfWeek day, LocalTime startTime, LocalTime endTime) {
        Doctor doctor = storage.getDoctorById(doctorId);
        
        if (doctor == null) {
            throw new IllegalArgumentException("Médecin non trouvé");
        }
        
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Horaires invalides");
        }
        
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new IllegalArgumentException("L'heure de début doit être avant l'heure de fin");
        }
        
        doctor.addAvailability(day, startTime, endTime);
        storage.updateUser(doctor);
    }
    
    /**
     * Récupère les horaires de disponibilité d'un médecin
     */
    public Map<DayOfWeek, List<TimeSlot>> getDoctorAvailability(String doctorId) {
        Doctor doctor = storage.getDoctorById(doctorId);
        
        if (doctor == null) {
            throw new IllegalArgumentException("Médecin non trouvé");
        }
        
        return doctor.getAvailabilitySchedule();
    }
    
    /**
     * Recherche des médecins disponibles
     */
    public List<Doctor> searchAvailableDoctors(String specialtyId, DayOfWeek dayOfWeek) {
        List<Doctor> doctors = storage.getAllDoctors().stream()
            .filter(Doctor::isActive)
            .collect(Collectors.toList());
        
        if (specialtyId != null && !specialtyId.isEmpty()) {
            doctors = doctors.stream()
                .filter(d -> specialtyId.equals(d.getSpecialtyId()))
                .collect(Collectors.toList());
        }
        
        if (dayOfWeek != null) {
            doctors = doctors.stream()
                .filter(d -> d.isAvailableOn(dayOfWeek))
                .collect(Collectors.toList());
        }
        
        return doctors;
    }
}