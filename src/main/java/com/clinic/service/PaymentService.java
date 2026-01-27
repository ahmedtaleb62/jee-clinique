package com.clinic.service;

import com.clinic.model.*;
import com.clinic.storage.DataStorage;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour gérer les paiements
 */
public class PaymentService {
    
    private final DataStorage storage;
    
    public PaymentService() {
        this.storage = DataStorage.getInstance();
    }
    
    /**
     * Enregistre un paiement pour un rendez-vous
     */
    public Payment processPayment(String appointmentId, String patientId, 
                                 double amount, String paymentMethod, 
                                 String processedBy, String notes) {
        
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
        
        // Vérifier le montant
        if (amount <= 0) {
            throw new IllegalArgumentException("Montant invalide");
        }
        
        // Créer le paiement
        Payment payment = new Payment(appointmentId, patientId, amount, 
                                     paymentMethod, processedBy);
        
        if (notes != null) {
            payment.setNotes(notes);
        }
        
        storage.addPayment(payment);
        
        return payment;
    }
    
    /**
     * Récupère un paiement par ID
     */
    public Payment getPaymentById(String paymentId) {
        Payment payment = storage.getPaymentById(paymentId);
        
        if (payment == null) {
            throw new IllegalArgumentException("Paiement non trouvé");
        }
        
        return payment;
    }
    
    /**
     * Récupère tous les paiements
     */
    public List<Payment> getAllPayments() {
        return new ArrayList<>(storage.getAllPayments());
    }
    
    /**
     * Récupère les paiements d'un patient
     */
    public List<Payment> getPatientPayments(String patientId) {
        return storage.getAllPayments().stream()
            .filter(p -> p.getPatientId().equals(patientId))
            .sorted(Comparator.comparing(Payment::getPaymentDate).reversed())
            .collect(Collectors.toList());
    }
    
    /**
     * Récupère les paiements pour une période donnée
     */
    public List<Payment> getPaymentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return storage.getAllPayments().stream()
            .filter(p -> !p.getPaymentDate().isBefore(startDate) && 
                        !p.getPaymentDate().isAfter(endDate))
            .sorted(Comparator.comparing(Payment::getPaymentDate))
            .collect(Collectors.toList());
    }
    
    /**
     * Calcule le revenu total pour une période
     */
    public double calculateTotalRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        return getPaymentsByDateRange(startDate, endDate).stream()
            .mapToDouble(Payment::getAmount)
            .sum();
    }
    
    /**
     * Calcule le revenu par médecin
     */
    public Map<String, Double> calculateRevenueByDoctor(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Double> revenueByDoctor = new HashMap<>();
        
        List<Payment> payments = getPaymentsByDateRange(startDate, endDate);
        
        for (Payment payment : payments) {
            Appointment appointment = storage.getAppointmentById(payment.getAppointmentId());
            if (appointment != null) {
                String doctorId = appointment.getDoctorId();
                revenueByDoctor.merge(doctorId, payment.getAmount(), Double::sum);
            }
        }
        
        return revenueByDoctor;
    }
    
    /**
     * Calcule le revenu par spécialité
     */
    public Map<String, Double> calculateRevenueBySpecialty(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Double> revenueBySpecialty = new HashMap<>();
        
        List<Payment> payments = getPaymentsByDateRange(startDate, endDate);
        
        for (Payment payment : payments) {
            Appointment appointment = storage.getAppointmentById(payment.getAppointmentId());
            if (appointment != null) {
                String specialtyId = appointment.getSpecialtyId();
                if (specialtyId != null) {
                    revenueBySpecialty.merge(specialtyId, payment.getAmount(), Double::sum);
                }
            }
        }
        
        return revenueBySpecialty;
    }
    
    /**
     * Génère un reçu de paiement
     */
    public String generateReceipt(String paymentId) {
        Payment payment = storage.getPaymentById(paymentId);
        
        if (payment == null) {
            throw new IllegalArgumentException("Paiement non trouvé");
        }
        
        Patient patient = storage.getPatientById(payment.getPatientId());
        Appointment appointment = storage.getAppointmentById(payment.getAppointmentId());
        Doctor doctor = null;
        Specialty specialty = null;
        
        if (appointment != null) {
            doctor = storage.getDoctorById(appointment.getDoctorId());
            if (doctor != null) {
                specialty = storage.getSpecialtyById(doctor.getSpecialtyId());
            }
        }
        
        StringBuilder receipt = new StringBuilder();
        receipt.append("==========================================\n");
        receipt.append("          REÇU DE PAIEMENT                \n");
        receipt.append("==========================================\n\n");
        
        receipt.append("Clinique Médicale\n");
        receipt.append("Nouakchott, Mauritanie\n\n");
        
        receipt.append("------------------------------------------\n");
        receipt.append("Reçu N°: ").append(payment.getReceiptNumber()).append("\n");
        receipt.append("Date: ").append(payment.getPaymentDate()).append("\n");
        receipt.append("------------------------------------------\n\n");
        
        if (patient != null) {
            receipt.append("PATIENT:\n");
            receipt.append("Nom: ").append(patient.getFullName()).append("\n");
            receipt.append("N° SS: ").append(patient.getSocialSecurityNumber()).append("\n\n");
        }
        
        if (doctor != null) {
            receipt.append("MÉDECIN:\n");
            receipt.append("Dr. ").append(doctor.getFullName()).append("\n");
            if (specialty != null) {
                receipt.append("Spécialité: ").append(specialty.getName()).append("\n");
            }
            receipt.append("\n");
        }
        
        receipt.append("------------------------------------------\n");
        receipt.append("DÉTAILS DU PAIEMENT:\n");
        receipt.append("------------------------------------------\n");
        receipt.append(String.format("Montant: %.2f MRU\n", payment.getAmount()));
        receipt.append("Mode de paiement: ").append(payment.getPaymentMethod()).append("\n");
        
        if (payment.getNotes() != null && !payment.getNotes().isEmpty()) {
            receipt.append("Notes: ").append(payment.getNotes()).append("\n");
        }
        
        receipt.append("\n------------------------------------------\n");
        receipt.append("Traité par: ").append(payment.getProcessedBy()).append("\n");
        receipt.append("==========================================\n");
        receipt.append("         MERCI DE VOTRE VISITE            \n");
        receipt.append("==========================================\n");
        
        return receipt.toString();
    }
    
    /**
     * Récupère les paiements du jour
     */
    public List<Payment> getTodayPayments() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusSeconds(1);
        return getPaymentsByDateRange(startOfDay, endOfDay);
    }
    
    /**
     * Calcule le revenu du jour
     */
    public double getTodayRevenue() {
        return getTodayPayments().stream()
            .mapToDouble(Payment::getAmount)
            .sum();
    }
}