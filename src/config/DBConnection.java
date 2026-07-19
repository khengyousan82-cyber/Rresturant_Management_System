package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Central MySQL connection factory. Configure with RMS_DB_* environment variables if needed. */
public final class DBConnection {
    private static final String HOST = value("RMS_DB_HOST", "localhost");
    private static final String PORT = value("RMS_DB_PORT", "3306");
    private static final String DATABASE = value("RMS_DB_NAME", "restaurant_management");
    private static final String USER = value("RMS_DB_USER", "root");
    private static final String PASSWORD = value("RMS_DB_PASSWORD", "");
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Bangkok";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J was not found. Add mysql-connector-j to the Java classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String value(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
