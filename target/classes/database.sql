-- ============================================
-- OCEAN VIEW RESORT - DATABASE SETUP SCRIPT
-- Run this script in MySQL before starting app
-- ============================================

CREATE DATABASE IF NOT EXISTS ocean_view_resort
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE ocean_view_resort;

-- Tables will be auto-created by DatabaseInitServlet on first run.
-- This script just creates the database.

-- Optional: Create a dedicated MySQL user (recommended)
-- CREATE USER 'ovr_user'@'localhost' IDENTIFIED BY 'ovr_password';
-- GRANT ALL PRIVILEGES ON ocean_view_resort.* TO 'ovr_user'@'localhost';
-- FLUSH PRIVILEGES;

SELECT 'Database created successfully!' AS message;
