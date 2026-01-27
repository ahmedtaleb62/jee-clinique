package com.clinic.service;

import com.clinic.model.*;
import com.clinic.model.enums.AppointmentStatus;
import com.clinic.model.enums.AppointmentType;
import com.clinic.storage.DataStorage;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour gérer les rendez-vous
 */
public class AppointmentService {
    
    private final DataStorage storage;
    private static final int MAX_APPOINTMENTS_PER_DAY = 16;
    private static final int DEFAULT_DURATION_MINUTES = 30;
    private static final int BREAK_INTERVAL_HOURS = 2;
    private static final int BREAK_DURATION_MINUTES = 15;
    
    public AppointmentService() {
        this.storage = DataStorage.getInstance();
    }
    
    /**
     * Crée un nouveau rendez-vous
     */
    public Appointment createAppointment(String patientId, String doctorId, 
                                        LocalDateTime appointmentDateTime, 
                                        String reason, AppointmentType type) {
        
        // Validations
        Patient patient = storage.getPatientById(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient non trouvé");
        }
        
        Doctor doctor = storage.getDoctorById(doctorId);
        if (doctor == null) {
            throw new IllegalArgumentException("Médecin non trouvé");
        }
        
        if (appointmentDateTime == null || appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Date/heure invalide");
        }
        
        // Vérifier la disponibilité du médecin
        if (!isDoctorAvailable(doctorId, appointmentDateTime)) {
            throw new IllegalArgumentException("Le médecin n'est pas disponible à cette heure");
        }
        
        // Vérifier les conflits de rendez-vous
        if (hasAppointmentConflict(doctorId, appointmentDateTime, DEFAULT_DURATION_MINUTES)) {
            throw new IllegalArgumentException("Un rendez-vous existe déjà à cette heure");
        }
        
        // Vérifier le nombre maximum de rendez-vous par jour
        if (getDoctorAppointmentsCount(doctorId, appointmentDateTime.toLocalDate()) >= MAX_APPOINTMENTS_PER_DAY) {
            throw new IllegalArgumentException("Le médecin a atteint le maximum de rendez-vous pour cette journée");
        }
        
        // Vérifier qu'un patient n'a qu'un seul rendez-vous actif par médecin
        if (hasActiveAppointmentWithDoctor(patientId, doctorId)) {
            throw new IllegalArgumentException("Vous avez déjà un rendez-vous actif avec ce médecin");
        }
        
        // Créer le rendez-vous
        Appointment appointment = new Appointment(patientId, doctorId, appointmentDateTime, reason, type);
        appointment.setSpecialtyId(doctor.getSpecialtyId());
        appointment.setDurationMinutes(DEFAULT_DURATION_MINUTES);
        
        // Priorité aux urgences
        if (type == AppointmentType.EMERGENCY) {
            appointment.setStatus(AppointmentStatus.CONFIRMED);
        } else {
            appointment.setStatus(AppointmentStatus.SCHEDULED);
        }
        
        storage.addAppointment(appointment);
        
        return appointment;
    }
    
