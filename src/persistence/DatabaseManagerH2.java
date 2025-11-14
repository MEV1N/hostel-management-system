package persistence;

import java.sql.*;

public class DatabaseManagerH2 {
    private static final String DB_URL = "jdbc:h2:./data/hostel_management;AUTO_SERVER=TRUE";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    private Connection connection;

    public DatabaseManagerH2() {
        try {
            // Load H2 JDBC driver
            Class.forName("org.h2.Driver");

            // Establish connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("H2 Database connected successfully!");

            // Create tables if they don't exist
            createTables();

        } catch (ClassNotFoundException e) {
            System.err.println("H2 JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Create students table (H2 compatible)
        String createStudentsTable = """
                    CREATE TABLE IF NOT EXISTS students (
                        register_no VARCHAR(20) PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        password VARCHAR(50) NOT NULL,
                        gender VARCHAR(20) NOT NULL CHECK (gender IN ('Male', 'Female', 'Other')),
                        mobile_number VARCHAR(15) NOT NULL,
                        year VARCHAR(20) NOT NULL,
                        department VARCHAR(50) NOT NULL,
                        hostel VARCHAR(10) NOT NULL CHECK (hostel IN ('MH1', 'MH2', 'LH1', 'LH2')),
                        room_no INT DEFAULT -1,
                        days_out INT DEFAULT 0,
                        guardian_name VARCHAR(100) NOT NULL,
                        guardian_mobile VARCHAR(15) NOT NULL,
                        total_fee DECIMAL(10,2) DEFAULT 4100.00,
                        final_fee DECIMAL(10,2) DEFAULT 4100.00,
                        attendance_count INT DEFAULT 0,
                        total_days INT DEFAULT 0,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """;

        stmt.executeUpdate(createStudentsTable);

        // Create rooms table
        String createRoomsTable = """
                    CREATE TABLE IF NOT EXISTS rooms (
                        room_no INT PRIMARY KEY,
                        capacity INT NOT NULL,
                        occupancy INT DEFAULT 0,
                        hostel VARCHAR(10) NOT NULL CHECK (hostel IN ('MH1', 'MH2', 'LH1', 'LH2')),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """;

        stmt.executeUpdate(createRoomsTable);

        // Create outpasses table
        String createOutpassesTable = """
                    CREATE TABLE IF NOT EXISTS outpasses (
                        id IDENTITY PRIMARY KEY,
                        register_no VARCHAR(20) NOT NULL,
                        reason VARCHAR(500) NOT NULL,
                        destination VARCHAR(200) NOT NULL,
                        from_date DATE NOT NULL,
                        to_date DATE NOT NULL,
                        status VARCHAR(20) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
                        request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        approved_by VARCHAR(100),
                        approved_date TIMESTAMP,
                        FOREIGN KEY (register_no) REFERENCES students(register_no) ON DELETE CASCADE
                    )
                """;

        stmt.executeUpdate(createOutpassesTable);

        // Create attendance table
        String createAttendanceTable = """
                    CREATE TABLE IF NOT EXISTS attendance (
                        id IDENTITY PRIMARY KEY,
                        register_no VARCHAR(20) NOT NULL,
                        date DATE NOT NULL,
                        status VARCHAR(20) DEFAULT 'PRESENT' CHECK (status IN ('PRESENT', 'ABSENT')),
                        marked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (register_no) REFERENCES students(register_no) ON DELETE CASCADE,
                        UNIQUE(register_no, date)
                    )
                """;

        stmt.executeUpdate(createAttendanceTable);

        System.out.println("Database tables created successfully!");
        stmt.close();
    }

    public Connection getConnection() {
        return connection;
    }

    public boolean testConnection() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}