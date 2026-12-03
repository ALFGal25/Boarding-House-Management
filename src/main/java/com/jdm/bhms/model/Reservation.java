package com.jdm.bhms.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Reservation {
    private int id, roomId;
    private String customerName, contactNumber, roomNumber, status;
    private LocalDate moveInDate;
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int v) { this.id = v; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int v) { this.roomId = v; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String v) { this.customerName = v; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String v) { this.contactNumber = v; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String v) { this.roomNumber = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public LocalDate getMoveInDate() { return moveInDate; }
    public void setMoveInDate(LocalDate v) { this.moveInDate = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }
}
