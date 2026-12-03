package com.jdm.bhms.db;

import com.jdm.bhms.util.PasswordUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Properties;

/** Connection factory + first-run setup (creates tables and demo data). */
public final class Database {
    private static String url, user, password;

    private Database() {}

    public static void init() {
        Properties p = new Properties();
        try (InputStream in = Database.class.getResourceAsStream("/db.properties")) {
            if (in == null) throw new IOException("db.properties not found");
            p.load(in);
        } catch (IOException e) {
            throw new DataAccessException("Cannot read db.properties: " + e.getMessage(), e);
        }
        url = p.getProperty("db.url");
        user = p.getProperty("db.user", "root");
        password = p.getProperty("db.password", "");
        createTables();
        seed();
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Turns low-level SQL errors into messages the UI can show. */
    public static RuntimeException error(SQLException e) {
        String state = e.getSQLState();
        if (state != null && state.startsWith("23")) {
            return new IllegalArgumentException("That record already exists or is still being used by other records.");
        }
        return new DataAccessException("Database error: " + e.getMessage(), e);
    }

    private static void createTables() {
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql");
             Connection c = get(); Statement st = c.createStatement()) {
            if (in == null) throw new IOException("schema.sql not found");
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            StringBuilder cleaned = new StringBuilder();
            for (String line : script.split("\\R")) {
                if (!line.trim().startsWith("--")) cleaned.append(line).append('\n');
            }
            for (String sql : cleaned.toString().split(";")) {
                if (!sql.isBlank()) st.execute(sql);
            }
        } catch (SQLException | IOException e) {
            throw new DataAccessException("Could not set up the database: " + e.getMessage(), e);
        }
    }

    private static void seed() {
        try (Connection c = get()) {
            if (count(c, "users") == 0) {
                insertUser(c, "admin", "admin123", "System Administrator", "ADMIN");
                insertUser(c, "staff", "staff123", "Front Desk Staff", "STAFF");
            }
            if (count(c, "rooms") == 0) {
                insertRoom(c, "101", "Single", 1, "3500.00", "Own bed, private study table");
                insertRoom(c, "102", "Double", 2, "2500.00", "Two beds, shared cabinet");
                insertRoom(c, "103", "Double", 2, "2500.00", "Two beds, near the common area");
                insertRoom(c, "201", "Quad", 4, "1800.00", "Four beds, spacious, good ventilation");
                insertRoom(c, "202", "Quad", 4, "1800.00", "Four beds, with balcony");
                insertRoom(c, "203", "Bed Spacer", 6, "1200.00", "Budget option, shared bathroom");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not seed demo data: " + e.getMessage(), e);
        }
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void insertUser(Connection c, String username, String pw, String name, String role) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO users (username, password_hash, full_name, role) VALUES (?,?,?,?)")) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(pw));
            ps.setString(3, name);
            ps.setString(4, role);
            ps.executeUpdate();
        }
    }

    private static void insertRoom(Connection c, String no, String type, int cap, String rate, String desc) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO rooms (room_number, room_type, capacity, monthly_rate, description) VALUES (?,?,?,?,?)")) {
            ps.setString(1, no);
            ps.setString(2, type);
            ps.setInt(3, cap);
            ps.setBigDecimal(4, new java.math.BigDecimal(rate));
            ps.setString(5, desc);
            ps.executeUpdate();
        }
    }
}
