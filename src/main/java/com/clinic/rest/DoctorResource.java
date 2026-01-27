package com.clinic.rest;

import com.clinic.model.*;
import com.clinic.service.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.*;

/**
 * REST Resource pour les opérations des médecins
 */
@Path("/doctor")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DoctorResource {
    
    private final AppointmentService appointmentService;
    private final MedicalRecordService medicalRecordService;
    private final PrescriptionService prescriptionService;
    private final PatientService patientService;
    
    public DoctorResource() {
        this.appointmentService = new AppointmentService();
        this.medicalRecordService = new MedicalRecordService();
        this.prescriptionService = new PrescriptionService();
        this.patientService = new PatientService();
    }
    
    /**
     * GET /api/doctor/appointments
     * Récupère le planning du médecin
     */
    @GET
    @Path("/appointments")
    public Response getMyAppointments(
            @HeaderParam("userId") String doctorId,
            @QueryParam("date") String dateStr) {
        
        try {
            LocalDate date = dateStr != null ? 
                LocalDate.parse(dateStr) : LocalDate.now();
            
            List<Appointment> appointments = 
                appointmentService.getDoctorAppointments(doctorId, date);
            
            return Response.ok(appointments).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/doctor/patients/{patientId}
     * Récupère les informations d'un patient
     */
    @GET
    @Path("/patients/{patientId}")
    public Response getPatient(
            @HeaderParam("userId") String doctorId,
            @PathParam("patientId") String patientId) {
        
        try {
            Patient patient = patientService.getPatientById(patientId);
            
            if (patient == null) {
                return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("message", "Patient non trouvé"))
                    .build();
            }
            
            return Response.ok(patient).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/doctor/patients/{patientId}/medical-record
     * Récupère le dossier médical d'un patient
     */
    @GET
    @Path("/patients/{patientId}/medical-record")
    public Response getPatientMedicalRecord(
            @HeaderParam("userId") String doctorId,
            @PathParam("patientId") String patientId) {
        
        try {
            // Vérifier les droits d'accès
            if (!medicalRecordService.canDoctorAccessRecord(doctorId, patientId)) {
                return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("message", "Accès refusé au dossier médical"))
                    .build();
            }
            
            MedicalRecord record = medicalRecordService.getMedicalRecord(patientId);
            return Response.ok(record).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/doctor/patients/{patientId}/consultations
     * Récupère l'historique des consultations d'un patient
     */
    @GET
    @Path("/patients/{patientId}/consultations")
    public Response getPatientConsultations(
            @HeaderParam("userId") String doctorId,
            @PathParam("patientId") String patientId) {
        
        try {
            List<Consultation> consultations = 
                medicalRecordService.getPatientConsultationHistory(patientId);
            
            return Response.ok(consultations).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * POST /api/doctor/consultations
     * Crée une nouvelle consultation
     */
    @POST
    @Path("/consultations")
    public Response createConsultation(
            @HeaderParam("userId") String doctorId,
            ConsultationRequest request) {
        
        try {
            Consultation consultation = medicalRecordService.addConsultation(
                request.getAppointmentId(),
                request.getPatientId(),
                doctorId,
                request.getSymptoms(),
                request.getDiagnosis(),
                request.getTreatment()
            );
            
            return Response.status(Response.Status.CREATED)
                .entity(consultation)
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    /**
     * PUT /api/doctor/consultations/{consultationId}
     * Met à jour une consultation
     */
    @PUT
    @Path("/consultations/{consultationId}")
    public Response updateConsultation(
            @HeaderParam("userId") String doctorId,
            @PathParam("consultationId") String consultationId,
            Consultation consultation) {
        
        try {
            Consultation updated = medicalRecordService.updateConsultation(
                consultationId, consultation);
            
            return Response.ok(updated).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    /**
     * POST /api/doctor/prescriptions
     * Crée une nouvelle prescription
     */
    @POST
    @Path("/prescriptions")
    public Response createPrescription(
            @HeaderParam("userId") String doctorId,
            PrescriptionRequest request) {
        
        try {
            Prescription prescription = prescriptionService.createPrescription(
                request.getConsultationId(),
                request.getPatientId(),
                doctorId,
                request.getMedications(),
                request.getSpecialInstructions()
            );
            
            return Response.status(Response.Status.CREATED)
                .entity(prescription)
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    /**
     * POST /api/doctor/appointments/{appointmentId}/complete
     * Marque un rendez-vous comme terminé
     */
    @POST
    @Path("/appointments/{appointmentId}/complete")
    public Response completeAppointment(
            @PathParam("appointmentId") String appointmentId) {
        
        try {
            appointmentService.completeAppointment(appointmentId);
            
            return Response.ok()
                .entity(Map.of("success", true, "message", "Rendez-vous terminé"))
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    // Classes internes pour les requêtes
    public static class ConsultationRequest {
        private String appointmentId;
        private String patientId;
        private String symptoms;
        private String diagnosis;
        private String treatment;
        
        public String getAppointmentId() { return appointmentId; }
        public void setAppointmentId(String appointmentId) { 
            this.appointmentId = appointmentId; 
        }
        
        public String getPatientId() { return patientId; }
        public void setPatientId(String patientId) { this.patientId = patientId; }
        
        public String getSymptoms() { return symptoms; }
        public void setSymptoms(String symptoms) { this.symptoms = symptoms; }
        
        public String getDiagnosis() { return diagnosis; }
        public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
        
        public String getTreatment() { return treatment; }
        public void setTreatment(String treatment) { this.treatment = treatment; }
    }
    
    public static class PrescriptionRequest {
        private String consultationId;
        private String patientId;
        private List<Medication> medications;
        private String specialInstructions;
        
        public String getConsultationId() { return consultationId; }
        public void setConsultationId(String consultationId) { 
            this.consultationId = consultationId; 
        }
        
        public String getPatientId() { return patientId; }
        public void setPatientId(String patientId) { this.patientId = patientId; }
        
        public List<Medication> getMedications() { return medications; }
        public void setMedications(List<Medication> medications) { 
            this.medications = medications; 
        }
        
        public String getSpecialInstructions() { return specialInstructions; }
        public void setSpecialInstructions(String specialInstructions) { 
            this.specialInstructions = specialInstructions; 
        }
    }
}