package com.clinic.rest;

import com.clinic.model.*;
import com.clinic.service.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Resource pour les opérations des patients
 */
@Path("/patient")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PatientResource {
    
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;
    private final DoctorService doctorService;
    
    public PatientResource() {
        this.patientService = new PatientService();
        this.appointmentService = new AppointmentService();
        this.prescriptionService = new PrescriptionService();
        this.doctorService = new DoctorService();
    }
    
    /**
     * POST /api/patient/register
     * Inscription d'un nouveau patient (PUBLIC)
     */
    @POST
    @Path("/register")
    public Response registerPatient(Patient patient) {
        try {
            Patient registered = patientService.registerPatient(patient);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Inscription réussie");
            response.put("patientId", registered.getId());
            
            return Response.status(Response.Status.CREATED)
                .entity(response)
                .build();
                
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(error)
                .build();
                
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Erreur serveur: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(error)
                .build();
        }
    }
    
    /**
     * GET /api/patient/me
     * Récupère les informations du patient connecté
     */
    @GET
    @Path("/me")
    public Response getCurrentPatient(@HeaderParam("userId") String userId) {
        try {
            Patient patient = patientService.getPatientById(userId);
            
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
     * PUT /api/patient/me
     * Met à jour les informations du patient connecté
     */
    @PUT
    @Path("/me")
    public Response updateCurrentPatient(
            @HeaderParam("userId") String userId,
            Patient patient) {
        
        try {
            patient.setId(userId);
            Patient updated = patientService.updatePatient(patient);
            
            return Response.ok(updated).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/patient/appointments
     * Récupère les rendez-vous du patient
     */
    @GET
    @Path("/appointments")
    public Response getMyAppointments(@HeaderParam("userId") String userId) {
        try {
            List<Appointment> appointments = appointmentService.getPatientAppointments(userId);
            return Response.ok(appointments).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/patient/appointments/upcoming
     * Récupère les rendez-vous à venir
     */
    @GET
    @Path("/appointments/upcoming")
    public Response getUpcomingAppointments(@HeaderParam("userId") String userId) {
        try {
            List<Appointment> appointments = 
                appointmentService.getPatientUpcomingAppointments(userId);
            return Response.ok(appointments).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * POST /api/patient/appointments
     * Crée un nouveau rendez-vous
     */
    @POST
    @Path("/appointments")
    public Response createAppointment(
            @HeaderParam("userId") String userId,
            AppointmentRequest request) {
        
        try {
            Appointment appointment = appointmentService.createAppointment(
                userId,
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
     * DELETE /api/patient/appointments/{appointmentId}
     * Annule un rendez-vous
     */
    @DELETE
    @Path("/appointments/{appointmentId}")
    public Response cancelAppointment(
            @HeaderParam("userId") String userId,
            @PathParam("appointmentId") String appointmentId,
            @QueryParam("reason") String reason) {
        
        try {
            appointmentService.cancelAppointment(appointmentId, userId, reason);
            
            return Response.ok()
                .entity(Map.of("success", true, "message", "Rendez-vous annulé"))
                .build();
                
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/patient/prescriptions
     * Récupère les ordonnances du patient
     */
    @GET
    @Path("/prescriptions")
    public Response getMyPrescriptions(@HeaderParam("userId") String userId) {
        try {
            List<Prescription> prescriptions = 
                prescriptionService.getPatientPrescriptions(userId);
            return Response.ok(prescriptions).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of("message", "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * GET /api/patient/prescriptions/{prescriptionId}/download
     * Télécharge une ordonnance en PDF
     */
    @GET
    @Path("/prescriptions/{prescriptionId}/download")
    @Produces(MediaType.TEXT_PLAIN)
    public Response downloadPrescription(
            @HeaderParam("userId") String userId,
            @PathParam("prescriptionId") String prescriptionId) {
        
        try {
            Prescription prescription = 
                prescriptionService.getPrescriptionById(prescriptionId);
            
            // Vérifier que l'ordonnance appartient au patient
            if (!prescription.getPatientId().equals(userId)) {
                return Response.status(Response.Status.FORBIDDEN)
                    .entity("Accès refusé")
                    .build();
            }
            
            String pdfContent = prescriptionService.generatePrescriptionPDF(prescriptionId);
            
            return Response.ok(pdfContent)
                .header("Content-Disposition", 
                       "attachment; filename=prescription_" + prescriptionId + ".txt")
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Erreur: " + e.getMessage())
                .build();
        }
    }
    
    /**
     * GET /api/patient/doctors
     * Récupère la liste des médecins disponibles
     */
    @GET
    @Path("/doctors")
    public Response getAvailableDoctors(
            @QueryParam("specialtyId") String specialtyId) {
        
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
    
    // Classe interne pour la requête de rendez-vous
    public static class AppointmentRequest {
        private String doctorId;
        private java.time.LocalDateTime appointmentDateTime;
        private String reason;
        private com.clinic.model.enums.AppointmentType type;
        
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
}