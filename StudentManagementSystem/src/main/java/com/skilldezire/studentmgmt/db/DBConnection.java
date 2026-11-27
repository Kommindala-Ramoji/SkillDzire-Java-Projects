package com.skilldezire.studentmgmt.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages MySQL JDBC connections using configuration from {@code db.properties}
 * with safe fallback defaults when the properties file is absent or incomplete.
 */
public final class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/school?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final Properties CONFIG = loadProperties();

    private DBConnection() {
        // Utility class; prevent instantiation.
    }

    /**
     * Opens and returns a new {@link Connection} to the configured MySQL database.
     *
     * @return an active JDBC {@link Connection}
     * @throws SQLException if the driver is unavailable or the connection fails
     */
    public static Connection getConnection() throws SQLException {
        String driver = getProperty("db.driver", DEFAULT_DRIVER);
        String url = getProperty("db.url", DEFAULT_URL);
        String username = getProperty("db.username", DEFAULT_USERNAME);
        String password = CONFIG.getProperty("db.password", DEFAULT_PASSWORD);

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "MySQL JDBC driver not found on classpath (" + driver
                            + "). Include mysql-connector-j-8.0.33.jar when running.",
                    ex);
        }

        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Checks whether a connection to the configured database can be established.
     *
     * @return {@code true} if the database responds to a quick validity check
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(3);
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * Returns the configured JDBC URL (useful for diagnostics without exposing credentials).
     *
     * @return configured or fallback JDBC URL
     */
    public static String getConfiguredUrl() {
        return getProperty("db.url", DEFAULT_URL);
    }

    private static String getProperty(String key, String fallback) {
        String value = CONFIG.getProperty(key);
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }

    private static Properties loadProperties() {
        Properties props = new Properties();

        // 1. Attempt to load from classpath (standard Maven/runtime layout).
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
                return props;
            }
        } catch (IOException ignored) {
            // Fall through to filesystem lookup and defaults.
        }

        // 2. Fallback to standard project resource path when compiled directly via javac.
        Path[] candidatePaths = {
                Paths.get("src", "main", "resources", PROPERTIES_FILE),
                Paths.get(PROPERTIES_FILE)
        };
        for (Path path : candidatePaths) {
            if (Files.isRegularFile(path)) {
                try (InputStream in = Files.newInputStream(path)) {
                    props.load(in);
                    return props;
                } catch (IOException ignored) {
                    // Continue trying remaining paths or defaults.
                }
            }
        }

        return props;
    }
}
