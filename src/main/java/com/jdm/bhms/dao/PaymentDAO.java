package com.jdm.bhms.dao;

import com.jdm.bhms.db.Database;
import com.jdm.bhms.model.BalanceRow;
import com.jdm.bhms.model.Payment;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    private static final String SELECT =
            "SELECT p.id, p.tenant_id, p.assignment_id, p.amount, p.billing_month, p.method, p.paid_on, p.recorded_by, " +
            "t.full_name, r.room_number " +
            "FROM payments p JOIN tenants t ON t.id = p.tenant_id " +
            "JOIN assignments a ON a.id = p.assignment_id JOIN rooms r ON r.id = a.room_id ";

    /** Rent still unpaid for one rental record in one billing month. */
    public BigDecimal remaining(int assignmentId, YearMonth month) {
        String sql = "SELECT a.monthly_rate - COALESCE((SELECT SUM(p.amount) FROM payments p " +
                "WHERE p.assignment_id = a.id AND p.billing_month = ?), 0) " +
                "FROM assignments a WHERE a.id = ? AND a.active = TRUE";
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, month.toString());
            ps.setInt(2, assignmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Rental record not found or already ended.");
                return rs.getBigDecimal(1).max(BigDecimal.ZERO);
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    /** Records a payment. Used by staff/admin (Record Payment) and tenants (Pay Rent). */
    public void record(int assignmentId, BigDecimal amount, YearMonth month, String method,
                       LocalDate paidOn, String recordedBy) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (method == null || method.isBlank()) throw new IllegalArgumentException("Choose a payment method.");
        if (paidOn == null) throw new IllegalArgumentException("Choose the payment date.");
        BigDecimal remaining = remaining(assignmentId, month);
        if (remaining.signum() == 0) {
            throw new IllegalArgumentException("That month is already fully paid.");
        }
        if (amount.compareTo(remaining) > 0) {
            throw new IllegalArgumentException("Amount is more than the remaining balance (" + remaining.toPlainString() + ").");
        }
        String sql = "INSERT INTO payments (tenant_id, assignment_id, amount, billing_month, method, paid_on, recorded_by) " +
                "SELECT tenant_id, id, ?, ?, ?, ?, ? FROM assignments WHERE id = ?";
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setString(2, month.toString());
            ps.setString(3, method);
            ps.setDate(4, Date.valueOf(paidOn));
            ps.setString(5, recordedBy);
            ps.setInt(6, assignmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    /** Due vs paid for every active rental record in the given month. */
    public List<BalanceRow> balances(YearMonth month) {
        String sql = "SELECT a.id AS assignment_id, t.id AS tenant_id, t.full_name, r.room_number, " +
                "a.monthly_rate AS due, COALESCE(SUM(p.amount), 0) AS paid " +
                "FROM assignments a JOIN tenants t ON t.id = a.tenant_id JOIN rooms r ON r.id = a.room_id " +
                "LEFT JOIN payments p ON p.assignment_id = a.id AND p.billing_month = ? " +
                "WHERE a.active = TRUE AND a.move_in_date <= ? " +
                "GROUP BY a.id, t.id, t.full_name, r.room_number, a.monthly_rate " +
                "ORDER BY r.room_number, t.full_name";
        List<BalanceRow> rows = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, month.toString());
            ps.setDate(2, Date.valueOf(month.atEndOfMonth()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new BalanceRow(rs.getInt("assignment_id"), rs.getInt("tenant_id"),
                            rs.getString("full_name"), rs.getString("room_number"),
                            rs.getBigDecimal("due"), rs.getBigDecimal("paid"), month));
                }
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
        return rows;
    }

    public List<Payment> recent(int limit) {
        return query(SELECT + "ORDER BY p.id DESC LIMIT ?", limit);
    }

    public List<Payment> findByTenant(int tenantId) {
        return query(SELECT + "WHERE p.tenant_id = ? ORDER BY p.id DESC", tenantId);
    }

    private List<Payment> query(String sql, Object param) {
        List<Payment> list = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getInt("id"));
                    p.setTenantId(rs.getInt("tenant_id"));
                    p.setAssignmentId(rs.getInt("assignment_id"));
                    p.setTenantName(rs.getString("full_name"));
                    p.setRoomNumber(rs.getString("room_number"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    p.setBillingMonth(rs.getString("billing_month"));
                    p.setMethod(rs.getString("method"));
                    p.setPaidOn(rs.getDate("paid_on").toLocalDate());
                    p.setRecordedBy(rs.getString("recorded_by"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
        return list;
    }
}
