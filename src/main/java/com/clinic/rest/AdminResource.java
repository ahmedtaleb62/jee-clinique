package com.clinic.rest;

import com.clinic.model.*;
import com.clinic.service.*;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.*;

/**
 * REST Resource pour les opérations administrateur
 */
@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AdminResource {

    private final DoctorService doctorService;
    private final SpecialtyService specialtyService;
    private final PaymentService paymentService;
    private final PatientService patientService;
    private final AuthService authService;

    public AdminResource() {
        this.doctorService = new DoctorService();
        this.specialtyService = new SpecialtyService();
        this.paymentService = new PaymentService();
        this.patientService = new PatientService();
        this.authService = new AuthService();
    }

    // ========== Gestion des Médecins ==========

    /**
     * GET /api/admin/doctors
     */
    @GET
    @Path("/doctors")
    public Response getAllDoctors() {
        try {
            List<Doctor> doctors = doctorService.getAllDoctors();
            return Response.ok(doctors).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * POST /api/admin/doctors
     */
    @POST
    @Path("/doctors")
    public Response addDoctor(Doctor doctor) {
        try {
            Doctor created = doctorService.addDoctor(doctor);
            return Response.status(Response.Status.CREATED).entity(created).build();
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
     * PUT /api/admin/doctors/{doctorId}
     */
    @PUT
    @Path("/doctors/{doctorId}")
    public Response updateDoctor(
            @jakarta.ws.rs.PathParam("doctorId") String doctorId, // ✅ تأكيد صريح
            Doctor doctor) {

        try {
            doctor.setId(doctorId);
            Doctor updated = doctorService.updateDoctor(doctor);
            return Response.ok(updated).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", e.getMessage()))
                    .build();
        }
    }

    /**
     * DELETE /api/admin/doctors/{doctorId}
     */
    @DELETE
    @Path("/doctors/{doctorId}")
    public Response deleteDoctor(@jakarta.ws.rs.PathParam("doctorId") String doctorId) {
        try {
            doctorService.deleteDoctor(doctorId);
            return Response.ok()
                    .entity(Map.of("success", true, "message", "Médecin désactivé"))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", e.getMessage()))
                    .build();
        }
    }

    /**
     * POST /api/admin/doctors/{doctorId}/reset-password
     */
    @POST
    @Path("/doctors/{doctorId}/reset-password")
    public Response resetDoctorPassword(@jakarta.ws.rs.PathParam("doctorId") String doctorId) {
        try {
            String newPassword = authService.resetPassword(doctorId);

            if (newPassword == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Médecin non trouvé"))
                        .build();
            }

            return Response.ok()
                    .entity(Map.of("success", true, "newPassword", newPassword))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    // ========== Gestion des Spécialités ==========

    /**
     * GET /api/admin/specialties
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

    /**
     * POST /api/admin/specialties
     */
    @POST
    @Path("/specialties")
    public Response createSpecialty(SpecialtyRequest request) {
        try {
            Specialty specialty = specialtyService.createSpecialty(
                    request.getName(),
                    request.getDescription(),
                    request.getConsultationFee()
            );

            return Response.status(Response.Status.CREATED)
                    .entity(specialty)
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", e.getMessage()))
                    .build();
        }
    }

    /**
     * PUT /api/admin/specialties/{specialtyId}
     */
    @PUT
    @Path("/specialties/{specialtyId}")
    public Response updateSpecialty(
            @jakarta.ws.rs.PathParam("specialtyId") String specialtyId, // ✅ تأكيد صريح
            SpecialtyRequest request) {

        try {
            Specialty specialty = specialtyService.updateSpecialty(
                    specialtyId,
                    request.getName(),
                    request.getDescription(),
                    request.getConsultationFee()
            );

            return Response.ok(specialty).build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", e.getMessage()))
                    .build();
        }
    }

    /**
     * DELETE /api/admin/specialties/{specialtyId}
     */
    @DELETE
    @Path("/specialties/{specialtyId}")
    public Response deleteSpecialty(@jakarta.ws.rs.PathParam("specialtyId") String specialtyId) {
        try {
            specialtyService.deleteSpecialty(specialtyId);

            return Response.ok()
                    .entity(Map.of("success", true, "message", "Spécialité supprimée"))
                    .build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", e.getMessage()))
                    .build();
        }
    }

    // ========== Statistiques et Rapports ==========

    /**
     * GET /api/admin/statistics/revenue
     */
    @GET
    @Path("/statistics/revenue")
    public Response getRevenueStatistics(
            @QueryParam("startDate") String startDateStr,
            @QueryParam("endDate") String endDateStr) {

        try {
            LocalDateTime startDate = (startDateStr != null && !startDateStr.isBlank())
                    ? LocalDateTime.parse(startDateStr)
                    : LocalDateTime.now().minusMonths(1);

            LocalDateTime endDate = (endDateStr != null && !endDateStr.isBlank())
                    ? LocalDateTime.parse(endDateStr)
                    : LocalDateTime.now();

            double totalRevenue = paymentService.calculateTotalRevenue(startDate, endDate);
            Map<String, Double> revenueByDoctor = paymentService.calculateRevenueByDoctor(startDate, endDate);
            Map<String, Double> revenueBySpecialty = paymentService.calculateRevenueBySpecialty(startDate, endDate);

            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalRevenue", totalRevenue);
            statistics.put("revenueByDoctor", revenueByDoctor);
            statistics.put("revenueBySpecialty", revenueBySpecialty);
            statistics.put("period", Map.of("start", startDate, "end", endDate));

            return Response.ok(statistics).build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/admin/statistics/today
     */
    @GET
    @Path("/statistics/today")
    public Response getTodayStatistics() {
        try {
            double todayRevenue = paymentService.getTodayRevenue();
            List<Payment> todayPayments = paymentService.getTodayPayments();

            Map<String, Object> statistics = new HashMap<>();
            statistics.put("revenue", todayRevenue);
            statistics.put("paymentsCount", todayPayments.size());
            statistics.put("payments", todayPayments);

            return Response.ok(statistics).build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("message", "Erreur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/admin/patients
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

    // Classe interne pour les requêtes de spécialité
    public static class SpecialtyRequest {
        private String name;
        private String description;
        private Double consultationFee;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Double getConsultationFee() { return consultationFee; }
        public void setConsultationFee(Double consultationFee) { this.consultationFee = consultationFee; }
    }
}
