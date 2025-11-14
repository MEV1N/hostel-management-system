package persistence;

import models.*;
import models.RoomAllocation;
import java.sql.*;
import java.util.*;
import java.time.LocalDate;

public class DataManager {
    private DatabaseManager dbManager;
    private Connection connection;

    public DataManager() {
        try {
            dbManager = new DatabaseManager();
            connection = dbManager.getConnection();

            if (connection == null) {
                System.err.println("Failed to connect to database!");
            }
        } catch (Exception e) {
            System.err.println("Error initializing DataManager: " + e.getMessage());
            // Fallback: try direct connection
            try {
                connection = DBConnection.getConnection();
            } catch (Exception ex) {
                System.err.println("Failed to establish fallback database connection: " + ex.getMessage());
            }
        }
    }

    // Method to check and ensure valid connection
    private boolean ensureConnection() {
        try {
            if (connection == null || connection.isClosed()) {

                try {
                    dbManager = new DatabaseManager();
                    connection = dbManager.getConnection();
                } catch (Exception e) {

                    connection = DBConnection.getConnection();
                }
            }
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            System.err.println("Error checking connection: " + e.getMessage());
            return false;
        }
    }

    // Student Management
    public void addStudent(Student student) {
        // Direct database connection approach (similar to old Swing code)
        String getName = student.getName();
        int getReg = student.getReg();
        String getGen = student.getGender();
        long getMobile = student.getMobile();
        int getYear = student.getYear();
        String getDept = student.getDept();
        String getHostel = student.getHostel();
        int getRoom = student.getRoom();
        String getGname = student.getGuardian();
        long getGmob = student.getNumber();
        boolean isPresent = student.isPresent();

        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Direct connection to hostel2 database
            java.sql.Connection con = java.sql.DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/hostel2", "root", "");

            // Ensure Password column exists (add if missing)
            try {
                Statement alterStmt = con.createStatement();

                // Check if Password column exists
                java.sql.ResultSet rsCheck = alterStmt.executeQuery("DESCRIBE students");
                boolean passwordExists = false;
                while (rsCheck.next()) {
                    if ("Password".equals(rsCheck.getString("Field"))) {
                        passwordExists = true;
                        break;
                    }
                }
                rsCheck.close();

                if (!passwordExists) {
                    alterStmt.executeUpdate("ALTER TABLE students ADD COLUMN Password VARCHAR(50) DEFAULT NULL");
                }

            } catch (Exception e) {
                System.err.println("Error checking/adding Password column: " + e.getMessage());
            }

            // Ensure Number column is BIGINT (fix existing table if needed)
            try {
                Statement alterStmt = con.createStatement();

                // First check current column type
                java.sql.ResultSet rs = alterStmt.executeQuery("DESCRIBE students");
                while (rs.next()) {
                    String columnName = rs.getString("Field");
                    String columnType = rs.getString("Type");
                    if ("Number".equals(columnName)) {
                        if (!columnType.toLowerCase().contains("bigint")) {
                            alterStmt.executeUpdate("ALTER TABLE students MODIFY COLUMN Number BIGINT NOT NULL");
                        }
                        break;
                    }
                }
                rs.close();

            } catch (Exception e) {
                System.err.println("Error checking/updating Number column: " + e.getMessage());
            }

            // SQL INSERT statement for new schema (including password)
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO `students`(`Name`, `Reg`, `Gender`, `Mobile`, `Year`, `Dept`, `Hostel`, `Room`, `Guardian`, `Number`, `Present`, `Password`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)");

            // Set parameters using the extracted values
            ps.setString(1, getName);
            ps.setInt(2, getReg);
            ps.setString(3, getGen);
            ps.setLong(4, getMobile);
            ps.setInt(5, getYear);
            ps.setString(6, getDept);
            ps.setString(7, getHostel);
            ps.setInt(8, getRoom);
            ps.setString(9, getGname);
            ps.setLong(10, getGmob);
            ps.setBoolean(11, isPresent);
            ps.setString(12, String.valueOf(getReg)); // Set password as register number

            // Execute the insert
            ps.executeUpdate();

            // Close connections
            ps.close();
            con.close();

        } catch (Exception e) {
            System.err.println("Exception in addStudent - " + e.toString());
            throw new RuntimeException("Failed to add student: " + e.getMessage());
        }
    }

    public Student getStudent(String registerNo) {
        String sql = "SELECT * FROM students WHERE Reg = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            try {
                int reg = Integer.parseInt(registerNo);
                pstmt.setInt(1, reg);
            } catch (NumberFormatException e) {
                return null; // Invalid register number format
            }
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createStudentFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving student: " + e.getMessage());
        }
        return null;
    }

    public List<Student> getAllStudents() {
        if (!ensureConnection()) {
            System.err.println("Cannot retrieve students - database connection failed!");
            return new ArrayList<>();
        }

        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY Name";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(createStudentFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all students: " + e.getMessage());
        }
        return students;
    }

    public List<Student> getStudentsByRoom(int roomNo) {
        if (!ensureConnection()) {
            System.err.println("Cannot retrieve students - database connection failed!");
            return new ArrayList<>();
        }

        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE Room = ? ORDER BY Name";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, roomNo);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                students.add(createStudentFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving students by room: " + e.getMessage());
        }
        return students;
    }

    public void updateStudent(Student student) {
        String sql = """
                    UPDATE students SET Name=?, Gender=?, Mobile=?, Year=?, Dept=?, Hostel=?, Room=?, Guardian=?, Number=?, Present=?, Password=?,
                    totalFee=?, finalFee=?, daysOut=?, attendanceCount=?, totalDays=?, messCutAmount=?, consecutiveAbsentDays=?
                    WHERE Reg=?
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getGender());
            pstmt.setLong(3, student.getMobile());
            pstmt.setInt(4, student.getYear());
            pstmt.setString(5, student.getDept());
            pstmt.setString(6, student.getHostel());
            pstmt.setInt(7, student.getRoom());
            pstmt.setString(8, student.getGuardian());
            pstmt.setLong(9, student.getNumber());
            pstmt.setBoolean(10, student.isPresent());
            pstmt.setString(11, student.getPassword());
            pstmt.setDouble(12, student.getTotalFee());
            pstmt.setDouble(13, student.getFinalFee());
            pstmt.setInt(14, student.getDaysOut());
            pstmt.setInt(15, student.getAttendanceCount());
            pstmt.setInt(16, student.getTotalDays());
            pstmt.setDouble(17, student.getMessCutAmount());
            pstmt.setInt(18, student.getConsecutiveAbsentDays());
            pstmt.setInt(19, student.getReg());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
        }
    }

    // Delete student from database by registration number
    public void deleteStudent(int regNumber) {
        String sql = "DELETE FROM students WHERE Reg = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, regNumber);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {

            } else {

            }

        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
        }
    }

    private Student createStudentFromResultSet(ResultSet rs) throws SQLException {
        // Create student using new schema
        Student student = new Student();

        // Set fields according to new database schema
        student.setName(rs.getString("Name"));
        student.setReg(rs.getInt("Reg"));
        student.setGender(rs.getString("Gender"));
        student.setMobile(rs.getLong("Mobile"));
        student.setYear(rs.getInt("Year"));
        student.setDept(rs.getString("Dept"));
        student.setHostel(rs.getString("Hostel"));
        student.setRoom(rs.getInt("Room"));
        student.setGuardian(rs.getString("Guardian"));
        student.setNumber(rs.getLong("Number"));
        student.setPresent(rs.getBoolean("Present"));

        // Set password from database (defaults to register number)
        String password = rs.getString("Password");
        if (password == null || password.isEmpty()) {
            password = String.valueOf(rs.getInt("Reg")); // Default to register number if null
        }
        student.setPassword(password);

        // Set fee-related fields with safe column checks
        try {
            student.setTotalFee(rs.getDouble("totalFee"));
            student.setFinalFee(rs.getDouble("finalFee"));
            student.setDaysOut(rs.getInt("daysOut"));
            student.setAttendanceCount(rs.getInt("attendanceCount"));
            student.setTotalDays(rs.getInt("totalDays"));
            student.setMessCutAmount(rs.getDouble("messCutAmount"));
            student.setConsecutiveAbsentDays(rs.getInt("consecutiveAbsentDays"));
        } catch (SQLException e) {
            // Fee columns might not exist in older database schemas
            // Set default values for fee calculations
            student.setTotalFee(4100.0);
            student.setFinalFee(4100.0);
            student.setDaysOut(0);
            student.setAttendanceCount(0);
            student.setTotalDays(30);
            student.setMessCutAmount(0.0);
            student.setConsecutiveAbsentDays(0);
        }

        return student;
    }

    // Room Management
    public void addRoom(Room room) {
        String sql = "INSERT INTO room_allocations (room_no, situation) VALUES (?, 'Vacant') ON DUPLICATE KEY UPDATE situation = 'Vacant'";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, room.getRoomNo());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error adding room: " + e.getMessage());
        }
    }

    public Room getRoom(int roomNo) {
        String sql = "SELECT * FROM room_allocations WHERE room_no = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, roomNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Count actual occupancy from student assignments
                int occupancy = 0;
                if (rs.getString("student1") != null && !rs.getString("student1").isBlank())
                    occupancy++;
                if (rs.getString("student2") != null && !rs.getString("student2").isBlank())
                    occupancy++;
                if (rs.getString("student3") != null && !rs.getString("student3").isBlank())
                    occupancy++;

                // Default capacity is 3 based on room_allocations structure
                int capacity = 3;

                // Determine hostel based on room number
                String hostel = roomNo <= 50 ? "A" : "B";

                return new Room(roomNo, capacity, occupancy, hostel);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving room: " + e.getMessage());
        }
        return null;
    }

    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM room_allocations ORDER BY room_no";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int roomNo = rs.getInt("room_no");

                // Count actual occupancy from student assignments
                int occupancy = 0;
                if (rs.getString("student1") != null && !rs.getString("student1").isBlank())
                    occupancy++;
                if (rs.getString("student2") != null && !rs.getString("student2").isBlank())
                    occupancy++;
                if (rs.getString("student3") != null && !rs.getString("student3").isBlank())
                    occupancy++;

                // Default capacity is 3 based on room_allocations structure
                int capacity = 3;

                // Determine hostel based on room number
                String hostel = roomNo <= 50 ? "A" : "B";

                rooms.add(new Room(roomNo, capacity, occupancy, hostel));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all rooms: " + e.getMessage());
        }
        return rooms;
    }

    public void updateRoom(Room room) {
        // Update room situation based on occupancy in room_allocations table
        String situation = room.getOccupancy() >= 3 ? "Full" : "Vacant";
        String sql = "UPDATE room_allocations SET situation=? WHERE room_no=?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, situation);
            pstmt.setInt(2, room.getRoomNo());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating room: " + e.getMessage());
        }
    }

    // Update room occupancy based on actual student allocations in room_allocations
    // table
    public void refreshRoomOccupancy() {
        if (!ensureConnection()) {
            System.err.println("No database connection available for room occupancy refresh");
            return;
        }

        // Update situation based on student assignments in room_allocations
        String sql = """
                UPDATE room_allocations SET situation =
                CASE
                    WHEN (student1 IS NOT NULL AND student1 != '')
                         AND (student2 IS NOT NULL AND student2 != '')
                         AND (student3 IS NOT NULL AND student3 != '')
                    THEN 'Full'
                    ELSE 'Vacant'
                END
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            int rowsUpdated = pstmt.executeUpdate();
            System.out.println("Updated situation for " + rowsUpdated
                    + " rooms based on actual student allocations in room_allocations");
        } catch (SQLException e) {
            System.err.println("Error refreshing room occupancy: " + e.getMessage());
        }
    }

    // Get real-time room occupancy count for a specific room
    public int getRealRoomOccupancy(int roomNo) {
        if (!ensureConnection()) {
            System.err.println("No database connection available");
            return 0;
        }

        String sql = "SELECT student1, student2, student3 FROM room_allocations WHERE room_no = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, roomNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int occupancy = 0;
                if (rs.getString("student1") != null && !rs.getString("student1").isBlank())
                    occupancy++;
                if (rs.getString("student2") != null && !rs.getString("student2").isBlank())
                    occupancy++;
                if (rs.getString("student3") != null && !rs.getString("student3").isBlank())
                    occupancy++;
                return occupancy;
            }
        } catch (SQLException e) {
            System.err.println("Error getting real room occupancy: " + e.getMessage());
        }
        return 0;
    }

    // Outpass Management
    public void addOutpass(Outpass outpass) {
        String sql = """
                    INSERT INTO outpass (Student, Start, End, Reason, Status)
                    VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, outpass.getAdmissionNo());
            pstmt.setDate(2, java.sql.Date.valueOf(outpass.getStartDate()));
            pstmt.setDate(3, java.sql.Date.valueOf(outpass.getEndDate()));
            pstmt.setString(4, outpass.getReason());
            pstmt.setString(5, outpass.getStatus().name());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error adding outpass: " + e.getMessage());
        }
    }

    public Outpass getOutpass(String student, String startDate, String endDate) {
        String sql = "SELECT * FROM outpass WHERE Student = ? AND Start = ? AND End = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, student);
            pstmt.setString(2, startDate);
            pstmt.setString(3, endDate);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createOutpassFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving outpass: " + e.getMessage());
        }
        return null;
    }

    public List<Outpass> getStudentOutpasses(String studentId) {
        List<Outpass> outpasses = new ArrayList<>();
        String sql = "SELECT * FROM outpass WHERE Student = ? ORDER BY Start DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                outpasses.add(createOutpassFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving student outpasses: " + e.getMessage());
        }
        return outpasses;
    }

    public List<Outpass> getPendingOutpasses() {
        List<Outpass> outpasses = new ArrayList<>();
        String sql = "SELECT * FROM outpass WHERE Status = 'PENDING' ORDER BY Start";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                outpasses.add(createOutpassFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving pending outpasses: " + e.getMessage());
        }
        return outpasses;
    }

    public List<Outpass> getAllOutpasses() {
        List<Outpass> outpasses = new ArrayList<>();
        String sql = "SELECT * FROM outpass ORDER BY Start DESC";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                outpasses.add(createOutpassFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all outpasses: " + e.getMessage());
        }
        return outpasses;
    }

    public void updateOutpass(Outpass outpass) {
        String sql = "UPDATE outpass SET Start=?, End=?, Reason=?, Status=? WHERE Student=? AND Start=? AND End=?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(outpass.getStartDate()));
            pstmt.setDate(2, java.sql.Date.valueOf(outpass.getEndDate()));
            pstmt.setString(3, outpass.getReason());
            pstmt.setString(4, outpass.getStatus().name());
            pstmt.setString(5, outpass.getAdmissionNo());
            pstmt.setDate(6, java.sql.Date.valueOf(outpass.getStartDate()));
            pstmt.setDate(7, java.sql.Date.valueOf(outpass.getEndDate()));

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating outpass: " + e.getMessage());
        }
    }

    private Outpass createOutpassFromResultSet(ResultSet rs) throws SQLException {
        return new Outpass(
                null, // No outpass_id in user's table structure
                rs.getString("Student"), // Direct string student ID
                rs.getDate("Start").toLocalDate(),
                rs.getDate("End").toLocalDate(),
                rs.getString("Reason"),
                Outpass.Status.valueOf(rs.getString("Status")));
    }

    // Attendance Management
    public void addAttendance(Attendance attendance) {
        String sql = """
                    INSERT INTO attendance (register_no, attendance_date, is_present)
                    VALUES (?, ?, ?)
                    ON DUPLICATE KEY UPDATE is_present = VALUES(is_present), marked_at = CURRENT_TIMESTAMP
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, attendance.getAdmissionNo());
            pstmt.setDate(2, java.sql.Date.valueOf(attendance.getDate()));
            pstmt.setBoolean(3, attendance.isPresent());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error adding attendance: " + e.getMessage());
        }
    }

    public List<Attendance> getStudentAttendance(String registerNo) {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE register_no = ? ORDER BY attendance_date DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, registerNo);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                attendanceList.add(createAttendanceFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving student attendance: " + e.getMessage());
        }
        return attendanceList;
    }

    // Method to get current attendance status for a student (today's attendance)
    public boolean isStudentPresentToday(String registerNo) {
        String sql = "SELECT is_present FROM attendance WHERE register_no = ? AND attendance_date = CURDATE() ORDER BY attendance_date DESC LIMIT 1";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            // Convert string register number to integer
            try {
                int regNo = Integer.parseInt(registerNo);
                pstmt.setInt(1, regNo);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return rs.getBoolean("is_present");
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid register number format: " + registerNo);
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Error checking student presence: " + e.getMessage());
        }

        // If no attendance record for today, check student's general Present status
        // from students table
        return getStudentPresentStatus(registerNo);
    }

    // Method to get student's general Present status from students table
    private boolean getStudentPresentStatus(String registerNo) {
        String sql = "SELECT Present FROM students WHERE Reg = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            try {
                int regNo = Integer.parseInt(registerNo);
                pstmt.setInt(1, regNo);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return rs.getBoolean("Present");
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid register number format: " + registerNo);
            }
        } catch (SQLException e) {
            System.err.println("Error getting student present status: " + e.getMessage());
        }

        return false; // Default to not present if unable to retrieve
    }

    // Method to update student Present status
    public void updateStudentPresence(int regNo, boolean isPresent) {
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Direct connection to hostel2 database
            java.sql.Connection con = java.sql.DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/hostel2", "root", "");

            // SQL UPDATE statement
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE students SET Present = ? WHERE Reg = ?");

            ps.setBoolean(1, isPresent);
            ps.setInt(2, regNo);

            ps.executeUpdate();

            // Close connections
            ps.close();
            con.close();

        } catch (Exception e) {
            System.err.println("Exception in updateStudentPresence - " + e.toString());
            throw new RuntimeException("Failed to update student presence: " + e.getMessage());
        }
    }

    // Method to update student password
    public void updateStudentPassword(int regNo, String newPassword) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            java.sql.Connection con = java.sql.DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/hostel2", "root", "");

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE students SET Password = ? WHERE Reg = ?");

            ps.setString(1, newPassword);
            ps.setInt(2, regNo);

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {

            }

            ps.close();
            con.close();
        } catch (Exception e) {
            System.err.println("Exception in updateStudentPassword - " + e.toString());
            throw new RuntimeException("Failed to update student password: " + e.getMessage());
        }
    }

    // Update student attendance with consecutive day tracking
    public void updateStudentAttendanceWithTracking(int regNo, boolean isPresent) {
        if (!ensureConnection()) {
            System.err.println("No database connection available");
            return;
        }

        String sql = """
                UPDATE students SET Present=?, consecutiveAbsentDays=?, finalFee=?, messCutAmount=?
                WHERE Reg=?
                """;

        try {
            // First get current student data
            Student student = getStudent(String.valueOf(regNo));
            if (student == null) {
                System.err.println("Student not found with registration number: " + regNo);
                return;
            }

            // Update attendance tracking
            if (isPresent) {
                student.markPresentWithTracking();
            } else {
                student.markAbsentWithTracking();
            }

            // Update database
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setBoolean(1, isPresent);
                pstmt.setInt(2, student.getConsecutiveAbsentDays());
                pstmt.setDouble(3, student.getFinalFee());
                pstmt.setDouble(4, student.getMessCutAmount());
                pstmt.setInt(5, regNo);

                pstmt.executeUpdate();

                // Also update the full student record to persist all fee changes
                updateStudent(student);
            }

        } catch (SQLException e) {
            System.err.println("Error updating student attendance: " + e.getMessage());
        }
    }

    // Update only fee-related fields for a student
    public void updateStudentFees(Student student) {
        if (!ensureConnection()) {
            System.err.println("No database connection available");
            return;
        }

        String sql = """
                UPDATE students SET totalFee=?, finalFee=?, daysOut=?, attendanceCount=?,
                totalDays=?, messCutAmount=?, consecutiveAbsentDays=?
                WHERE Reg=?
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, student.getTotalFee());
            pstmt.setDouble(2, student.getFinalFee());
            pstmt.setInt(3, student.getDaysOut());
            pstmt.setInt(4, student.getAttendanceCount());
            pstmt.setInt(5, student.getTotalDays());
            pstmt.setDouble(6, student.getMessCutAmount());
            pstmt.setInt(7, student.getConsecutiveAbsentDays());
            pstmt.setInt(8, student.getReg());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating student fees: " + e.getMessage());
        }
    }

    // Record attendance for a specific date
    public void recordAttendance(int regNo, java.time.LocalDate date, boolean isPresent) {
        if (!ensureConnection()) {
            System.err.println("No database connection available");
            return;
        }

        String sql = """
                INSERT INTO attendance (register_no, attendance_date, is_present, marked_at)
                VALUES (?, ?, ?, NOW())
                ON DUPLICATE KEY UPDATE
                is_present = VALUES(is_present), marked_at = NOW()
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, regNo);
            pstmt.setDate(2, java.sql.Date.valueOf(date));
            pstmt.setBoolean(3, isPresent);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error recording attendance: " + e.getMessage());
        }
    }

    // Get attendance status for a specific date and student
    public Boolean getAttendanceForDate(int regNo, java.time.LocalDate date) {
        if (!ensureConnection()) {
            System.err.println("No database connection available");
            return null;
        }

        String sql = "SELECT is_present FROM attendance WHERE register_no = ? AND attendance_date = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, regNo);
            pstmt.setDate(2, java.sql.Date.valueOf(date));

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("is_present");
            }
            return null; // No attendance record found for this date

        } catch (SQLException e) {
            System.err.println("Error getting attendance for date: " + e.getMessage());
            return null;
        }
    }

    // Record attendance using student name as foreign key
    public void recordAttendanceByName(String studentName, int regNo, java.time.LocalDate date, boolean isPresent) {
        if (!ensureConnection()) {
            System.err.println("No database connection available");
            return;
        }

        String sql = """
                INSERT INTO attendance (register_no, attendance_date, is_present, marked_at, student_name)
                VALUES (?, ?, ?, NOW(), ?)
                ON DUPLICATE KEY UPDATE
                is_present = VALUES(is_present), marked_at = NOW(), student_name = VALUES(student_name)
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, regNo);
            pstmt.setDate(2, java.sql.Date.valueOf(date));
            pstmt.setBoolean(3, isPresent);
            pstmt.setString(4, studentName);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            // If student_name column doesn't exist, fall back to original method
            if (e.getMessage().contains("student_name")) {
                recordAttendance(regNo, date, isPresent);
            } else {
                System.err.println("Error recording attendance by name: " + e.getMessage());
            }
        }
    }

    // Get all attendance records for a specific date with student details
    public List<java.util.Map<String, Object>> getAttendanceForDate(java.time.LocalDate date) {
        List<java.util.Map<String, Object>> attendanceList = new ArrayList<>();

        if (!ensureConnection()) {
            System.err.println("No database connection available");
            return attendanceList;
        }

        String sql = """
                SELECT s.Name, s.Reg, s.Room, s.Hostel, s.Dept,
                       COALESCE(a.is_present, s.Present) as attendance_status,
                       a.marked_at
                FROM students s
                LEFT JOIN attendance a ON s.Reg = a.register_no AND a.attendance_date = ?
                ORDER BY s.Room, s.Name
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(date));

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                java.util.Map<String, Object> record = new java.util.HashMap<>();
                record.put("name", rs.getString("Name"));
                record.put("regNo", rs.getInt("Reg"));
                record.put("room", rs.getInt("Room"));
                record.put("hostel", rs.getString("Hostel"));
                record.put("dept", rs.getString("Dept"));
                record.put("isPresent", rs.getBoolean("attendance_status"));
                record.put("markedAt", rs.getTimestamp("marked_at"));
                attendanceList.add(record);
            }

        } catch (SQLException e) {
            System.err.println("Error getting attendance for date: " + e.getMessage());
        }

        return attendanceList;
    }

    // Initialize default attendance (Present) for all students on a specific date
    public void initializeDefaultAttendance(java.time.LocalDate date) {
        if (!ensureConnection()) {
            System.err.println("No database connection available for attendance initialization");
            return;
        }

        // Check if attendance table exists
        try {
            Statement checkStmt = connection.createStatement();
            checkStmt.executeQuery("SELECT 1 FROM attendance LIMIT 1");
            checkStmt.close();
        } catch (SQLException e) {
            System.err.println(
                    "Warning: Attendance table not accessible, skipping default initialization: " + e.getMessage());
            return;
        }

        String sql = """
                INSERT INTO attendance (register_no, attendance_date, is_present, marked_at, student_name)
                SELECT s.Reg, ?, true, NOW(), s.Name
                FROM students s
                WHERE NOT EXISTS (
                    SELECT 1 FROM attendance a
                    WHERE a.register_no = s.Reg AND a.attendance_date = ?
                )
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(date));
            pstmt.setDate(2, java.sql.Date.valueOf(date));

            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println(
                        "Initialized default attendance (Present) for " + rowsInserted + " students on " + date);
            }

        } catch (SQLException e) {
            // If student_name column doesn't exist, try without it
            if (e.getMessage().contains("student_name")) {
                String fallbackSql = """
                        INSERT INTO attendance (register_no, attendance_date, is_present, marked_at)
                        SELECT s.Reg, ?, true, NOW()
                        FROM students s
                        WHERE NOT EXISTS (
                            SELECT 1 FROM attendance a
                            WHERE a.register_no = s.Reg AND a.attendance_date = ?
                        )
                        """;

                try (PreparedStatement fallbackStmt = connection.prepareStatement(fallbackSql)) {
                    fallbackStmt.setDate(1, java.sql.Date.valueOf(date));
                    fallbackStmt.setDate(2, java.sql.Date.valueOf(date));

                    int rowsInserted = fallbackStmt.executeUpdate();
                    if (rowsInserted > 0) {
                        System.out.println("Initialized default attendance (Present) for " + rowsInserted
                                + " students on " + date);
                    }
                } catch (SQLException ex) {
                    System.err.println("Error initializing default attendance: " + ex.getMessage());
                }
            } else {
                System.err.println("Error initializing default attendance: " + e.getMessage());
            }
        }
    }

    // Room allocation table operations (room_allocations)
    public List<RoomAllocation> getAllRoomAllocations() {
        List<RoomAllocation> list = new ArrayList<>();
        String sql = "SELECT * FROM room_allocations ORDER BY room_no";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int roomNo = rs.getInt("room_no");
                String s1 = rs.getString("student1");
                String s2 = rs.getString("student2");
                String s3 = rs.getString("student3");
                String situation = rs.getString("situation");
                if (situation == null) {
                    int count = 0;
                    if (s1 != null && !s1.isBlank())
                        count++;
                    if (s2 != null && !s2.isBlank())
                        count++;
                    if (s3 != null && !s3.isBlank())
                        count++;
                    situation = (count >= 3) ? "Full" : "Vacant";
                }
                list.add(new RoomAllocation(roomNo, s1, s2, s3, situation));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving room allocations: " + e.getMessage());
        }
        return list;
    }

    public RoomAllocation getRoomAllocation(int roomNo) {
        String sql = "SELECT * FROM room_allocations WHERE room_no = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, roomNo);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new RoomAllocation(roomNo, rs.getString("student1"), rs.getString("student2"),
                        rs.getString("student3"), rs.getString("situation"));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving room allocation: " + e.getMessage());
        }
        return null;
    }

    // Helper method to check if a student name already exists in a room
    private boolean isStudentAlreadyInRoom(int roomNo, String studentName) {
        if (!ensureConnection()) {
            return false;
        }

        String sql = "SELECT student1, student2, student3 FROM room_allocations WHERE room_no = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, roomNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String s1 = rs.getString("student1");
                String s2 = rs.getString("student2");
                String s3 = rs.getString("student3");

                return (s1 != null && s1.equals(studentName)) ||
                        (s2 != null && s2.equals(studentName)) ||
                        (s3 != null && s3.equals(studentName));
            }
        } catch (SQLException e) {
            System.err.println("Error checking for duplicate student in room: " + e.getMessage());
        }
        return false;
    }

    // Helper method to check if a student is already allocated to any room
    public boolean isStudentAllocatedToAnyRoom(String studentName) {
        if (!ensureConnection()) {
            return false;
        }

        String sql = """
                SELECT room_no FROM room_allocations
                WHERE student1 = ? OR student2 = ? OR student3 = ?
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, studentName);
            pstmt.setString(2, studentName);
            pstmt.setString(3, studentName);
            ResultSet rs = pstmt.executeQuery();

            return rs.next(); // Returns true if student is found in any room
        } catch (SQLException e) {
            System.err.println("Error checking if student is allocated to any room: " + e.getMessage());
        }
        return false;
    }

    // Helper method to get the room number where a student is currently allocated
    public int getStudentCurrentRoom(String studentName) {
        if (!ensureConnection()) {
            return -1;
        }

        String sql = """
                SELECT room_no FROM room_allocations
                WHERE student1 = ? OR student2 = ? OR student3 = ?
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, studentName);
            pstmt.setString(2, studentName);
            pstmt.setString(3, studentName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("room_no");
            }
        } catch (SQLException e) {
            System.err.println("Error getting student's current room: " + e.getMessage());
        }
        return -1; // Return -1 if not found or error
    }

    // Validation method to ensure room allocation integrity
    public boolean validateRoomAllocationIntegrity() {
        if (!ensureConnection()) {
            return false;
        }

        String sql = "SELECT room_no, student1, student2, student3 FROM room_allocations";
        boolean isValid = true;

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int roomNo = rs.getInt("room_no");
                String s1 = rs.getString("student1");
                String s2 = rs.getString("student2");
                String s3 = rs.getString("student3");

                // Check for duplicates within the same room
                if (s1 != null && !s1.isBlank()) {
                    if ((s2 != null && s1.equals(s2)) || (s3 != null && s1.equals(s3))) {
                        System.err.println("Duplicate student found in room " + roomNo + ": " + s1);
                        isValid = false;
                    }
                }
                if (s2 != null && !s2.isBlank() && s3 != null && s2.equals(s3)) {
                    System.err.println("Duplicate student found in room " + roomNo + ": " + s2);
                    isValid = false;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error validating room allocation integrity: " + e.getMessage());
            return false;
        }

        if (isValid) {
            System.out.println("Room allocation integrity check passed - no duplicate names found in any room.");
        }
        return isValid;
    }

    public void allocateStudentToRoom(int roomNo, int studentReg) {
        if (!ensureConnection())
            return;
        try {
            connection.setAutoCommit(false);

            // Fetch student name
            String nameSql = "SELECT Name FROM students WHERE Reg = ?";
            String studentName = null;
            try (PreparedStatement ps = connection.prepareStatement(nameSql)) {
                ps.setInt(1, studentReg);
                ResultSet rs = ps.executeQuery();
                if (rs.next())
                    studentName = rs.getString("Name");
            }

            if (studentName == null)
                throw new SQLException("Student not found for Reg: " + studentReg);

            // Check if student is already allocated to any room
            if (isStudentAllocatedToAnyRoom(studentName)) {
                throw new SQLException(
                        "Student '" + studentName + "' is already allocated to another room. Please deallocate first.");
            }

            // Fetch current occupants
            String sel = "SELECT student1, student2, student3 FROM room_allocations WHERE room_no = ? FOR UPDATE";
            try (PreparedStatement ps = connection.prepareStatement(sel)) {
                ps.setInt(1, roomNo);
                ResultSet rs = ps.executeQuery();
                if (!rs.next())
                    throw new SQLException("Room not found: " + roomNo);

                String s1 = rs.getString("student1");
                String s2 = rs.getString("student2");
                String s3 = rs.getString("student3");

                // Check for duplicate names - a student cannot be assigned to the same room
                // multiple times
                if ((s1 != null && s1.equals(studentName)) ||
                        (s2 != null && s2.equals(studentName)) ||
                        (s3 != null && s3.equals(studentName))) {
                    throw new SQLException("Student '" + studentName + "' is already allocated to room " + roomNo);
                }

                String updateSql = null;
                if (s1 == null || s1.isBlank()) {
                    updateSql = "UPDATE room_allocations SET student1 = ? WHERE room_no = ?";
                } else if (s2 == null || s2.isBlank()) {
                    updateSql = "UPDATE room_allocations SET student2 = ? WHERE room_no = ?";
                } else if (s3 == null || s3.isBlank()) {
                    updateSql = "UPDATE room_allocations SET student3 = ? WHERE room_no = ?";
                } else {
                    throw new SQLException("Room is already full");
                }

                try (PreparedStatement ups = connection.prepareStatement(updateSql)) {
                    ups.setString(1, studentName);
                    ups.setInt(2, roomNo);
                    ups.executeUpdate();
                }

                // Update situation
                String countSql = "SELECT student1, student2, student3 FROM room_allocations WHERE room_no = ?";
                int filled = 0;
                try (PreparedStatement cps = connection.prepareStatement(countSql)) {
                    cps.setInt(1, roomNo);
                    ResultSet crs = cps.executeQuery();
                    if (crs.next()) {
                        if (crs.getString("student1") != null && !crs.getString("student1").isBlank())
                            filled++;
                        if (crs.getString("student2") != null && !crs.getString("student2").isBlank())
                            filled++;
                        if (crs.getString("student3") != null && !crs.getString("student3").isBlank())
                            filled++;
                    }
                }

                String sit = (filled >= 3) ? "Full" : "Vacant";
                try (PreparedStatement upsit = connection
                        .prepareStatement("UPDATE room_allocations SET situation = ? WHERE room_no = ?")) {
                    upsit.setString(1, sit);
                    upsit.setInt(2, roomNo);
                    upsit.executeUpdate();
                }

                // Update student's Room field
                try (PreparedStatement psu = connection
                        .prepareStatement("UPDATE students SET Room = ? WHERE Reg = ?")) {
                    psu.setInt(1, roomNo);
                    psu.setInt(2, studentReg);
                    psu.executeUpdate();
                }

                connection.commit();
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                /* ignore */ }
            System.err.println("Error allocating student to room: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                /* ignore */ }
        }
    }

    public void removeStudentFromRoom(int roomNo, int studentReg) {
        if (!ensureConnection())
            return;
        try {
            connection.setAutoCommit(false);

            // Get student name
            String studentName = null;
            try (PreparedStatement ps = connection.prepareStatement("SELECT Name FROM students WHERE Reg = ?")) {
                ps.setInt(1, studentReg);
                ResultSet rs = ps.executeQuery();
                if (rs.next())
                    studentName = rs.getString(1);
            }
            if (studentName == null)
                throw new SQLException("Student not found: " + studentReg);

            // Clear matching student name from columns
            String upd = "UPDATE room_allocations SET student1 = NULL WHERE room_no = ? AND student1 = ?";
            try (PreparedStatement p1 = connection.prepareStatement(upd)) {
                p1.setInt(1, roomNo);
                p1.setString(2, studentName);
                p1.executeUpdate();
            }
            upd = "UPDATE room_allocations SET student2 = NULL WHERE room_no = ? AND student2 = ?";
            try (PreparedStatement p2 = connection.prepareStatement(upd)) {
                p2.setInt(1, roomNo);
                p2.setString(2, studentName);
                p2.executeUpdate();
            }
            upd = "UPDATE room_allocations SET student3 = NULL WHERE room_no = ? AND student3 = ?";
            try (PreparedStatement p3 = connection.prepareStatement(upd)) {
                p3.setInt(1, roomNo);
                p3.setString(2, studentName);
                p3.executeUpdate();
            }

            // Recompute situation
            int filled = 0;
            try (PreparedStatement cps = connection
                    .prepareStatement("SELECT student1, student2, student3 FROM room_allocations WHERE room_no = ?")) {
                cps.setInt(1, roomNo);
                ResultSet crs = cps.executeQuery();
                if (crs.next()) {
                    if (crs.getString("student1") != null && !crs.getString("student1").isBlank())
                        filled++;
                    if (crs.getString("student2") != null && !crs.getString("student2").isBlank())
                        filled++;
                    if (crs.getString("student3") != null && !crs.getString("student3").isBlank())
                        filled++;
                }
            }
            String sit = (filled >= 3) ? "Full" : "Vacant";
            try (PreparedStatement upsit = connection
                    .prepareStatement("UPDATE room_allocations SET situation = ? WHERE room_no = ?")) {
                upsit.setString(1, sit);
                upsit.setInt(2, roomNo);
                upsit.executeUpdate();
            }

            // Update student's Room field to 0
            try (PreparedStatement psu = connection.prepareStatement("UPDATE students SET Room = 0 WHERE Reg = ?")) {
                psu.setInt(1, studentReg);
                psu.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                /* ignore */ }
            System.err.println("Error removing student from room: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                /* ignore */ }
        }
    }

    public List<Attendance> getAttendanceByDate(LocalDate date) {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE attendance_date = ? ORDER BY register_no";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                attendanceList.add(createAttendanceFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving attendance by date: " + e.getMessage());
        }
        return attendanceList;
    }

    private Attendance createAttendanceFromResultSet(ResultSet rs) throws SQLException {
        return new Attendance(
                rs.getString("register_no"),
                rs.getDate("attendance_date").toLocalDate(),
                rs.getBoolean("is_present"));
    }

    // Utility Methods
    public void saveData() {
        // No-op for database implementation - data is saved immediately

    }

    public void closeConnection() {
        if (dbManager != null) {
            dbManager.closeConnection();
        }
    }

    public boolean testConnection() {
        return dbManager != null && dbManager.testConnection();
    }
}