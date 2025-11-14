package persistence;

import java.sql.*;

public class DatabaseManager {
    private Connection connection;

    public DatabaseManager() {
        try {
            // Use the new DBConnection class
            connection = DBConnection.getConnection();

            // Create tables if they don't exist
            createTables();

        } catch (IllegalStateException e) {
            System.err.println("Failed to establish database connection: " + e.getMessage());
            System.err.println("Please ensure:");
            System.err.println("1. MySQL server is running");
            System.err.println("2. Database 'hostel2' exists");
            System.err.println("3. Connection credentials are correct");
        } catch (SQLException e) {
            System.err.println("Database table creation error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Create students table with new schema including fee columns
        String createStudentsTable = """
                    CREATE TABLE IF NOT EXISTS students (
                        Name VARCHAR(50) NOT NULL,
                        Reg INT(10) PRIMARY KEY,
                        Gender VARCHAR(10) NOT NULL,
                        Mobile BIGINT NOT NULL,
                        Year INT(10) NOT NULL,
                        Dept VARCHAR(20) NOT NULL,
                        Hostel VARCHAR(10) NOT NULL,
                        Room INT(10) DEFAULT 0,
                        Guardian VARCHAR(50) NOT NULL,
                        Number BIGINT NOT NULL,
                        Present TINYINT(1) DEFAULT 1,
                        Password VARCHAR(50) DEFAULT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        totalFee DOUBLE DEFAULT 4100.0,
                        finalFee DOUBLE DEFAULT 4100.0,
                        daysOut INT DEFAULT 0,
                        attendanceCount INT DEFAULT 0,
                        totalDays INT DEFAULT 30,
                        messCutAmount DOUBLE DEFAULT 0.0,
                        consecutiveAbsentDays INT DEFAULT 0
                    )
                """;

        // Create rooms table
        String createRoomsTable = """
                    CREATE TABLE IF NOT EXISTS rooms (
                        room_no INT PRIMARY KEY,
                        capacity INT NOT NULL,
                        occupancy INT DEFAULT 0,
                        hostel ENUM('MH1', 'MH2', 'LH1', 'LH2') NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """;

        // Create room_occupants table (for tracking room assignments)
        String createRoomOccupantsTable = """
                    CREATE TABLE IF NOT EXISTS room_occupants (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        room_no INT NOT NULL,
                        register_no INT NOT NULL,
                        assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (room_no) REFERENCES rooms(room_no) ON DELETE CASCADE,
                        FOREIGN KEY (register_no) REFERENCES students(Reg) ON DELETE CASCADE,
                        UNIQUE KEY unique_assignment (room_no, register_no)
                    )
                """;

        // Create outpass table
        String createOutpassTable = """
                    CREATE TABLE IF NOT EXISTS outpass (
                        Student VARCHAR(50) NOT NULL,
                        Start DATE NOT NULL,
                        End DATE NOT NULL,
                        Reason VARCHAR(50) NOT NULL,
                        Status VARCHAR(20) DEFAULT 'PENDING'
                    )
                """; // Create attendance table
        String createAttendanceTable = """
                    CREATE TABLE IF NOT EXISTS attendance (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        register_no INT NOT NULL,
                        attendance_date DATE NOT NULL,
                        is_present BOOLEAN NOT NULL,
                        marked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (register_no) REFERENCES students(Reg) ON DELETE CASCADE,
                        UNIQUE KEY unique_attendance (register_no, attendance_date)
                    )
                """;

        // Execute table creation statements
        stmt.execute(createStudentsTable);
        stmt.execute(createRoomsTable);
        stmt.execute(createRoomOccupantsTable);
        stmt.execute(createOutpassTable);
        stmt.execute(createAttendanceTable);

        // Create a simple room allocation table to store up to 3 student names per
        // room.
        // This is used to display rooms 001-100 with Student1..Student3 and situation
        // (Full/Vacant).
        String createRoomAllocTable = """
                    CREATE TABLE IF NOT EXISTS room_allocations (
                        room_no INT PRIMARY KEY,
                        student1 VARCHAR(50),
                        student2 VARCHAR(50),
                        student3 VARCHAR(50),
                        situation VARCHAR(10) DEFAULT 'Vacant',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """;

        stmt.execute(createRoomAllocTable);

        // Check and add Password column if it doesn't exist
        ensurePasswordColumn();

        // Check and add fee columns if they don't exist
        ensureFeeColumns();

        // Initialize rooms 1..100 in room_allocations if not already present
        initializeRoomAllocations();

        // Initialize default passwords for existing students
        initializeStudentPasswords();

        // Initialize some default rooms if they don't exist
        initializeDefaultRooms();

        stmt.close();
    }

    private void initializeDefaultRooms() throws SQLException {
        // Check if rooms already exist
        String countQuery = "SELECT COUNT(*) FROM rooms";
        PreparedStatement stmt = connection.prepareStatement(countQuery);
        ResultSet rs = stmt.executeQuery();
        rs.next();
        int roomCount = rs.getInt(1);

        if (roomCount == 0) {
            // Insert default rooms for each hostel
            String insertRoom = "INSERT INTO rooms (room_no, capacity, hostel) VALUES (?, ?, ?)";
            PreparedStatement insertStmt = connection.prepareStatement(insertRoom);

            // MH1 rooms (101-110)
            for (int i = 101; i <= 110; i++) {
                insertStmt.setInt(1, i);
                insertStmt.setInt(2, 2); // 2-person capacity
                insertStmt.setString(3, "MH1");
                insertStmt.addBatch();
            }

            // MH2 rooms (201-210)
            for (int i = 201; i <= 210; i++) {
                insertStmt.setInt(1, i);
                insertStmt.setInt(2, 2);
                insertStmt.setString(3, "MH2");
                insertStmt.addBatch();
            }

            // LH1 rooms (301-310)
            for (int i = 301; i <= 310; i++) {
                insertStmt.setInt(1, i);
                insertStmt.setInt(2, 2);
                insertStmt.setString(3, "LH1");
                insertStmt.addBatch();
            }

            // LH2 rooms (401-410)
            for (int i = 401; i <= 410; i++) {
                insertStmt.setInt(1, i);
                insertStmt.setInt(2, 2);
                insertStmt.setString(3, "LH2");
                insertStmt.addBatch();
            }

            insertStmt.executeBatch();
            insertStmt.close();
        }

        rs.close();
        stmt.close();
    }

    private void initializeRoomAllocations() throws SQLException {
        // Insert room numbers 1..100 if they don't exist in room_allocations
        String countQuery = "SELECT COUNT(*) FROM room_allocations";
        try (PreparedStatement ps = connection.prepareStatement(countQuery);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            int cnt = rs.getInt(1);
            if (cnt == 0) {
                String insertSql = "INSERT INTO room_allocations (room_no, situation) VALUES (?, 'Vacant')";
                try (PreparedStatement ins = connection.prepareStatement(insertSql)) {
                    for (int i = 1; i <= 100; i++) {
                        ins.setInt(1, i);
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
            }
        }
    }

    private void ensurePasswordColumn() throws SQLException {
        // Check if Password column exists, add it if it doesn't
        try (Statement stmt = connection.createStatement()) {
            // Check if Password column exists
            ResultSet rs = stmt.executeQuery("DESCRIBE students");
            boolean passwordExists = false;
            while (rs.next()) {
                if ("Password".equals(rs.getString("Field"))) {
                    passwordExists = true;
                    break;
                }
            }
            rs.close();

            if (!passwordExists) {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN Password VARCHAR(50) DEFAULT NULL");
            }
        } catch (SQLException e) {
            System.err.println("Error checking/adding Password column: " + e.getMessage());
            throw e;
        }
    }

    private void ensureFeeColumns() throws SQLException {
        // Check and add fee columns if they don't exist
        try (Statement stmt = connection.createStatement()) {
            // Get existing columns
            ResultSet rs = stmt.executeQuery("DESCRIBE students");
            boolean totalFeeExists = false, finalFeeExists = false, daysOutExists = false;
            boolean attendanceCountExists = false, totalDaysExists = false;
            boolean messCutAmountExists = false, consecutiveAbsentDaysExists = false;

            while (rs.next()) {
                String fieldName = rs.getString("Field");
                switch (fieldName) {
                    case "totalFee" -> totalFeeExists = true;
                    case "finalFee" -> finalFeeExists = true;
                    case "daysOut" -> daysOutExists = true;
                    case "attendanceCount" -> attendanceCountExists = true;
                    case "totalDays" -> totalDaysExists = true;
                    case "messCutAmount" -> messCutAmountExists = true;
                    case "consecutiveAbsentDays" -> consecutiveAbsentDaysExists = true;
                }
            }
            rs.close();

            // Add missing columns
            if (!totalFeeExists) {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN totalFee DOUBLE DEFAULT 4100.0");
            }
            if (!finalFeeExists) {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN finalFee DOUBLE DEFAULT 4100.0");
            }
            if (!daysOutExists) {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN daysOut INT DEFAULT 0");
            }
            if (!attendanceCountExists) {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN attendanceCount INT DEFAULT 0");
            }
            if (!totalDaysExists) {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN totalDays INT DEFAULT 30");
            }
            if (!messCutAmountExists) {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN messCutAmount DOUBLE DEFAULT 0.0");
            }
            if (!consecutiveAbsentDaysExists) {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN consecutiveAbsentDays INT DEFAULT 0");
            }
        } catch (SQLException e) {
            System.err.println("Error checking/adding fee columns: " + e.getMessage());
            throw e;
        }
    }

    private void initializeStudentPasswords() throws SQLException {
        // Update students who don't have passwords set to use their register number as
        // password
        String updatePasswordsSql = "UPDATE students SET Password = CAST(Reg AS CHAR) WHERE Password IS NULL OR Password = ''";
        try (PreparedStatement ps = connection.prepareStatement(updatePasswordsSql)) {
            ps.executeUpdate();
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }

    // Test database connection
    public boolean testConnection() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}