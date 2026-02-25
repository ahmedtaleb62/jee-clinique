package com.clinic.storage;

import com.clinic.model.*;
import com.clinic.model.enums.UserRole;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton pour stocker toutes les données de l'application en mémoire
 * Thread-safe grâce à ConcurrentHashMap
 */
public class DataStorage {

    // ✅ Singleton propre et thread-safe (Initialization-on-demand holder)
    private DataStorage() {
        this.users = new ConcurrentHashMap<>();
        this.usersByUsername = new ConcurrentHashMap<>();
        this.administrators = new ConcurrentHashMap<>();
        this.doctors = new ConcurrentHashMap<>();
        this.receptionists = new ConcurrentHashMap<>();
        this.patients = new ConcurrentHashMap<>();
        this.specialties = new ConcurrentHashMap<>();
        this.consultationRooms = new ConcurrentHashMap<>();
        this.appointments = new ConcurrentHashMap<>();
        this.medicalRecords = new ConcurrentHashMap<>();
        this.consultations = new ConcurrentHashMap<>();
        this.prescriptions = new ConcurrentHashMap<>();
        this.payments = new ConcurrentHashMap<>();
        this.appointmentsByPatient = new ConcurrentHashMap<>();
        this.appointmentsByDoctor = new ConcurrentHashMap<>();
        this.medicalRecordsByPatient = new ConcurrentHashMap<>();
        this.consultationsByPatient = new ConcurrentHashMap<>();
        this.prescriptionsByPatient = new ConcurrentHashMap<>();
        this.paymentsByPatient = new ConcurrentHashMap<>();
        this.activeSessions = new ConcurrentHashMap<>();
    }

    private static class Holder {
        private static final DataStorage INSTANCE = new DataStorage();
    }

    public static DataStorage getInstance() {
        return Holder.INSTANCE;
    }

    // ==========================
    // Stockage des utilisateurs
    // ==========================
    private final Map<String, User> users;
    private final Map<String, User> usersByUsername;

    private final Map<String, Administrator> administrators;
    private final Map<String, Doctor> doctors;
    private final Map<String, Receptionist> receptionists;
    private final Map<String, Patient> patients;

    // ==========================
    // Stockage des entités métier
    // ==========================
    private final Map<String, Specialty> specialties;
    private final Map<String, ConsultationRoom> consultationRooms;
    private final Map<String, Appointment> appointments;
    private final Map<String, MedicalRecord> medicalRecords;
    private final Map<String, Consultation> consultations;
    private final Map<String, Prescription> prescriptions;
    private final Map<String, Payment> payments;

    // Index pour optimiser les recherches
    private final Map<String, Set<String>> appointmentsByPatient;
    private final Map<String, Set<String>> appointmentsByDoctor;
    private final Map<String, String> medicalRecordsByPatient;
    private final Map<String, Set<String>> consultationsByPatient;
    private final Map<String, Set<String>> prescriptionsByPatient;
    private final Map<String, Set<String>> paymentsByPatient;

    // Sessions utilisateur (token -> userId)
    private final Map<String, String> activeSessions;

    // ========== Gestion des Utilisateurs ==========

    public void addUser(User user) {
        if (user == null) return;

        users.put(user.getId(), user);
        if (user.getUsername() != null) {
            usersByUsername.put(user.getUsername(), user);
        }

        UserRole role = user.getRole();
        if (role == null) return;

        switch (role) {
            case ADMINISTRATOR:
                administrators.put(user.getId(), (Administrator) user);
                break;
            case DOCTOR:
                doctors.put(user.getId(), (Doctor) user);
                break;
            case RECEPTIONIST:
                receptionists.put(user.getId(), (Receptionist) user);
                break;
            case PATIENT:
                patients.put(user.getId(), (Patient) user);
                break;
        }
    }

    public User getUserById(String id) {
        return users.get(id);
    }

    public User getUserByUsername(String username) {
        return usersByUsername.get(username);
    }

    public boolean existsUsername(String username) {
        return username != null && usersByUsername.containsKey(username);
    }

    public boolean existsAdminUsername(String username) {
        User u = getUserByUsername(username);
        return u != null && u.getRole() == UserRole.ADMINISTRATOR;
    }

    public void updateUser(User user) {
        if (user == null) return;
        users.put(user.getId(), user);
        if (user.getUsername() != null) {
            usersByUsername.put(user.getUsername(), user);
        }
    }

    public void deleteUser(String id) {
        User user = users.remove(id);
        if (user != null) {
            if (user.getUsername() != null) {
                usersByUsername.remove(user.getUsername());
            }
            UserRole role = user.getRole();
            if (role != null) {
                switch (role) {
                    case ADMINISTRATOR:
                        administrators.remove(id);
                        break;
                    case DOCTOR:
                        doctors.remove(id);
                        break;
                    case RECEPTIONIST:
                        receptionists.remove(id);
                        break;
                    case PATIENT:
                        patients.remove(id);
                        break;
                }
            }
        }
    }

