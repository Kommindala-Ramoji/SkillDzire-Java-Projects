package com.skilldezire.feedback.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the MySQL {@code feedback_db} database.
 * <p>
 * Connection properties are resolved from environment variables
 * ({@code FEEDBACK_DB_URL}, {@code FEEDBACK_DB_USER}, {@code FEEDBACK_DB_PASSWORD})
 * with sensible local defaults for development.
 * </p>
 */
public final class DBConnection {

    private static final String ENV_DB_URL = "FEEDBACK_DB_URL";
    private static final String ENV_DB_USER = "FEEDBACK_DB_USER";
    private static final String ENV_DB_PASSWORD = "FEEDBACK_DB_PASSWORD";

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/feedback_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(MYSQL_DRIVER);
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("MySQL JDBC driver not found on classpath: " + MYSQL_DRIVER, ex);
        }
    }

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private DBConnection() {
    }

    /**
     * Opens and returns a new JDBC {@link Connection} to the configured MySQL database.
     *
     * @return an active {@link Connection} instance
     * @throws SQLException if establishing the database connection fails
     */
    public static Connection getConnection() throws SQLException {
        String url = resolveSetting(ENV_DB_URL, DEFAULT_URL);
        String user = resolveSetting(ENV_DB_USER, DEFAULT_USER);
        String password = resolveSetting(ENV_DB_PASSWORD, DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Resolves a configuration value from the process environment, falling back to a default
     * when the variable is unset or blank.
     *
     * @param envKey       the environment variable name
     * @param defaultValue the fallback value
     * @return the resolved configuration string
     */
    private static String resolveSetting(String envKey, String defaultValue) {
        String value = System.getenv(envKey);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }
}
