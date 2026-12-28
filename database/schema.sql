-- Student Management System - MySQL Database Schema & Seed Data
-- Safe to run multiple times (uses IF NOT EXISTS and INSERT IGNORE).

CREATE DATABASE IF NOT EXISTS student_mgmt
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_mgmt;

-- Administrator accounts table
CREATE TABLE IF NOT EXISTS admins (
    admin_id   INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(100) NOT NULL, -- BCrypt hashed password
    full_name  VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Students table
CREATE TABLE IF NOT EXISTS students (
    student_id    INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    age           INT          NOT NULL CHECK (age BETWEEN 10 AND 100),
    gender        ENUM('Male', 'Female', 'Other') NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    mobile_number VARCHAR(15)  NOT NULL,
    course        VARCHAR(100) NOT NULL,
    address       VARCHAR(255) NOT NULL,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      VARCHAR(100) NOT NULL, -- BCrypt hashed password
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Default Admin account:
--   Username: admin
--   Password: admin123
INSERT IGNORE INTO admins (username, password, full_name)
VALUES (
    'admin',
    '$2a$10$12.yOZ7Fdjm5pdC0dSPBFOm5Ej3p5efkPGREPDV22q15JUm68UGGC',
    'System Administrator'
);

-- Sample Student accounts (for quick testing):
--   Username: rahul   | Password: rahul123
--   Username: priya   | Password: priya123
INSERT IGNORE INTO students
    (full_name, age, gender, email, mobile_number, course, address, username, password)
VALUES
    (
        'Rahul Sharma', 20, 'Male', 'rahul.sharma@example.com',
        '9876543210', 'B.Tech Computer Science', '12 MG Road, Pune',
        'rahul', '$2a$10$PinKEl02dsb42IJEd07jueEkO671xtJSvapAuhTk1/jcVWSjDmp4.'
    ),
    (
        'Priya Verma', 21, 'Female', 'priya.verma@example.com',
        '9123456780', 'MCA', '45 Park Street, Mumbai',
        'priya', '$2a$10$P5.XOA4Fbw4FJkYRpr/NTuLoLwD8eZKFAOapTPQUuCXO9V5AXluke'
    );
