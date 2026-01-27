 
package com.clinic.model;

import java.io.Serializable;
import java.util.UUID;

public class ConsultationRoom implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String roomNumber;
    private String specialtyId;
    private boolean isAvailable;
    private String equipment;
    
    public ConsultationRoom() {
        this.id = UUID.randomUUID().toString();
        this.isAvailable = true;
    }
    
    public ConsultationRoom(String roomNumber, String specialtyId) {
        this();
        this.roomNumber = roomNumber;
        this.specialtyId = specialtyId;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getRoomNumber() {
        return roomNumber;
    }
    
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
    
    public String getSpecialtyId() {
        return specialtyId;
    }
    
    public void setSpecialtyId(String specialtyId) {
        this.specialtyId = specialtyId;
    }
    
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    public String getEquipment() {
        return equipment;
    }
    
    public void setEquipment(String equipment) {
        this.equipment = equipment;
    }
    
    @Override
    public String toString() {
        return "ConsultationRoom{" +
                "roomNumber='" + roomNumber + '\'' +
                ", isAvailable=" + isAvailable +
                '}';
    }
}
