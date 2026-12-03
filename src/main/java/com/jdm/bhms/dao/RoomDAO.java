package com.jdm.bhms.dao;

import com.jdm.bhms.db.Database;
import com.jdm.bhms.model.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {
    private static final String SELECT =
            "SELECT r.id, r.room_number, r.room_type, r.capacity, r.monthly_rate, r.description, " +
            "(SELECT COUNT(*) FROM assignments a WHERE a.room_id = r.id AND a.active = TRUE) AS occupants, " +
            "(SELECT COUNT(*) FROM reservations v WHERE v.room_id = r.id AND v.status IN ('PENDING','CONFIRMED')) AS reserved " +
            "FROM rooms r ORDER BY r.room_number";

    public List<Room> findAll() {
        List<Room> list = new ArrayList<>();
        try (Connection c = Database.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(SELECT)) {
            while (rs.next()) {
                Room r = new Room();
                r.setId(rs.getInt("id"));
                r.setRoomNumber(rs.getString("room_number"));
                r.setRoomType(rs.getString("room_type"));
                r.setCapacity(rs.getInt("capacity"));
                r.setMonthlyRate(rs.getBigDecimal("monthly_rate"));
                r.setDescription(rs.getString("description"));
                r.setOccupants(rs.getInt("occupants"));
                r.setReserved(rs.getInt("reserved"));
                list.add(r);
            }
        } catch (SQLException e) {
            throw Database.error(e);
        }
        return list;
    }

    /** Inserts (id == 0) or updates a room. Changing the rate does not change existing rental records. */
    public void save(Room r) {
        String sql = r.getId() == 0
                ? "INSERT INTO rooms (room_number, room_type, capacity, monthly_rate, description) VALUES (?,?,?,?,?)"
                : "UPDATE rooms SET room_number=?, room_type=?, capacity=?, monthly_rate=?, description=? WHERE id=?";
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getRoomNumber());
            ps.setString(2, r.getRoomType());
            ps.setInt(3, r.getCapacity());
            ps.setBigDecimal(4, r.getMonthlyRate());
            ps.setString(5, r.getDescription());
            if (r.getId() != 0) ps.setInt(6, r.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }

    public void delete(int id) {
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM rooms WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Database.error(e);
        }
    }
}
