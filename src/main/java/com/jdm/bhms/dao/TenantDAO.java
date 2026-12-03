package com.jdm.bhms.dao;

import com.jdm.bhms.db.Database;
import com.jdm.bhms.model.Tenant;
import com.jdm.bhms.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TenantDAO {
    private static final String SELECT =
            "SELECT t.id, t.full_name, t.contact_number, t.address, t.emergency_contact, u.username, r.room_number " +
            "FROM tenants t " +
            "LEFT JOIN users u ON u.tenant_id = t.id " +
            "LEFT JOIN assignments a ON a.tenant_id = t.id AND a.active = TRUE " +
            "LEFT JOIN rooms r ON r.id = a.room_id ";

    public List<Tenant> findAll(String search) {
        String like = "%" + (search == null ? "" : search.trim()) + "%";
        return query(SELECT + "WHERE t.full_name LIKE ? OR t.contact_number LIKE ? OR u.username LIKE ? ORDER BY t.full_name",
                like, like, like);
    }

    /** Tenants that do not currently have a room. */
    public List<Tenant> findUnassigned() {
        return query(SELECT + "WHERE a.id IS NULL ORDER BY t.full_name");
    }

    private List<Tenant> query(String sql, Object... params) {
        List<Tenant> list = new ArrayList<>();
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tenant t = new Tenant();
                    t.setId(rs.getInt("id"));
                    t.setFullName(rs.getString("full_name"));
                    t.setContactNumber(rs.getString("contact_number"));
                    t.setAddress(rs.getString("address"));
                    t.setEmergencyContact(rs.getString("emergency_contact"));
                    t.setUsername(rs.getString("username"));
                    t.setRoomNumber(rs.getString("room_number"));
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
        return list;
    }

    /**
     * Inserts (id == 0) or updates a tenant together with their login account.
     * On update, a blank password keeps the current one.
     */
    public void save(Tenant t, String username, String password) {
        try (Connection c = Database.get()) {
            c.setAutoCommit(false);
            try {
                if (t.getId() == 0) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO tenants (full_name, contact_number, address, emergency_contact) VALUES (?,?,?,?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        fill(ps, t);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            t.setId(keys.getInt(1));
                        }
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO users (username, password_hash, full_name, role, tenant_id) VALUES (?,?,?,'TENANT',?)")) {
                        ps.setString(1, username);
                        ps.setString(2, PasswordUtil.hash(password));
                        ps.setString(3, t.getFullName());
                        ps.setInt(4, t.getId());
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE tenants SET full_name=?, contact_number=?, address=?, emergency_contact=? WHERE id=?")) {
                        fill(ps, t);
                        ps.setInt(5, t.getId());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement("UPDATE users SET full_name=? WHERE tenant_id=?")) {
                        ps.setString(1, t.getFullName());
                        ps.setInt(2, t.getId());
                        ps.executeUpdate();
                    }
                    if (password != null && !password.isBlank()) {
                        try (PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash=? WHERE tenant_id=?")) {
                            ps.setString(1, PasswordUtil.hash(password));
                            ps.setInt(2, t.getId());
                            ps.executeUpdate();
                        }
                    }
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

    private void fill(PreparedStatement ps, Tenant t) throws SQLException {
        ps.setString(1, t.getFullName());
        ps.setString(2, t.getContactNumber());
        ps.setString(3, t.getAddress());
        ps.setString(4, t.getEmergencyContact());
    }

    public void delete(int id) {
        try (Connection c = Database.get()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM assignments WHERE tenant_id = ? AND active = TRUE")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new IllegalArgumentException("This tenant still has a room. End the room assignment first.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM tenants WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }
}
