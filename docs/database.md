# EduManage — Database Documentation

Database Name: **`edumanage_db`** (`utf8mb4` / `utf8mb4_unicode_ci`, InnoDB engine).

## Tables Overview

| Table | Purpose | Key Constraints & Indexes |
|-------|---------|---------------------------|
| `admins` | Administrator credentials & audit info | PK `admin_id`, `UNIQUE(username)`, `UNIQUE(email)` |
| `departments` | Academic departments | PK `department_id`, `UNIQUE(department_code)`, `UNIQUE(department_name)` |
| `students` | Student master records | PK `student_id`, `UNIQUE(roll_number)`, `UNIQUE(email)`, FK `department_id -> departments(department_id) ON DELETE RESTRICT`, `CHECK(semester BETWEEN 1 AND 8)`, indexes on `department_id`, `status`, `(first_name, last_name)`, `semester`, `enrollment_date` |
| `subjects` | Department curriculum courses | PK `subject_id`, `UNIQUE(subject_code)`, FK `department_id -> departments(department_id) ON DELETE RESTRICT`, index on `(department_id, semester)` |
| `attendance` | Daily student subject attendance | PK `attendance_id`, `UNIQUE(student_id, subject_id, attendance_date)`, FK `student_id ON DELETE CASCADE`, FK `subject_id ON DELETE RESTRICT`, FK `recorded_by -> admins(admin_id) ON DELETE SET NULL`, indexes on `attendance_date`, `subject_id`, `status` |
| `marks` | Exam scores, generated percentage, grades | PK `mark_id`, `UNIQUE(student_id, subject_id, exam_type)`, `GENERATED` column `percentage`, `CHECK(marks_obtained >= 0 AND marks_obtained <= max_marks)`, FK `student_id ON DELETE CASCADE`, FK `subject_id ON DELETE RESTRICT`, indexes on `subject_id`, `exam_type`, `grade` |
| `activity_logs` | Enterprise audit trail of admin actions | PK `log_id`, FK `admin_id -> admins(admin_id) ON DELETE SET NULL`, indexes on `action_type`, `created_at` |

## Referential Integrity Rules

- Deleting a **Department** is blocked (`ON DELETE RESTRICT` + service-layer check) if students or subjects belong to it.
- Deleting a **Student** cascades cleanly to their `attendance` and `marks` entries (`ON DELETE CASCADE`).
- Deleting an **Admin** preserves academic audit records by setting `recorded_by` to `NULL` (`ON DELETE SET NULL`).
