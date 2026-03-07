-- ============================================================
--  Student Management System - Database Schema
--  Author: Thando Cebo Melusi Ngcobo
--  Run this script first to set up the database
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_ms;
USE student_ms;

-- ── COURSES ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS courses (
    course_id   INT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(10)  NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    credits     INT          NOT NULL CHECK (credits > 0),
    department  VARCHAR(80)  NOT NULL
);

-- ── STUDENTS ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS students (
    student_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_no   VARCHAR(20)  NOT NULL UNIQUE,
    first_name   VARCHAR(50)  NOT NULL,
    last_name    VARCHAR(50)  NOT NULL,
    email        VARCHAR(100) NOT NULL UNIQUE,
    phone        VARCHAR(20),
    year_of_study INT         NOT NULL CHECK (year_of_study BETWEEN 1 AND 4),
    enrolled_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ── ENROLMENTS ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS enrolments (
    enrolment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id   INT NOT NULL,
    course_id    INT NOT NULL,
    semester     VARCHAR(10) NOT NULL,
    year         INT         NOT NULL,
    UNIQUE KEY uq_enrolment (student_id, course_id, semester, year),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id)  REFERENCES courses(course_id)   ON DELETE CASCADE
);

-- ── GRADES ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS grades (
    grade_id     INT AUTO_INCREMENT PRIMARY KEY,
    enrolment_id INT           NOT NULL UNIQUE,
    mark         DECIMAL(5,2)  CHECK (mark BETWEEN 0 AND 100),
    grade_letter VARCHAR(2),
    recorded_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (enrolment_id) REFERENCES enrolments(enrolment_id) ON DELETE CASCADE
);

-- ── SEED DATA ────────────────────────────────────────────────
INSERT IGNORE INTO courses (code, name, credits, department) VALUES
  ('COMP101', 'Introduction to Programming',      16, 'Computer Science'),
  ('COMP201', 'Data Structures & Algorithms',     16, 'Computer Science'),
  ('COMP301', 'Software Engineering',             16, 'Computer Science'),
  ('COMP302', 'Database Systems',                 16, 'Computer Science'),
  ('COMP401', 'Artificial Intelligence',          16, 'Computer Science'),
  ('MATH101', 'Calculus I',                       16, 'Mathematics'),
  ('MATH201', 'Discrete Mathematics',             16, 'Mathematics');

INSERT IGNORE INTO students (student_no, first_name, last_name, email, phone, year_of_study) VALUES
  ('220045123', 'Thando',   'Ngcobo',   'thando@example.com',   '+27781871139', 4),
  ('220045124', 'Sipho',    'Dlamini',  'sipho@example.com',    '+27721234567', 3),
  ('220045125', 'Nomvula',  'Zulu',     'nomvula@example.com',  '+27731234567', 2),
  ('220045126', 'Lungelo',  'Mthembu',  'lungelo@example.com',  '+27741234567', 1);
