package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** CRUD for staff accounts stored in the users table. */
public final class StaffDAO {
    private StaffDAO() { }

    public static List<Staff> findAll() {
        String sql = "SELECT user_id, full_name, email, role, is_active FROM users WHERE role NOT IN ('0', 'Customer') ORDER BY full_name";
        List<Staff> staff = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rows = statement.executeQuery()) {
            while (rows.next()) staff.add(new Staff(rows.getLong(1), rows.getString(2), rows.getString(3), rows.getString(4), rows.getBoolean(5)));
            return staff;
        } catch (SQLException exception) { throw UserDAO.databaseError(exception); }
    }

    public static long create(String name, String email, String password, String role, boolean active) {
        String sql = "INSERT INTO users(full_name, email, password_hash, role, is_active) VALUES(?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name); statement.setString(2, email.trim().toLowerCase()); statement.setString(3, password); statement.setString(4, role); statement.setBoolean(5, active); statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) { return keys.next() ? keys.getLong(1) : 0; }
        } catch (SQLException exception) { throw UserDAO.databaseError(exception); }
    }

    public static boolean update(long id, String name, String email, String password, String role, boolean active) {
        String sql = password.isBlank()
                ? "UPDATE users SET full_name=?, email=?, role=?, is_active=? WHERE user_id=?"
                : "UPDATE users SET full_name=?, email=?, password_hash=?, role=?, is_active=? WHERE user_id=?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name); statement.setString(2, email.trim().toLowerCase());
            if (password.isBlank()) { statement.setString(3, role); statement.setBoolean(4, active); statement.setLong(5, id); }
            else { statement.setString(3, password); statement.setString(4, role); statement.setBoolean(5, active); statement.setLong(6, id); }
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) { throw UserDAO.databaseError(exception); }
    }

    public static boolean delete(long id) {
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE user_id=?")) {
            statement.setLong(1, id); return statement.executeUpdate() == 1;
        } catch (SQLException exception) { throw UserDAO.databaseError(exception); }
    }

    public static final class Staff {
        private final long id; private final String name; private final String email; private final String role; private final boolean active;
        Staff(long id, String name, String email, String role, boolean active) { this.id=id; this.name=name; this.email=email; this.role=role; this.active=active; }
        public long getId() { return id; } public String getName() { return name; } public String getEmail() { return email; } public String getRole() { return role; } public boolean isActive() { return active; }
    }
}
