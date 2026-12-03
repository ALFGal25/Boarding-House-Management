package com.jdm.bhms.model;

import java.math.BigDecimal;

public class Room {
    private int id, capacity, occupants, reserved;
    private String roomNumber, roomType, description;
    private BigDecimal monthlyRate;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String v) { this.roomNumber = v; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String v) { this.roomType = v; }
    public String getDescription() { return description == null ? "" : description; }
    public void setDescription(String v) { this.description = v; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; }
    public int getOccupants() { return occupants; }
    public void setOccupants(int v) { this.occupants = v; }
    public int getReserved() { return reserved; }
    public void setReserved(int v) { this.reserved = v; }
    public BigDecimal getMonthlyRate() { return monthlyRate; }
    public void setMonthlyRate(BigDecimal v) { this.monthlyRate = v; }

    /** Free beds that are not taken by a tenant or held by a pending/confirmed reservation. */
    public int getAvailableSlots() { return Math.max(0, capacity - occupants - reserved); }

    /** True when a tenant can still be assigned (used by staff). */
    public boolean hasVacancy() { return occupants < capacity; }

    public String getStatus() {
        if (occupants >= capacity) return "Full";
        if (getAvailableSlots() == 0) return "Reserved";
        return occupants > 0 ? "Partly occupied" : "Vacant";
    }

    @Override
    public String toString() { return "Room " + roomNumber; }
}
