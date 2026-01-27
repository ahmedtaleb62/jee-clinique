package com.clinic.service;

import com.clinic.dto.LoginRequest;
import com.clinic.dto.LoginResponse;
import com.clinic.model.User;
import com.clinic.storage.DataStorage;
import com.clinic.util.PasswordUtil;
import com.clinic.util.TokenUtil;
import java.time.LocalDateTime;

/**
 * Service pour gérer l'authentification et l'autorisation
 */
public class AuthService {
    
    private final DataStorage storage;
    
    public AuthService() {
        this.storage = DataStorage.getInstance();
    }
    
    /**
     * Authentifie un utilisateur
     */
    public LoginResponse login(LoginRequest request) {
        LoginResponse response = new LoginResponse();
        
        // Validation
        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            response.setSuccess(false);
            response.setMessage("Nom d'utilisateur requis");
            return response;
        }
        
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            response.setSuccess(false);
            response.setMessage("Mot de passe requis");
            return response;
        }
        
        // Rechercher l'utilisateur
        User user = storage.getUserByUsername(request.getUsername());
        
        if (user == null) {
            response.setSuccess(false);
            response.setMessage("Nom d'utilisateur ou mot de passe incorrect");
            return response;
        }
        
        // Vérifier le mot de passe
        if (!PasswordUtil.verifyPassword(request.getPassword(), user.getPassword())) {
            response.setSuccess(false);
            response.setMessage("Nom d'utilisateur ou mot de passe incorrect");
            return response;
        }
        
        // Vérifier si le compte est actif
        if (!user.isActive()) {
            response.setSuccess(false);
            response.setMessage("Compte désactivé");
            return response;
        }
        
        // Générer un token
        String token = TokenUtil.generateToken(user.getId());
        storage.addSession(token, user.getId());
        
        // Mettre à jour la dernière connexion
        user.setLastLogin(LocalDateTime.now());
        storage.updateUser(user);
        
        // Préparer la réponse
        response.setSuccess(true);
        response.setMessage("Authentification réussie");
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        
        return response;
    }
    
    /**
     * Déconnecte un utilisateur
     */
    public boolean logout(String token) {
        if (token != null && storage.isValidSession(token)) {
            storage.removeSession(token);
            return true;
        }
        return false;
    }
    
    /**
     * Valide un token de session
     */
    public boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        
        if (!TokenUtil.validateToken(token)) {
            return false;
        }
        
        return storage.isValidSession(token);
    }
    
    /**
     * Récupère l'utilisateur à partir d'un token
     */
    public User getUserFromToken(String token) {
        if (!validateToken(token)) {
            return null;
        }
        
        String userId = storage.getUserIdByToken(token);
        return userId != null ? storage.getUserById(userId) : null;
    }
    
    /**
     * Change le mot de passe d'un utilisateur
     */
    public boolean changePassword(String userId, String oldPassword, String newPassword) {
        User user = storage.getUserById(userId);
        
        if (user == null) {
            return false;
        }
        
        // Vérifier l'ancien mot de passe
        if (!PasswordUtil.verifyPassword(oldPassword, user.getPassword())) {
            return false;
        }
        
        // Mettre à jour avec le nouveau mot de passe
        user.setPassword(PasswordUtil.hashPassword(newPassword));
        storage.updateUser(user);
        
        return true;
    }
    
    /**
     * Réinitialise le mot de passe (pour admin)
     */
    public String resetPassword(String userId) {
        User user = storage.getUserById(userId);
        
        if (user == null) {
            return null;
        }
        
        // Générer un nouveau mot de passe aléatoire
        String newPassword = PasswordUtil.generateRandomPassword(10);
        user.setPassword(PasswordUtil.hashPassword(newPassword));
        storage.updateUser(user);
        
        return newPassword;
    }
}