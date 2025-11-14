-- Fix outpass table schema
-- This script fixes the outpass table to ensure it has the correct columns

USE hostel2;

-- Drop the existing outpass table if it exists with wrong schema
DROP TABLE IF EXISTS outpass;

-- Create the correct outpass table
CREATE TABLE IF NOT EXISTS outpass (
    outpass_id VARCHAR(50) PRIMARY KEY,
    register_no INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason TEXT NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (register_no) REFERENCES students(Reg) ON DELETE CASCADE
);

-- Verify the table structure
DESCRIBE outpass;

-- Show that the table is empty and ready for use
SELECT COUNT(*) as outpass_count FROM outpass;