package com.clinic.service;

import com.clinic.model.Specialty;
import com.clinic.storage.DataStorage;
import com.clinic.util.ValidationUtil;
import java.util.*;

/**
 * Service pour gérer les spécialités médicales
 */
public class SpecialtyService {
    
    private final DataStorage storage;
    
    public SpecialtyService() {
        this.storage = DataStorage.getInstance();
    }
    
    /**
     * Crée une nouvelle spécialité
     */
    public Specialty createSpecialty(String name, String description, double consultationFee) {
        
        if (!ValidationUtil.isNotEmpty(name)) {
            throw new IllegalArgumentException("Nom de spécialité requis");
        }
        
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Tarif de consultation invalide");
        }
        
        Specialty specialty = new Specialty(name, description, consultationFee);
        storage.addSpecialty(specialty);
        
        return specialty;
    }
    
    /**
     * Récupère toutes les spécialités
     */
    public List<Specialty> getAllSpecialties() {
        return new ArrayList<>(storage.getAllSpecialties());
    }
    
    /**
     * Récupère une spécialité par ID
     */
    public Specialty getSpecialtyById(String specialtyId) {
        Specialty specialty = storage.getSpecialtyById(specialtyId);
        
        if (specialty == null) {
            throw new IllegalArgumentException("Spécialité non trouvée");
        }
        
        return specialty;
    }
    
    /**
     * Met à jour une spécialité
     */
    public Specialty updateSpecialty(String specialtyId, String name, 
                                     String description, Double consultationFee) {
        
        Specialty specialty = storage.getSpecialtyById(specialtyId);
        
        if (specialty == null) {
            throw new IllegalArgumentException("Spécialité non trouvée");
        }
        
        if (ValidationUtil.isNotEmpty(name)) {
            specialty.setName(name);
        }
        
        if (description != null) {
            specialty.setDescription(description);
        }
        
        if (consultationFee != null && consultationFee >= 0) {
            specialty.setConsultationFee(consultationFee);
        }
        
        storage.updateSpecialty(specialty);
        
        return specialty;
    }
    
    /**
     * Supprime une spécialité
     */
    public void deleteSpecialty(String specialtyId) {
        Specialty specialty = storage.getSpecialtyById(specialtyId);
        
        if (specialty == null) {
            throw new IllegalArgumentException("Spécialité non trouvée");
        }
        
        // Vérifier qu'aucun médecin n'utilise cette spécialité
        boolean hasDoctors = storage.getAllDoctors().stream()
            .anyMatch(d -> specialtyId.equals(d.getSpecialtyId()));
        
        if (hasDoctors) {
            throw new IllegalArgumentException("Impossible de supprimer une spécialité utilisée par des médecins");
        }
        
        storage.deleteSpecialty(specialtyId);
    }
}