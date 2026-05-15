-- =====================================================
-- Digital Identity Locker - Database Schema
-- Database: MySQL
-- =====================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS digital_locker_db;
USE digital_locker_db;

-- =====================================================
-- Table: users
-- Stores registered user information
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    pin VARCHAR(6) NOT NULL DEFAULT '000000',
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: documents
-- Stores uploaded document metadata and SHA-256 hashes
-- =====================================================
CREATE TABLE IF NOT EXISTS documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(50),
    file_size BIGINT,
    hash_value VARCHAR(64) NOT NULL COMMENT 'SHA-256 hash of the uploaded file',
    upload_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    tampered BOOLEAN DEFAULT FALSE COMMENT 'True if tamper detection found mismatch',
    INDEX idx_user_id (user_id),
    INDEX idx_tampered (tampered),
    CONSTRAINT fk_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Sample Data (Optional - for testing)
-- Password is BCrypt encoded for "password123"
-- =====================================================
-- Note: The application auto-creates an admin user on startup:
--   Email: admin@digitallocker.com
--   Password: admin123

-- To manually insert a test user (password = "test123"):
-- INSERT INTO users (name, email, password, role) VALUES
-- ('Test User', 'test@example.com', '$2a$10$dummy_hash_replace_with_actual', 'USER');

-- =====================================================
-- Table: activity_logs
-- Records all system activities for audit trail and
-- tamper detection monitoring
-- =====================================================
CREATE TABLE IF NOT EXISTS activity_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    user_email VARCHAR(150),
    action VARCHAR(50) NOT NULL COMMENT 'Action type: LOGIN, LOGOUT, UPLOAD, DOWNLOAD, VERIFY, DELETE, TAMPER_DETECTED, etc.',
    description VARCHAR(500),
    document_id BIGINT,
    document_name VARCHAR(255),
    ip_address VARCHAR(45),
    status VARCHAR(20) COMMENT 'SUCCESS, FAILURE, or WARNING',
    details VARCHAR(1000),
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_action (action),
    INDEX idx_status (status),
    INDEX idx_timestamp (timestamp),
    INDEX idx_document_id (document_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