    public Collection<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors.values());
    }

    public Collection<Patient> getAllPatients() {
        return new ArrayList<>(patients.values());
    }

    public Collection<Receptionist> getAllReceptionists() {
        return new ArrayList<>(receptionists.values());
    }

    public Collection<Administrator> getAllAdministrators() {
        return new ArrayList<>(administrators.values());
    }

    public Doctor getDoctorById(String id) {
        return doctors.get(id);
    }

    public Patient getPatientById(String id) {
        return patients.get(id);
    }

    // ========== Gestion des Spécialités ==========

    public void addSpecialty(Specialty specialty) {
        specialties.put(specialty.getId(), specialty);
    }

    public Specialty getSpecialtyById(String id) {
        return specialties.get(id);
    }

    public Collection<Specialty> getAllSpecialties() {
        return new ArrayList<>(specialties.values());
    }

    public void updateSpecialty(Specialty specialty) {
        specialties.put(specialty.getId(), specialty);
    }

    public void deleteSpecialty(String id) {
        specialties.remove(id);
    }

    // ========== Gestion des Salles de Consultation ==========

    public void addConsultationRoom(ConsultationRoom room) {
        consultationRooms.put(room.getId(), room);
    }

    public ConsultationRoom getConsultationRoomById(String id) {
        return consultationRooms.get(id);
    }

    public Collection<ConsultationRoom> getAllConsultationRooms() {
        return new ArrayList<>(consultationRooms.values());
    }

    // ========== Gestion des Rendez-vous ==========

    public void addAppointment(Appointment appointment) {
        appointments.put(appointment.getId(), appointment);

        appointmentsByPatient
                .computeIfAbsent(appointment.getPatientId(), k -> ConcurrentHashMap.newKeySet())
                .add(appointment.getId());

        appointmentsByDoctor
                .computeIfAbsent(appointment.getDoctorId(), k -> ConcurrentHashMap.newKeySet())
                .add(appointment.getId());
    }

    public Appointment getAppointmentById(String id) {
        return appointments.get(id);
    }

    public Collection<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments.values());
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        Set<String> ids = appointmentsByPatient.get(patientId);
        if (ids == null) return new ArrayList<>();

        List<Appointment> result = new ArrayList<>();
        for (String id : ids) {
            Appointment apt = appointments.get(id);
            if (apt != null) result.add(apt);
        }
        return result;
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        Set<String> ids = appointmentsByDoctor.get(doctorId);
        if (ids == null) return new ArrayList<>();

        List<Appointment> result = new ArrayList<>();
        for (String id : ids) {
            Appointment apt = appointments.get(id);
            if (apt != null) result.add(apt);
        }
        return result;
    }

    public void updateAppointment(Appointment appointment) {
        appointments.put(appointment.getId(), appointment);
    }

    // ========== Gestion des Dossiers Médicaux ==========

    public void addMedicalRecord(MedicalRecord record) {
        medicalRecords.put(record.getId(), record);
        medicalRecordsByPatient.put(record.getPatientId(), record.getId());
    }

    public MedicalRecord getMedicalRecordById(String id) {
        return medicalRecords.get(id);
    }

    public MedicalRecord getMedicalRecordByPatientId(String patientId) {
        String recordId = medicalRecordsByPatient.get(patientId);
        return recordId != null ? medicalRecords.get(recordId) : null;
    }

    public void updateMedicalRecord(MedicalRecord record) {
        medicalRecords.put(record.getId(), record);
    }

    // ========== Gestion des Consultations ==========

    public void addConsultation(Consultation consultation) {
        consultations.put(consultation.getId(), consultation);
        consultationsByPatient
                .computeIfAbsent(consultation.getPatientId(), k -> ConcurrentHashMap.newKeySet())
                .add(consultation.getId());
    }

    public Consultation getConsultationById(String id) {
        return consultations.get(id);
    }

    public Collection<Consultation> getAllConsultations() {
        return new ArrayList<>(consultations.values());
    }

    public List<Consultation> getConsultationsByPatient(String patientId) {
        Set<String> ids = consultationsByPatient.get(patientId);
        if (ids == null) return new ArrayList<>();

        List<Consultation> result = new ArrayList<>();
        for (String id : ids) {
            Consultation cons = consultations.get(id);
            if (cons != null) result.add(cons);
        }
        return result;
    }

    // ========== Gestion des Prescriptions ==========

    public void addPrescription(Prescription prescription) {
        prescriptions.put(prescription.getId(), prescription);

        prescriptionsByPatient
                .computeIfAbsent(prescription.getPatientId(), k -> ConcurrentHashMap.newKeySet())
                .add(prescription.getId());
    }

    public Prescription getPrescriptionById(String id) {
        return prescriptions.get(id);
    }

    public Collection<Prescription> getAllPrescriptions() {
        return new ArrayList<>(prescriptions.values());
    }

    public List<Prescription> getPrescriptionsByPatient(String patientId) {
        Set<String> ids = prescriptionsByPatient.get(patientId);
        if (ids == null) return new ArrayList<>();

        List<Prescription> result = new ArrayList<>();
        for (String id : ids) {
            Prescription pres = prescriptions.get(id);
            if (pres != null) result.add(pres);
        }
        return result;
    }

    // ========== Gestion des Paiements ==========

    public void addPayment(Payment payment) {
        payments.put(payment.getId(), payment);

        paymentsByPatient
                .computeIfAbsent(payment.getPatientId(), k -> ConcurrentHashMap.newKeySet())
                .add(payment.getId());
    }

    public Payment getPaymentById(String id) {
        return payments.get(id);
    }

    public Collection<Payment> getAllPayments() {
        return new ArrayList<>(payments.values());
    }

    // ========== Gestion des Sessions ==========

    public void addSession(String token, String userId) {
        activeSessions.put(token, userId);
    }

    public String getUserIdByToken(String token) {
        return activeSessions.get(token);
    }

    public void removeSession(String token) {
        activeSessions.remove(token);
    }

    public boolean isValidSession(String token) {
        return activeSessions.containsKey(token);
    }
}
