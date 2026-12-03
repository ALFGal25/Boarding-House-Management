package com.jdm.bhms.model;

public class Tenant {
    private int id;
    private String fullName, contactNumber, address, emergencyContact;
    private String username;   // login account (read from users table)
    private String roomNumber; // current room, null when not assigned

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { this.fullName = v; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String v) { this.contactNumber = v; }
    public String getAddress() { return address; }
    public void setAddress(String v) { this.address = v; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String v) { this.emergencyContact = v; }
    public String getUsername() { return username; }
    public void setUsername(String v) { this.username = v; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String v) { this.roomNumber = v; }

    @Override
    public String toString() { return fullName; }
}
