package com.clinic.rest;

import com.clinic.dto.LoginRequest;
import com.clinic.dto.LoginResponse;
import com.clinic.service.AuthService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * REST Resource pour l'authentification
 * Endpoints publics (pas de filtre d'authentification)
 */
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    
    private final AuthService authService;
    
    public AuthResource() {
        this.authService = new AuthService();
    }
    
    /**
     * POST /api/auth/login
     * Authentifie un utilisateur
     */
    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            
            if (response.isSuccess()) {
                return Response.ok(response).build();
            } else {
                return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(response)
                    .build();
            }
            
        } catch (Exception e) {
            LoginResponse errorResponse = new LoginResponse(false, 
                "Erreur lors de l'authentification: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(errorResponse)
                .build();
        }
    }
    
    /**
     * POST /api/auth/logout
     * Déconnecte un utilisateur
     */
    @POST
    @Path("/logout")
    public Response logout(@HeaderParam("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                authService.logout(token);
            }
            
            return Response.ok()
                .entity(new LoginResponse(true, "Déconnexion réussie"))
                .build();
                
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new LoginResponse(false, "Erreur lors de la déconnexion"))
                .build();
        }
    }
    
    /**
     * POST /api/auth/change-password
     * Change le mot de passe de l'utilisateur connecté
     */
    @POST
    @Path("/change-password")
    public Response changePassword(
            @HeaderParam("Authorization") String authHeader,
            ChangePasswordRequest request) {
        
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new LoginResponse(false, "Non authentifié"))
                    .build();
            }
            
            String token = authHeader.substring(7);
            var user = authService.getUserFromToken(token);
            
            if (user == null) {
                return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new LoginResponse(false, "Session invalide"))
                    .build();
            }
            
            boolean success = authService.changePassword(
                user.getId(), 
                request.getOldPassword(), 
                request.getNewPassword()
            );
            
            if (success) {
                return Response.ok()
                    .entity(new LoginResponse(true, "Mot de passe modifié avec succès"))
                    .build();
            } else {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new LoginResponse(false, "Ancien mot de passe incorrect"))
                    .build();
            }
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new LoginResponse(false, "Erreur: " + e.getMessage()))
                .build();
        }
    }
    
    // Classe interne pour la requête de changement de mot de passe
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
        
        public String getOldPassword() {
            return oldPassword;
        }
        
        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }
        
        public String getNewPassword() {
            return newPassword;
        }
        
        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}