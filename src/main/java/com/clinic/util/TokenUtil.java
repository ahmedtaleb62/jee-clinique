package com.clinic.util;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utilitaire pour générer et valider des tokens de session
 * Version simplifiée sans JWT externe pour rester compatible avec Tomcat
 */
public class TokenUtil {
    
    private static final int TOKEN_LENGTH = 32;
    
    /**
     * Génère un token aléatoire sécurisé
     */
    public static String generateToken(String userId) {
        SecureRandom random = new SecureRandom();
        byte[] tokenBytes = new byte[TOKEN_LENGTH];
        random.nextBytes(tokenBytes);
        
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        
        // Ajouter le timestamp pour expiration
        long timestamp = System.currentTimeMillis();
        return token + "." + timestamp + "." + userId;
    }
    
    /**
     * Extrait l'userId d'un token
     */
    public static String extractUserId(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        
        String[] parts = token.split("\\.");
        if (parts.length < 3) {
            return null;
        }
        
        return parts[2];
    }
    
    /**
     * Vérifie si un token est expiré (24 heures)
     */
    public static boolean isTokenExpired(String token) {
        if (token == null || token.isEmpty()) {
            return true;
        }
        
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return true;
        }
        
        try {
            long timestamp = Long.parseLong(parts[1]);
            long currentTime = System.currentTimeMillis();
            long expirationTime = 24 * 60 * 60 * 1000; // 24 heures
            
            return (currentTime - timestamp) > expirationTime;
        } catch (NumberFormatException e) {
            return true;
        }
    }
    
    /**
     * Valide un token
     */
    public static boolean validateToken(String token) {
        return token != null && !token.isEmpty() && !isTokenExpired(token);
    }
}