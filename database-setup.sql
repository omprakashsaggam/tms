-- MySQL Database Setup for Tenant Management System

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS tms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Use the database
USE tms;

-- Grant privileges to the user (optional, if using different user)
-- GRANT ALL PRIVILEGES ON tms.* TO 'root'@'localhost';
-- FLUSH PRIVILEGES;

-- Verify database creation
SELECT 'Database tms created successfully!' AS status;

