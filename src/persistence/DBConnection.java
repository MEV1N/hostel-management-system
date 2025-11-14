package persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    // Allow configuration via environment variables; sensible defaults for XAMPP
    private static final String DB_HOST = System.getenv().getOrDefault("DB_HOST", "localhost");
    private static final String DB_PORT = System.getenv().getOrDefault("DB_PORT", "3306");
    private static final String DB_NAME = System.getenv().getOrDefault("DB_NAME", "hostel2");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("DB_PASS", "");
    private static final String URL = String.format("jdbc:mysql://%s:%s/%s", DB_HOST, DB_PORT, DB_NAME);

    public static Connection getConnection() {
        Properties props = new Properties();
        props.setProperty("user", USER);
        props.setProperty("password", PASS);
        props.setProperty("useSSL", "false");
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("serverTimezone", "UTC");
        props.setProperty("characterEncoding", "UTF-8");
        props.setProperty("useUnicode", "true");

        try {
            // Try to load the driver (optional with modern JDBC, but helpful for explicit
            // errors)
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                try {
                    Class.forName("com.mysql.jdbc.Driver");
                } catch (ClassNotFoundException ex2) {
                    System.err.println(
                            "MySQL JDBC driver not found on classpath. Ensure connector JAR is available at runtime.");
                    // Continue - DriverManager may still find a driver via ServiceLoader if present
                }
            }

            System.out.println("Attempting to connect with URL: " + URL + " user: " + USER);
            Connection conn = DriverManager.getConnection(URL, props);
            System.out.println("Database connected successfully");
            return conn;
        } catch (SQLException e) {
            System.err.println("DB Connection failed: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            // Throw an unchecked exception to avoid downstream NullPointerExceptions
            throw new IllegalStateException("Unable to establish DB connection", e);
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            throw new IllegalStateException("Unexpected error while getting DB connection", e);
        }
    }
}