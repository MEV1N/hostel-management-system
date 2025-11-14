-- Run these commands in MySQL Command Line Client or MySQL Workbench
-- to set up the hostel management database

CREATE DATABASE IF NOT EXISTS hostel_management;
USE hostel_management;

-- The application will automatically create the tables
-- You can verify the setup by running these queries after the app runs:

-- Check if tables are created
SHOW TABLES;

-- Check students table structure
DESCRIBE students;