package com.jdm.bhms.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/** One tenant's rent status for one billing month (used by monitoring, dashboard and reports). */
public class BalanceRow {
    private final int assignmentId, tenantId;
    private final String tenantName, roomNumber;
    private final BigDecimal due, paid;
    private final String status;

    public BalanceRow(int assignmentId, int tenantId, String tenantName, String roomNumber,
                      BigDecimal due, BigDecimal paid, YearMonth month) {
        this.assignmentId = assignmentId;
        this.tenantId = tenantId;
        this.tenantName = tenantName;
        this.roomNumber = roomNumber;
        this.due = due;
        this.paid = paid;
        BigDecimal balance = getBalance();
        if (balance.signum() <= 0) status = "Paid";
        else if (month.isBefore(YearMonth.now())) status = "Overdue";
        else if (paid.signum() > 0) status = "Partial";
        else status = "Unpaid";
    }

    public int getAssignmentId() { return assignmentId; }
    public int getTenantId() { return tenantId; }
    public String getTenantName() { return tenantName; }
    public String getRoomNumber() { return roomNumber; }
    public BigDecimal getDue() { return due; }
    public BigDecimal getPaid() { return paid; }
    public BigDecimal getBalance() { return due.subtract(paid).max(BigDecimal.ZERO); }
    public String getStatus() { return status; }
}
