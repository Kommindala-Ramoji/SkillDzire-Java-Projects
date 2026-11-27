-- Student Management System Database Schema
-- Compatible with MySQL 8.0+

CREATE DATABASE IF NOT EXISTS school
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE school;

CREATE TABLE IF NOT EXISTS students (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    age        INT          NOT NULL,
    grade      VARCHAR(10)  NOT NULL,
    email      VARCHAR(120) NOT NULL UNIQUE,
    phone      VARCHAR(20)  NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_student_age CHECK (age BETWEEN 5 AND 100)
);

-- Optional starter records for quick testing
-- INSERT INTO students (name, age, grade, email, phone) VALUES
--     ('Aarav Sharma', 20, 'A+', 'aarav.sharma@example.com', '9876543210'),
--     ('Meera Nair', 19, 'A', 'meera.nair@example.com', '9123456789');
