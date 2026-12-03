package com.jdm.bhms.dao;

import com.jdm.bhms.db.Database;
import com.jdm.bhms.model.Reservation;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    /** A customer reserves a room slot. Staff confirm or cancel it later. */
    public void create(String name, String contact, int roomId, LocalDate moveIn) {
        String check = "SELECT r.capacity " +
                "- (SELECT COUNT(*) FROM assignments a WHERE a.room_id = r.id AND a.active = TRUE) " +
                "- (SELECT COUNT(*) FROM reservations v WHERE v.room_id = r.id AND v.status IN ('PENDING','CONFIRMED')) " +
                "FROM rooms r WHERE r.id = ?";
        try (Connection c = Database.get()) {
            try (PreparedStatement ps = c.prepareStatement(check)) {
                ps.setInt(1, roomId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) <= 0) {
                        throw new IllegalArgumentException("Sorry, this room no longer has a free slot.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO reservations (customer_name, contact_number, room_id, move_in_date) VALUES (?,?,?,?)")) {
                ps.setString(1, name);
                ps.setString(2, contact);
                ps.setInt(3, roomId);
                ps.setDate(4, Date.valueOf(moveIn));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    public List<Reservation> findAll() {
        String sql = "SELECT v.id, v.customer_name, v.contact_number, v.room_id, v.move_in_date, v.status, v.created_at, r.room_number " +
                "FROM reservations v JOIN rooms r ON r.id = v.room_id ORDER BY v.id DESC";
        List<Reservation> list = new ArrayList<>();
        try (Connection c = Database.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Reservation v = new Reservation();
                v.setId(rs.getInt("id"));
                v.setCustomerName(rs.getString("customer_name"));
                v.setContactNumber(rs.getString("contact_number"));
                v.setRoomId(rs.getInt("room_id"));
                v.setRoomNumber(rs.getString("room_number"));
                v.setMoveInDate(rs.getDate("move_in_date").toLocalDate());
                v.setStatus(rs.getString("status"));
                Timestamp created = rs.getTimestamp("created_at");
                v.setCreatedAt(created == null ? null : created.toLocalDateTime());
                list.add(v);
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
        return list;
    }

    public void updateStatus(int id, String status) {
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(
                "UPDATE reservations SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }
}
