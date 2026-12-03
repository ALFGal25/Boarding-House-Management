package com.jdm.bhms.dao;

import com.jdm.bhms.db.Database;
import com.jdm.bhms.model.Assignment;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AssignmentDAO {
    private static final String SELECT =
            "SELECT a.id, a.tenant_id, a.room_id, a.move_in_date, a.move_out_date, a.monthly_rate, a.active, " +
            "t.full_name, r.room_number, r.room_type " +
            "FROM assignments a JOIN tenants t ON t.id = a.tenant_id JOIN rooms r ON r.id = a.room_id ";

    public List<Assignment> findActive() {
        return query(SELECT + "WHERE a.active = TRUE ORDER BY r.room_number, t.full_name");
    }

    public Optional<Assignment> findActiveByTenant(int tenantId) {
        return query(SELECT + "WHERE a.active = TRUE AND a.tenant_id = ?", tenantId).stream().findFirst();
    }

    private List<Assignment> query(String sql, Object... params) {
        List<Assignment> list = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Assignment a = new Assignment();
                    a.setId(rs.getInt("id"));
                    a.setTenantId(rs.getInt("tenant_id"));
                    a.setRoomId(rs.getInt("room_id"));
                    a.setTenantName(rs.getString("full_name"));
                    a.setRoomNumber(rs.getString("room_number"));
                    a.setRoomType(rs.getString("room_type"));
                    a.setMoveInDate(rs.getDate("move_in_date").toLocalDate());
                    Date out = rs.getDate("move_out_date");
                    a.setMoveOutDate(out == null ? null : out.toLocalDate());
                    a.setMonthlyRate(rs.getBigDecimal("monthly_rate"));
                    a.setActive(rs.getBoolean("active"));
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
        return list;
    }

    /** Creates the tenant's rental record and, in effect, updates the room's occupancy. */
    public void assign(int tenantId, int roomId, LocalDate moveIn) {
        try (Connection c = Database.get()) {
            c.setAutoCommit(false);
            try {
                if (count(c, "SELECT COUNT(*) FROM assignments WHERE tenant_id = ? AND active = TRUE", tenantId) > 0) {
                    throw new IllegalArgumentException("This tenant already has a room.");
                }
                int capacity;
                BigDecimal rate;
                try (PreparedStatement ps = c.prepareStatement("SELECT capacity, monthly_rate FROM rooms WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, roomId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Room not found.");
                        capacity = rs.getInt("capacity");
                        rate = rs.getBigDecimal("monthly_rate");
                    }
                }
                if (count(c, "SELECT COUNT(*) FROM assignments WHERE room_id = ? AND active = TRUE", roomId) >= capacity) {
                    throw new IllegalArgumentException("This room is already full.");
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO assignments (tenant_id, room_id, move_in_date, monthly_rate) VALUES (?,?,?,?)")) {
                    ps.setInt(1, tenantId);
                    ps.setInt(2, roomId);
                    ps.setDate(3, Date.valueOf(moveIn));
                    ps.setBigDecimal(4, rate);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    /** Move-out: the room is freed and the tenant can be assigned again. */
    public void end(int assignmentId, LocalDate moveOut) {
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(
                "UPDATE assignments SET active = FALSE, move_out_date = ? WHERE id = ?")) {
            ps.setDate(1, Date.valueOf(moveOut));
            ps.setInt(2, assignmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    private int count(Connection c, String sql, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
