package com.studentms.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager.
 *
 * FIX 1: Added 'synchronized' to getInstance() to make it thread-safe.
 *         Without this, two threads could simultaneously pass the null-check
 *         and create two connections, breaking the Singleton guarantee.
 *
 * FIX 2: Added allowPublicKeyRetrieval=true to the URL so MySQL 8 caching_sha2_password
 *         authentication works without needing SSL certificates in development.
 */
public class DatabaseConnection {

    // FIX 2: Added allowPublicKeyRetrieval=true for MySQL 8 auth compatibility
    private static final String URL =
            "jdbc:mysql://localhost:3306/student_ms" +
            "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private static final String USER     = "root";
    private static final String PASSWORD = "21-222030409Comp306!";   // ← change to your MySQL password

    private static Connection instance;

    private DatabaseConnection() {}

    /**
     * Returns the single shared connection, creating it if necessary.
     * FIX 1: synchronized prevents race conditions in multi-threaded use.
     */
    public static synchronized Connection getInstance() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                instance = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connected to MySQL successfully.");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "MySQL JDBC driver not found. Ensure mysql-connector-java is on the classpath.", e);
            }
        }
        return instance;
    }

    public static void close() {
        try {
            if (instance != null && !instance.isClosed()) {
                instance.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
