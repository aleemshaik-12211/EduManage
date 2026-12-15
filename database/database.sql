-- ============================================================================
-- EduManage - Student Management System Database Schema & Sample Data
-- Target RDBMS: MySQL 8.0+
-- ============================================================================

CREATE DATABASE IF NOT EXISTS edumanage_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE edumanage_db;

-- Drop tables in reverse dependency order for clean re-initialization
DROP TABLE IF EXISTS activity_logs;
DROP TABLE IF EXISTS marks;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS subjects;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS admins;

-- ============================================================================
-- 1. ADMINS TABLE
-- ============================================================================
CREATE TABLE admins (
    admin_id      INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(30)  NOT NULL DEFAULT 'ADMIN',
    last_login_at TIMESTAMP    NULL DEFAULT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_admins_username UNIQUE (username),
    CONSTRAINT uq_admins_email    UNIQUE (email)
) ENGINE=InnoDB;

-- ============================================================================
-- 2. DEPARTMENTS TABLE
-- ============================================================================
CREATE TABLE departments (
    department_id      INT AUTO_INCREMENT PRIMARY KEY,
    department_code    VARCHAR(16)  NOT NULL,
    department_name    VARCHAR(120) NOT NULL,
    head_of_department VARCHAR(100) NOT NULL,
    description        VARCHAR(500) NULL,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_departments_code UNIQUE (department_code),
    CONSTRAINT uq_departments_name UNIQUE (department_name)
) ENGINE=InnoDB;

