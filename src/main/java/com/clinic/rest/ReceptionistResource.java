package com.clinic.rest;

import com.clinic.model.*;
import com.clinic.service.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.*;

/**
 * REST Resource pour les opérations du réceptionniste
 */
@Path("/receptionist")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReceptionistResource {
    
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final PaymentService paymentService;
    private final DoctorService doctorService;
    private final SpecialtyService specialtyService;
    
    public ReceptionistResource() {
        this.patientService = new PatientService();
        this.appointmentService = new AppointmentService();
        this.paymentService = new PaymentService();
        this.doctorService = new DoctorService();
        this.specialtyService = new SpecialtyService();
    }
    
    // ========== Gestion des Patients ==========
    
    /**
     * GET /api/receptionist/patients
     * Récupère tous les patients
     */
    @GET
    @Path("/patients")
    public Response getAllPatients() {
        try {
            List<Patient> patients = patientService.getAllPatients();
            return Response.ok(patients).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/receptionist/patients/search
     * Recherche des patients
     */
    @GET
    @Path("/patients/search")
    public Response searchPatients(@QueryParam("q") String searchTerm) {
        try {
            List<Patient> patients = patientService.searchPatientsByName(searchTerm);
            return Response.ok(patients).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * POST /api/receptionist/patients
     * Crée un nouveau patient
     */
    @POST
    @Path("/patients")
    public Response createPatient(Patient patient) {
        try {
            Patient created = patientService.registerPatient(patient);
            
            return Response.status(Response.Status.CREATED)
                .entity(created)
                .build();
                
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * PUT /api/receptionist/patients/{patientId}
     * Met à jour un patient
     */
    @PUT
    @Path("/patients/{patientId}")
    public Response updatePatient(
            @PathParam("patientId") String patientId,
            Patient patient) {
        
        try {
            patient.setId(patientId);
            Patient updated = patientService.updatePatient(patient);
            
            return Response.ok(updated).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    // ========== Gestion des Rendez-vous ==========
    
    /**
     * POST /api/receptionist/appointments
     * Crée un rendez-vous pour un patient
     */
    @POST
    @Path("/appointments")
    public Response createAppointment(AppointmentRequest request) {
        try {
            Appointment appointment = appointmentService.createAppointment(
                request.getPatientId(),
                request.getDoctorId(),
                request.getAppointmentDateTime(),
                request.getReason(),
                request.getType()
            );
            
            return Response.status(Response.Status.CREATED)
                .entity(appointment)
                .build();
                
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * PUT /api/receptionist/appointments/{appointmentId}
     * Modifie un rendez-vous
     */
    @PUT
    @Path("/appointments/{appointmentId}")
    public Response updateAppointment(
            @PathParam("appointmentId") String appointmentId,
            AppointmentRequest request) {
        
        try {
            // Annuler l'ancien rendez-vous
            appointmentService.cancelAppointment(appointmentId, "Réceptionniste", 
                "Modification de rendez-vous");
            
            // Créer un nouveau rendez-vous
            Appointment newAppointment = appointmentService.createAppointment(
                request.getPatientId(),
                request.getDoctorId(),
                request.getAppointmentDateTime(),
                request.getReason(),
                request.getType()
            );
            
            return Response.ok(newAppointment).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    /**
     * DELETE /api/receptionist/appointments/{appointmentId}
     * Annule un rendez-vous
     */
    @DELETE
    @Path("/appointments/{appointmentId}")
    public Response cancelAppointment(
            @PathParam("appointmentId") String appointmentId,
            @QueryParam("reason") String reason) {
        
        try {
            appointmentService.cancelAppointment(appointmentId, "Réceptionniste", reason);
            
            return Response.ok()
                .entity(Map.of("success", true, "message", "Rendez-vous annulé"))
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/receptionist/doctors
     * Récupère la liste des médecins
     */
    @GET
    @Path("/doctors")
    public Response getDoctors(@QueryParam("specialtyId") String specialtyId) {
        try {
            List<Doctor> doctors;
            
            if (specialtyId != null && !specialtyId.isEmpty()) {
                doctors = doctorService.getDoctorsBySpecialty(specialtyId);
            } else {
                doctors = doctorService.getAllDoctors();
            }
            
            return Response.ok(doctors).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/receptionist/doctors/{doctorId}/schedule
     * Récupère le planning d'un médecin
     */
    @GET
    @Path("/doctors/{doctorId}/schedule")
    public Response getDoctorSchedule(
            @PathParam("doctorId") String doctorId,
            @QueryParam("date") String dateStr) {
        
        try {
            LocalDate date = dateStr != null ? 
                LocalDate.parse(dateStr) : LocalDate.now();
            
            List<Appointment> appointments = 
                appointmentService.getDoctorAppointments(doctorId, date);
            
            List<java.time.LocalDateTime> availableSlots = 
                appointmentService.getAvailableSlots(doctorId, date);
            
            Map<String, Object> schedule = new HashMap<>();
            schedule.put("appointments", appointments);
            schedule.put("availableSlots", availableSlots);
            
            return Response.ok(schedule).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    // ========== Gestion des Paiements ==========
    
    /**
     * POST /api/receptionist/payments
     * Enregistre un paiement
     */
    @POST
    @Path("/payments")
    public Response processPayment(
            @HeaderParam("userId") String receptionistId,
            PaymentRequest request) {
        
        try {
            Payment payment = paymentService.processPayment(
                request.getAppointmentId(),
                request.getPatientId(),
                request.getAmount(),
                request.getPaymentMethod(),
                receptionistId,
                request.getNotes()
            );
            
            return Response.status(Response.Status.CREATED)
                .entity(payment)
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/receptionist/payments/{paymentId}/receipt
     * Génère un reçu de paiement
     */
    @GET
    @Path("/payments/{paymentId}/receipt")
    @Produces(MediaType.TEXT_PLAIN)
    public Response generateReceipt(@PathParam("paymentId") String paymentId) {
        try {
            String receipt = paymentService.generateReceipt(paymentId);
            
            return Response.ok(receipt)
                .header("Content-Disposition", 
                       "attachment; filename=receipt_" + paymentId + ".txt")
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Erreur: " + e.getMessage())
                .build();
        }
    }
    
    /**
     * GET /api/receptionist/specialties
     * Récupère toutes les spécialités
     */
    @GET
    @Path("/specialties")
    public Response getAllSpecialties() {
        try {
            List<Specialty> specialties = specialtyService.getAllSpecialties();
            return Response.ok(specialties).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    // Classes internes pour les requêtes
    public static class AppointmentRequest {
        private String patientId;
        private String doctorId;
        private java.time.LocalDateTime appointmentDateTime;
        private String reason;
        private com.clinic.model.enums.AppointmentType type;
        
        public String getPatientId() { return patientId; }
        public void setPatientId(String patientId) { this.patientId = patientId; }
        
        public String getDoctorId() { return doctorId; }
        public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
        
        public java.time.LocalDateTime getAppointmentDateTime() { 
            return appointmentDateTime; 
        }
        public void setAppointmentDateTime(java.time.LocalDateTime appointmentDateTime) { 
            this.appointmentDateTime = appointmentDateTime; 
        }
        
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        
        public com.clinic.model.enums.AppointmentType getType() { return type; }
        public void setType(com.clinic.model.enums.AppointmentType type) { 
            this.type = type; 
        }
    }
    
    public static class PaymentRequest {
        private String appointmentId;
        private String patientId;
        private double amount;
        private String paymentMethod;
        private String notes;
        
        public String getAppointmentId() { return appointmentId; }
        public void setAppointmentId(String appointmentId) { 
            this.appointmentId = appointmentId; 
        }
        
        public String getPatientId() { return patientId; }
        public void setPatientId(String patientId) { this.patientId = patientId; }
        
        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
        
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { 
            this.paymentMethod = paymentMethod; 
        }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}