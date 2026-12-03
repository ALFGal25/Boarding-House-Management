package com.jdm.bhms.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment {
    private int id, tenantId, assignmentId;
    private String tenantName, roomNumber, billingMonth, method, recordedBy;
    private BigDecimal amount;
    private LocalDate paidOn;

    public int getId() { return id; }
    public void setId(int v) { this.id = v; }
    public int getTenantId() { return tenantId; }
    public void setTenantId(int v) { this.tenantId = v; }
    public int getAssignmentId() { return assignmentId; }
    public void setAssignmentId(int v) { this.assignmentId = v; }
    public String getTenantName() { return tenantName; }
    public void setTenantName(String v) { this.tenantName = v; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String v) { this.roomNumber = v; }
    public String getBillingMonth() { return billingMonth; }
    public void setBillingMonth(String v) { this.billingMonth = v; }
    public String getMethod() { return method; }
    public void setMethod(String v) { this.method = v; }
    public String getRecordedBy() { return recordedBy; }
    public void setRecordedBy(String v) { this.recordedBy = v; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal v) { this.amount = v; }
    public LocalDate getPaidOn() { return paidOn; }
    public void setPaidOn(LocalDate v) { this.paidOn = v; }
}