    /**
     * Vérifie si le médecin est disponible
     */
    public boolean isDoctorAvailable(String doctorId, LocalDateTime dateTime) {
        Doctor doctor = storage.getDoctorById(doctorId);
        if (doctor == null) {
            return false;
        }
        
        DayOfWeek dayOfWeek = dateTime.getDayOfWeek();
        LocalTime time = dateTime.toLocalTime();
        
        Map<DayOfWeek, List<TimeSlot>> schedule = doctor.getAvailabilitySchedule();
        
        if (!schedule.containsKey(dayOfWeek)) {
            return false;
        }
        
        List<TimeSlot> timeSlots = schedule.get(dayOfWeek);
        
        for (TimeSlot slot : timeSlots) {
            if (slot.contains(time)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Vérifie s'il y a un conflit de rendez-vous
     */
    private boolean hasAppointmentConflict(String doctorId, LocalDateTime startTime, int durationMinutes) {
        LocalDateTime endTime = startTime.plusMinutes(durationMinutes);
        
        List<Appointment> doctorAppointments = storage.getAppointmentsByDoctor(doctorId);
        
        for (Appointment apt : doctorAppointments) {
            if (apt.getStatus() == AppointmentStatus.CANCELLED) {
                continue;
            }
            
            LocalDateTime aptStart = apt.getAppointmentDateTime();
            LocalDateTime aptEnd = apt.getEndDateTime();
            
            // Vérifier le chevauchement
            if (startTime.isBefore(aptEnd) && endTime.isAfter(aptStart)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Compte le nombre de rendez-vous d'un médecin pour un jour donné
     */
    private int getDoctorAppointmentsCount(String doctorId, LocalDate date) {
        List<Appointment> appointments = storage.getAppointmentsByDoctor(doctorId);
        
        return (int) appointments.stream()
            .filter(apt -> apt.getStatus() != AppointmentStatus.CANCELLED)
            .filter(apt -> apt.getAppointmentDateTime().toLocalDate().equals(date))
            .count();
    }
    
    /**
     * Vérifie si un patient a un rendez-vous actif avec un médecin
     */
    private boolean hasActiveAppointmentWithDoctor(String patientId, String doctorId) {
        List<Appointment> appointments = storage.getAppointmentsByPatient(patientId);
        
        return appointments.stream()
            .anyMatch(apt -> apt.getDoctorId().equals(doctorId) && 
                           (apt.getStatus() == AppointmentStatus.SCHEDULED || 
                            apt.getStatus() == AppointmentStatus.CONFIRMED));
    }
    
    /**
     * Annule un rendez-vous
     */
    public boolean cancelAppointment(String appointmentId, String cancelledBy, String reason) {
        Appointment appointment = storage.getAppointmentById(appointmentId);
        
        if (appointment == null) {
            throw new IllegalArgumentException("Rendez-vous non trouvé");
        }
        
        if (!appointment.canBeCancelled()) {
            throw new IllegalArgumentException("Le rendez-vous ne peut pas être annulé (délai de 24h non respecté)");
        }
        
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledBy(cancelledBy);
        appointment.setCancellationReason(reason);
        
        storage.updateAppointment(appointment);
        
        return true;
    }
    
    /**
     * Récupère les rendez-vous d'un patient
     */
    public List<Appointment> getPatientAppointments(String patientId) {
        return storage.getAppointmentsByPatient(patientId);
    }
    
    /**
     * Récupère les rendez-vous futurs d'un patient
     */
    public List<Appointment> getPatientUpcomingAppointments(String patientId) {
        return storage.getAppointmentsByPatient(patientId).stream()
            .filter(apt -> apt.getAppointmentDateTime().isAfter(LocalDateTime.now()))
            .filter(apt -> apt.getStatus() != AppointmentStatus.CANCELLED)
            .sorted(Comparator.comparing(Appointment::getAppointmentDateTime))
            .collect(Collectors.toList());
    }
    
    /**
     * Récupère les rendez-vous d'un médecin
     */
    public List<Appointment> getDoctorAppointments(String doctorId, LocalDate date) {
        return storage.getAppointmentsByDoctor(doctorId).stream()
            .filter(apt -> apt.getAppointmentDateTime().toLocalDate().equals(date))
            .sorted(Comparator.comparing(Appointment::getAppointmentDateTime))
            .collect(Collectors.toList());
    }
    
    /**
     * Récupère tous les créneaux disponibles pour un médecin
     */
    public List<LocalDateTime> getAvailableSlots(String doctorId, LocalDate date) {
        Doctor doctor = storage.getDoctorById(doctorId);
        if (doctor == null) {
            return new ArrayList<>();
        }
        
        List<LocalDateTime> availableSlots = new ArrayList<>();
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        
        Map<DayOfWeek, List<TimeSlot>> schedule = doctor.getAvailabilitySchedule();
        
        if (!schedule.containsKey(dayOfWeek)) {
            return availableSlots;
        }
        
        for (TimeSlot slot : schedule.get(dayOfWeek)) {
            LocalTime current = slot.getStartTime();
            
            while (current.plusMinutes(DEFAULT_DURATION_MINUTES).isBefore(slot.getEndTime()) ||
                   current.plusMinutes(DEFAULT_DURATION_MINUTES).equals(slot.getEndTime())) {
                
                LocalDateTime dateTime = LocalDateTime.of(date, current);
                
                // Vérifier si le créneau n'est pas déjà pris
                if (!hasAppointmentConflict(doctorId, dateTime, DEFAULT_DURATION_MINUTES)) {
                    availableSlots.add(dateTime);
                }
                
                current = current.plusMinutes(DEFAULT_DURATION_MINUTES);
            }
        }
        
        return availableSlots;
    }
    
    /**
     * Confirme un rendez-vous
     */
    public void confirmAppointment(String appointmentId) {
        Appointment appointment = storage.getAppointmentById(appointmentId);
        
        if (appointment == null) {
            throw new IllegalArgumentException("Rendez-vous non trouvé");
        }
        
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setNotificationSent(true);
        storage.updateAppointment(appointment);
    }
    
    /**
     * Marque un rendez-vous comme terminé
     */
    public void completeAppointment(String appointmentId) {
        Appointment appointment = storage.getAppointmentById(appointmentId);
        
        if (appointment == null) {
            throw new IllegalArgumentException("Rendez-vous non trouvé");
        }
        
        appointment.setStatus(AppointmentStatus.COMPLETED);
        storage.updateAppointment(appointment);
    }
}