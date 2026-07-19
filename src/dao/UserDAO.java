package dao;

import config.DBConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import model.User;

/**
 * Persistent account CRUD backed by the users table.
 */
public final class UserDAO {
    private UserDAO() { }

    public static boolean register(User user) {
        String sql = "INSERT INTO users (full_name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getName()); statement.setString(2, user.getEmail().trim().toLowerCase()); statement.setString(3, user.getPassword()); statement.setString(4, user.getRole());
            if (statement.executeUpdate() != 1) return false;
            try (ResultSet keys = statement.getGeneratedKeys()) { if (keys.next() && "0".equals(user.getRole())) CustomerDAO.createForUser(connection, keys.getLong(1)); }
            return true;
        } catch (SQLIntegrityConstraintViolationException e) { return false;
        } catch (SQLException e) { throw databaseError(e); }
    }

    public static User authenticate(String email, String password) {
        String sql = "SELECT user_id, full_name, email, role FROM users WHERE email = ? AND password_hash IN (?, ?) AND is_active = TRUE";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim().toLowerCase()); statement.setString(2, password); statement.setString(3, hash(password));
            try (ResultSet rs = statement.executeQuery()) { return rs.next() ? new User(rs.getLong("user_id"), rs.getString("full_name"), rs.getString("email"), "", rs.getString("role")) : null; }
        } catch (SQLException e) { throw databaseError(e); }
    }

    public static User findById(long id) { return find("SELECT user_id, full_name, email, role FROM users WHERE user_id = ?", id); }
    public static boolean update(User user) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement("UPDATE users SET full_name=?, email=?, role=? WHERE user_id=?")) {
            s.setString(1, user.getName()); s.setString(2, user.getEmail().trim().toLowerCase()); s.setString(3, user.getRole()); s.setLong(4, user.getId()); return s.executeUpdate() == 1;
        } catch (SQLException e) { throw databaseError(e); }
    }
    public static boolean delete(long id) { try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement("DELETE FROM users WHERE user_id=?")) { s.setLong(1, id); return s.executeUpdate() == 1; } catch (SQLException e) { throw databaseError(e); } }
    private static User find(String sql, long id) { try (Connection c = DBConnection.getConnection(); PreparedStatement s = c.prepareStatement(sql)) { s.setLong(1, id); try (ResultSet rs=s.executeQuery()) { return rs.next()?new User(rs.getLong(1),rs.getString(2),rs.getString(3),"",rs.getString(4)):null; } } catch (SQLException e) { throw databaseError(e); } }
    static IllegalStateException databaseError(SQLException e) { return new IllegalStateException("Database operation failed: " + e.getMessage(), e); }
    private static String hash(String password) { try { byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8)); StringBuilder out = new StringBuilder(); for (byte b : bytes) out.append(String.format("%02x", b)); return out.toString(); } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); } }
}
