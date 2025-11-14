-- SQL script to fix the hostel2 database table structure
-- Run this in your MySQL database to fix the Number column issue

USE hostel2;

-- Check current table structure
DESCRIBE students;

-- Fix the Number column to be BIGINT
ALTER TABLE students MODIFY COLUMN Number BIGINT NOT NULL;

-- Also ensure Mobile column is BIGINT (in case it's not)
ALTER TABLE students MODIFY COLUMN Mobile BIGINT NOT NULL;

-- Verify the changes
DESCRIBE students;