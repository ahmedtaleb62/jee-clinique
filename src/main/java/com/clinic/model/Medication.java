 
package com.clinic.model;

import java.io.Serializable;

public class Medication implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private String dosage;
    private String frequency;
    private int durationDays;
    private String instructions;
    
    public Medication() {
    }
    
    public Medication(String name, String dosage, String frequency, int durationDays) {
        this.name = name;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDosage() {
        return dosage;
    }
    
    public void setDosage(String dosage) {
        this.dosage = dosage;
    }
    
    public String getFrequency() {
        return frequency;
    }
    
    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }
    
    public int getDurationDays() {
        return durationDays;
    }
    
    public void setDurationDays(int durationDays) {
        this.durationDays = durationDays;
    }
    
    public String getInstructions() {
        return instructions;
    }
    
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
    
    @Override
    public String toString() {
        return name + " - " + dosage + " (" + frequency + ") pendant " + durationDays + " jours";
    }
}