-- ============================================================================
-- 3. STUDENTS TABLE
-- ============================================================================
CREATE TABLE students (
    student_id      INT AUTO_INCREMENT PRIMARY KEY,
    roll_number     VARCHAR(30)  NOT NULL,
    first_name      VARCHAR(60)  NOT NULL,
    last_name       VARCHAR(60)  NOT NULL,
    email           VARCHAR(120) NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    date_of_birth   DATE         NOT NULL,
    gender          ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    address         VARCHAR(255) NOT NULL,
    department_id   INT          NOT NULL,
    semester        TINYINT      NOT NULL DEFAULT 1,
    enrollment_date DATE         NOT NULL,
    status          ENUM('ACTIVE', 'INACTIVE', 'GRADUATED', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    guardian_name   VARCHAR(100) NULL,
    guardian_phone  VARCHAR(20)  NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_students_roll  UNIQUE (roll_number),
    CONSTRAINT uq_students_email UNIQUE (email),
    CONSTRAINT chk_students_semester CHECK (semester BETWEEN 1 AND 8),
    CONSTRAINT fk_students_department
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_students_department ON students (department_id);
CREATE INDEX idx_students_status     ON students (status);
CREATE INDEX idx_students_name       ON students (first_name, last_name);
CREATE INDEX idx_students_semester   ON students (semester);
CREATE INDEX idx_students_enrolled   ON students (enrollment_date);

-- ============================================================================
-- 4. SUBJECTS TABLE
-- ============================================================================
CREATE TABLE subjects (
    subject_id    INT AUTO_INCREMENT PRIMARY KEY,
    subject_code  VARCHAR(20)  NOT NULL,
    subject_name  VARCHAR(120) NOT NULL,
    department_id INT          NOT NULL,
    semester      TINYINT      NOT NULL DEFAULT 1,
    credits       TINYINT      NOT NULL DEFAULT 4,
    max_marks     INT          NOT NULL DEFAULT 100,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_subjects_code UNIQUE (subject_code),
    CONSTRAINT chk_subjects_semester CHECK (semester BETWEEN 1 AND 8),
    CONSTRAINT chk_subjects_credits  CHECK (credits BETWEEN 1 AND 10),
    CONSTRAINT chk_subjects_maxmarks CHECK (max_marks > 0),
    CONSTRAINT fk_subjects_department
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_subjects_dept_sem ON subjects (department_id, semester);

-- ============================================================================
-- 5. ATTENDANCE TABLE
-- ============================================================================
CREATE TABLE attendance (
    attendance_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT          NOT NULL,
    subject_id      INT          NOT NULL,
    attendance_date DATE         NOT NULL,
    status          ENUM('PRESENT', 'ABSENT', 'LATE', 'EXCUSED') NOT NULL,
    remarks         VARCHAR(255) NULL,
    recorded_by     INT          NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_attendance_student_subject_date UNIQUE (student_id, subject_id, attendance_date),
    CONSTRAINT fk_attendance_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_attendance_subject
        FOREIGN KEY (subject_id) REFERENCES subjects (subject_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_attendance_admin
        FOREIGN KEY (recorded_by) REFERENCES admins (admin_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_attendance_date    ON attendance (attendance_date);
CREATE INDEX idx_attendance_subject ON attendance (subject_id);
CREATE INDEX idx_attendance_status  ON attendance (status);

-- ============================================================================
-- 6. MARKS TABLE
-- ============================================================================
CREATE TABLE marks (
    mark_id        INT AUTO_INCREMENT PRIMARY KEY,
    student_id     INT          NOT NULL,
    subject_id     INT          NOT NULL,
    exam_type      ENUM('INTERNAL', 'MIDTERM', 'FINAL') NOT NULL DEFAULT 'FINAL',
    marks_obtained DECIMAL(5,2) NOT NULL,
    max_marks      DECIMAL(5,2) NOT NULL DEFAULT 100.00,
    percentage     DECIMAL(5,2) GENERATED ALWAYS AS (ROUND((marks_obtained / max_marks) * 100, 2)) STORED,
    grade          VARCHAR(4)   NOT NULL,
    remarks        VARCHAR(255) NULL,
    recorded_by    INT          NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_marks_student_subject_exam UNIQUE (student_id, subject_id, exam_type),
    CONSTRAINT chk_marks_obtained CHECK (marks_obtained >= 0 AND marks_obtained <= max_marks),
    CONSTRAINT chk_marks_max      CHECK (max_marks > 0),
    CONSTRAINT fk_marks_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_marks_subject
        FOREIGN KEY (subject_id) REFERENCES subjects (subject_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_marks_admin
        FOREIGN KEY (recorded_by) REFERENCES admins (admin_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_marks_subject   ON marks (subject_id);
CREATE INDEX idx_marks_exam_type ON marks (exam_type);
CREATE INDEX idx_marks_grade     ON marks (grade);

-- ============================================================================
-- 7. ACTIVITY_LOGS TABLE (Enterprise Audit Trail)
-- ============================================================================
CREATE TABLE activity_logs (
    log_id      INT AUTO_INCREMENT PRIMARY KEY,
    admin_id    INT          NULL,
    action_type VARCHAR(40)  NOT NULL,
    entity_type VARCHAR(40)  NOT NULL,
    description VARCHAR(500) NOT NULL,
    ip_address  VARCHAR(64)  NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_activity_admin
        FOREIGN KEY (admin_id) REFERENCES admins (admin_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_activity_action  ON activity_logs (action_type);
CREATE INDEX idx_activity_created ON activity_logs (created_at);

-- ============================================================================
-- SAMPLE DATA
-- ============================================================================

-- Default Admin Account:
--   Username: admin
--   Password: Admin@123
INSERT INTO admins (username, full_name, email, password_hash, role) VALUES
('admin', 'Dr. Elena Vance', 'admin@edumanage.edu', '$2a$10$snSkX8X745Doaz.M8t5jEeNb5TECCHv7Jt8KazZFbgtTo/n62BmyG', 'SUPER_ADMIN');

-- Departments
INSERT INTO departments (department_code, department_name, head_of_department, description) VALUES
('CSE', 'Computer Science & Engineering', 'Prof. Alan Turing', 'Software engineering, algorithms, AI, and distributed systems.'),
('ECE', 'Electronics & Communication', 'Prof. Grace Hopper', 'Embedded systems, VLSI, signal processing, and networking.'),
('ME',  'Mechanical Engineering', 'Prof. Nikola Tesla', 'Thermodynamics, robotics, CAD/CAM, and manufacturing.'),
('BBA', 'Business Administration', 'Prof. Peter Drucker', 'Finance, operations, analytics, and organizational leadership.'),
('CE',  'Civil Engineering', 'Prof. Emily Roebling', 'Structural design, urban infrastructure, and sustainable materials.');

-- Subjects
INSERT INTO subjects (subject_code, subject_name, department_id, semester, credits, max_marks) VALUES
('CS301', 'Data Structures & Algorithms', 1, 3, 4, 100),
('CS302', 'Database Management Systems',  1, 3, 4, 100),
('CS401', 'Operating Systems',            1, 4, 4, 100),
('CS501', 'Software Architecture',        1, 5, 3, 100),
('EC301', 'Digital Signal Processing',    2, 3, 4, 100),
('EC401', 'Microcontrollers & IoT',       2, 4, 4, 100),
('ME301', 'Fluid Mechanics',              3, 3, 4, 100),
('ME401', 'Robotics & Automation',        3, 4, 4, 100),
('BA201', 'Financial Accounting',         4, 2, 3, 100),
('CE301', 'Structural Analysis',          5, 3, 4, 100);

-- Students (15 realistic records across departments & statuses)
INSERT INTO students (
    roll_number, first_name, last_name, email, phone, date_of_birth, gender,
    address, department_id, semester, enrollment_date, status, guardian_name, guardian_phone
) VALUES
('EDU-2024-001', 'Aarav',   'Sharma',    'aarav.sharma@student.edumanage.edu',   '+1-555-0101', '2004-03-14', 'MALE',   '42 Oakridge Ave, Austin, TX',     1, 5, '2024-08-15', 'ACTIVE',    'Rajesh Sharma',  '+1-555-1101'),
('EDU-2024-002', 'Maya',    'Lin',       'maya.lin@student.edumanage.edu',       '+1-555-0102', '2004-07-22', 'FEMALE', '18 Pinecrest Rd, Seattle, WA',    1, 5, '2024-08-15', 'ACTIVE',    'Wei Lin',        '+1-555-1102'),
('EDU-2024-003', 'Liam',    'OConnor',   'liam.oconnor@student.edumanage.edu',   '+1-555-0103', '2003-11-05', 'MALE',   '905 Maple St, Boston, MA',        1, 6, '2023-08-20', 'ACTIVE',    'Patrick OConnor','+1-555-1103'),
('EDU-2024-004', 'Sofia',   'Martinez',  'sofia.martinez@student.edumanage.edu', '+1-555-0104', '2004-01-30', 'FEMALE', '310 Sunset Blvd, San Diego, CA',  2, 4, '2024-08-15', 'ACTIVE',    'Carlos Martinez','+1-555-1104'),
('EDU-2024-005', 'Ethan',   'Brooks',    'ethan.brooks@student.edumanage.edu',   '+1-555-0105', '2004-09-12', 'MALE',   '77 Riverwalk Dr, Chicago, IL',    2, 4, '2024-08-15', 'ACTIVE',    'Laura Brooks',   '+1-555-1105'),
('EDU-2024-006', 'Zara',    'Khan',      'zara.khan@student.edumanage.edu',      '+1-555-0106', '2005-02-19', 'FEMALE', '128 Cedar Ln, Atlanta, GA',       1, 3, '2025-08-18', 'ACTIVE',    'Imran Khan',     '+1-555-1106'),
('EDU-2024-007', 'Noah',    'Patel',     'noah.patel@student.edumanage.edu',     '+1-555-0107', '2004-05-08', 'MALE',   '54 Birchwood Ct, Denver, CO',     3, 4, '2024-08-15', 'ACTIVE',    'Vikram Patel',   '+1-555-1107'),
('EDU-2024-008', 'Chloe',   'Bennett',   'chloe.bennett@student.edumanage.edu',  '+1-555-0108', '2003-08-25', 'FEMALE', '209 Harbor View, Portland, OR',   4, 6, '2023-08-20', 'ACTIVE',    'Diane Bennett',  '+1-555-1108'),
('EDU-2024-009', 'Daniel',  'Kim',       'daniel.kim@student.edumanage.edu',     '+1-555-0109', '2004-12-03', 'MALE',   '660 Summit Ave, San Jose, CA',    1, 3, '2025-08-18', 'ACTIVE',    'Minho Kim',      '+1-555-1109'),
('EDU-2024-010', 'Amara',   'Okafor',    'amara.okafor@student.edumanage.edu',   '+1-555-0110', '2004-04-17', 'FEMALE', '412 Magnolia Way, Raleigh, NC',   5, 4, '2024-08-15', 'ACTIVE',    'Chidi Okafor',   '+1-555-1110'),
('EDU-2024-011', 'Lucas',   'Weber',     'lucas.weber@student.edumanage.edu',    '+1-555-0111', '2003-06-11', 'MALE',   '89 Alpine Dr, Salt Lake City, UT',3, 5, '2023-08-20', 'INACTIVE',  'Hans Weber',     '+1-555-1111'),
('EDU-2024-012', 'Priya',   'Nair',      'priya.nair@student.edumanage.edu',     '+1-555-0112', '2005-01-27', 'FEMALE', '15 Willow Creek, Phoenix, AZ',    2, 3, '2025-08-18', 'ACTIVE',    'Suresh Nair',    '+1-555-1112'),
('EDU-2024-013', 'Oliver',  'Grant',     'oliver.grant@student.edumanage.edu',   '+1-555-0113', '2002-10-09', 'MALE',   '732 Beacon St, Cambridge, MA',    4, 8, '2022-08-22', 'GRADUATED', 'Arthur Grant',   '+1-555-1113'),
('EDU-2024-014', 'Hannah',  'Reyes',     'hannah.reyes@student.edumanage.edu',   '+1-555-0114', '2004-11-29', 'FEMALE', '301 Lakefront Pkwy, Orlando, FL', 5, 3, '2025-08-18', 'ACTIVE',    'Elena Reyes',    '+1-555-1114'),
('EDU-2024-015', 'Kabir',   'Verma',     'kabir.verma@student.edumanage.edu',    '+1-555-0115', '2004-06-04', 'MALE',   '88 Tech Park Rd, Dallas, TX',     1, 4, '2024-08-15', 'ACTIVE',    'Anil Verma',     '+1-555-1115');

-- Attendance Records (recent multi-day entries)
INSERT INTO attendance (student_id, subject_id, attendance_date, status, remarks, recorded_by) VALUES
(1,  1, '2026-12-01', 'PRESENT', 'On time',               1),
(2,  1, '2026-12-01', 'PRESENT', 'On time',               1),
(3,  1, '2026-12-01', 'LATE',    'Arrived 10 mins late',  1),
(6,  1, '2026-12-01', 'PRESENT', NULL,                    1),
(9,  1, '2026-12-01', 'ABSENT',  'Unexcused absence',     1),
(15, 1, '2026-12-01', 'PRESENT', NULL,                    1),
(1,  2, '2026-12-02', 'PRESENT', NULL,                    1),
(2,  2, '2026-12-02', 'PRESENT', NULL,                    1),
(3,  2, '2026-12-02', 'PRESENT', NULL,                    1),
(6,  2, '2026-12-02', 'EXCUSED', 'Medical note submitted',1),
(9,  2, '2026-12-02', 'PRESENT', NULL,                    1),
(15, 2, '2026-12-02', 'PRESENT', NULL,                    1),
(4,  5, '2026-12-02', 'PRESENT', NULL,                    1),
(5,  5, '2026-12-02', 'ABSENT',  'Sick leave',            1),
(12, 5, '2026-12-02', 'PRESENT', NULL,                    1),
(7,  7, '2026-12-03', 'PRESENT', NULL,                    1),
(11, 7, '2026-12-03', 'ABSENT',  'Inactive notice',       1),
(8,  9, '2026-12-03', 'PRESENT', NULL,                    1),
(10,10, '2026-12-03', 'PRESENT', NULL,                    1),
(14,10, '2026-12-03', 'LATE',    'Traffic delay',         1),
(1,  1, '2026-12-04', 'PRESENT', NULL,                    1),
(2,  1, '2026-12-04', 'PRESENT', NULL,                    1),
(4,  6, '2026-12-04', 'PRESENT', NULL,                    1),
(5,  6, '2026-12-04', 'PRESENT', NULL,                    1),
(15, 3, '2026-12-05', 'PRESENT', NULL,                    1);

-- Marks Records
INSERT INTO marks (student_id, subject_id, exam_type, marks_obtained, max_marks, grade, remarks, recorded_by) VALUES
(1,  1, 'FINAL',   92.00, 100.00, 'A+', 'Outstanding algorithmic problem solving', 1),
(1,  2, 'FINAL',   88.50, 100.00, 'A',  'Strong SQL normalization & indexing',     1),
(2,  1, 'FINAL',   95.00, 100.00, 'A+', 'Top of cohort',                           1),
(2,  2, 'FINAL',   91.00, 100.00, 'A+', 'Excellent query optimization',            1),
(3,  3, 'FINAL',   79.00, 100.00, 'B+', 'Good concurrency lab performance',        1),
(4,  5, 'FINAL',   84.00, 100.00, 'A',  'Solid DSP lab work',                      1),
(5,  5, 'FINAL',   68.00, 100.00, 'C+', 'Needs improvement in transforms',         1),
(6,  1, 'MIDTERM', 81.00, 100.00, 'A',  'Consistent midterm result',               1),
(7,  7, 'FINAL',   76.50, 100.00, 'B+', 'Good fluid dynamics project',             1),
(8,  9, 'FINAL',   89.00, 100.00, 'A',  'Strong balance sheet analysis',           1),
(9,  2, 'MIDTERM', 73.00, 100.00, 'B',  'Satisfactory',                            1),
(10,10, 'FINAL',   86.00, 100.00, 'A',  'Accurate truss modeling',                 1),
(12, 5, 'MIDTERM', 90.00, 100.00, 'A+', 'Excellent conceptual clarity',            1),
(13, 9, 'FINAL',   93.50, 100.00, 'A+', 'Graduated with distinction',              1),
(14,10, 'MIDTERM', 64.00, 100.00, 'C',  'Recommended extra practice',              1),
(15, 3, 'FINAL',   77.00, 100.00, 'B+', 'Good kernel scheduling project',          1);

-- Initial Audit Log Entries
INSERT INTO activity_logs (admin_id, action_type, entity_type, description, ip_address) VALUES
(1, 'SYSTEM_INIT',    'DATABASE',   'Initialized edumanage_db schema with 5 departments and 15 students', '127.0.0.1'),
(1, 'BULK_ATTENDANCE','ATTENDANCE', 'Seeded initial multi-day attendance logs across departments',       '127.0.0.1'),
(1, 'SAVE_MARKS',     'MARKS',      'Recorded initial midterm and final examination results',             '127.0.0.1');
