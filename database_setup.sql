-- Hostel Management System Database Setup Script
-- Run this script in MySQL to create the database and tables

CREATE DATABASE IF NOT EXISTS hostel_management;
USE hostel_management;

-- Note: The DatabaseManager.java class will automatically create all necessary tables
-- This script is for manual setup if needed

-- Students table
CREATE TABLE IF NOT EXISTS students (
    register_no VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    password VARCHAR(50) NOT NULL,
    gender ENUM('Male', 'Female', 'Other') NOT NULL,
    mobile_number VARCHAR(15) NOT NULL,
    year VARCHAR(20) NOT NULL,
    department VARCHAR(50) NOT NULL,
    hostel ENUM('MH1', 'MH2', 'LH1', 'LH2') NOT NULL,
    room_no INT DEFAULT -1,
    days_out INT DEFAULT 0,
    guardian_name VARCHAR(100) NOT NULL,
    guardian_mobile VARCHAR(15) NOT NULL,
    total_fee DECIMAL(10,2) DEFAULT 4100.00,
    final_fee DECIMAL(10,2) DEFAULT 4100.00,
    attendance_count INT DEFAULT 0,
    total_days INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Rooms table
CREATE TABLE IF NOT EXISTS rooms (
    room_no INT PRIMARY KEY,
    capacity INT NOT NULL,
    occupancy INT DEFAULT 0,
    hostel ENUM('MH1', 'MH2', 'LH1', 'LH2') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Room occupants table (for tracking room assignments)
CREATE TABLE IF NOT EXISTS room_occupants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_no INT NOT NULL,
    register_no VARCHAR(20) NOT NULL,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_no) REFERENCES rooms(room_no) ON DELETE CASCADE,
    FOREIGN KEY (register_no) REFERENCES students(register_no) ON DELETE CASCADE,
    UNIQUE KEY unique_assignment (room_no, register_no)
);

-- Outpass table
CREATE TABLE IF NOT EXISTS outpass (
    outpass_id VARCHAR(50) PRIMARY KEY,
    register_no VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason TEXT NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (register_no) REFERENCES students(register_no) ON DELETE CASCADE
);

-- Attendance table
CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    register_no VARCHAR(20) NOT NULL,
    attendance_date DATE NOT NULL,
    is_present BOOLEAN NOT NULL,
    marked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (register_no) REFERENCES students(register_no) ON DELETE CASCADE,
    UNIQUE KEY unique_attendance (register_no, attendance_date)
);

-- Insert some default rooms if they don't exist
INSERT IGNORE INTO rooms (room_no, capacity, hostel) VALUES
-- MH1 rooms (101-110)
(101, 2, 'MH1'), (102, 2, 'MH1'), (103, 2, 'MH1'), (104, 2, 'MH1'), (105, 2, 'MH1'),
(106, 2, 'MH1'), (107, 2, 'MH1'), (108, 2, 'MH1'), (109, 2, 'MH1'), (110, 2, 'MH1'),

-- MH2 rooms (201-210)
(201, 2, 'MH2'), (202, 2, 'MH2'), (203, 2, 'MH2'), (204, 2, 'MH2'), (205, 2, 'MH2'),
(206, 2, 'MH2'), (207, 2, 'MH2'), (208, 2, 'MH2'), (209, 2, 'MH2'), (210, 2, 'MH2'),

-- LH1 rooms (301-310)
(301, 2, 'LH1'), (302, 2, 'LH1'), (303, 2, 'LH1'), (304, 2, 'LH1'), (305, 2, 'LH1'),
(306, 2, 'LH1'), (307, 2, 'LH1'), (308, 2, 'LH1'), (309, 2, 'LH1'), (310, 2, 'LH1'),

-- LH2 rooms (401-410)  
(401, 2, 'LH2'), (402, 2, 'LH2'), (403, 2, 'LH2'), (404, 2, 'LH2'), (405, 2, 'LH2'),
(406, 2, 'LH2'), (407, 2, 'LH2'), (408, 2, 'LH2'), (409, 2, 'LH2'), (410, 2, 'LH2');

-- Insert a test warden account (if table exists)
-- Note: Adjust table structure as needed for warden management
-- INSERT IGNORE INTO wardens (username, password, name) VALUES ('admin', 'admin123', 'System Administrator');

SELECT 'Database setup completed successfully!' as Status;