package com.jdm.bhms.dao;

import com.jdm.bhms.db.Database;
import com.jdm.bhms.model.*;
import com.jdm.bhms.util.PasswordUtil;

import java.sql.*;
import java.util.Optional;

public class UserDAO {

    /** Returns the matching user (Administrator, Staff or TenantAccount) or empty if credentials are wrong. */
    public Optional<User> authenticate(String username, String password) {
        String sql = "SELECT id, username, password_hash, full_name, role, tenant_id FROM users WHERE username = ?";
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return Optional.empty();
                }
                return Optional.of(build(rs));
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    private User build(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String username = rs.getString("username");
        String name = rs.getString("full_name");
        return switch (Role.valueOf(rs.getString("role"))) {
            case ADMIN -> new Administrator(id, username, name);
            case STAFF -> new Staff(id, username, name);
            case TENANT -> new TenantAccount(id, username, name, rs.getInt("tenant_id"));
        };
    }
}
