package com.jdm.bhms.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A tenant's rental record: which room, since when, and at what monthly rate. */
public class Assignment {
    private int id, tenantId, roomId;
    private String tenantName, roomNumber, roomType;
    private LocalDate moveInDate, moveOutDate;
    private BigDecimal monthlyRate;
    private boolean active;

    public int getId() { return id; }
    public void setId(int v) { this.id = v; }
    public int getTenantId() { return tenantId; }
    public void setTenantId(int v) { this.tenantId = v; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int v) { this.roomId = v; }
    public String getTenantName() { return tenantName; }
    public void setTenantName(String v) { this.tenantName = v; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String v) { this.roomNumber = v; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String v) { this.roomType = v; }
    public LocalDate getMoveInDate() { return moveInDate; }
    public void setMoveInDate(LocalDate v) { this.moveInDate = v; }
    public LocalDate getMoveOutDate() { return moveOutDate; }
    public void setMoveOutDate(LocalDate v) { this.moveOutDate = v; }
    public BigDecimal getMonthlyRate() { return monthlyRate; }
    public void setMonthlyRate(BigDecimal v) { this.monthlyRate = v; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; }
}
