package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads the product categories managed in phpMyAdmin. */
public final class CategoryDAO {
    private CategoryDAO() { }

    public static List<Category> findActive() {
        String sql = "SELECT category_id, name FROM categories WHERE is_active = TRUE ORDER BY name";
        List<Category> result = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet rows = statement.executeQuery()) {
            while (rows.next()) result.add(new Category(rows.getLong("category_id"), rows.getString("name")));
            return result;
        } catch (SQLException exception) { throw UserDAO.databaseError(exception); }
    }

    public static final class Category {
        private final long id;
        private final String name;
        public Category(long id, String name) { this.id = id; this.name = name; }
        public long getId() { return id; }
        public String getName() { return name; }
        @Override public String toString() { return name; }
    }
}
