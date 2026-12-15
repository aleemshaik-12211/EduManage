# EduManage — Entity Relationship Diagram

```mermaid
erDiagram
    ADMINS ||--o{ ATTENDANCE : "records (recorded_by)"
    ADMINS ||--o{ MARKS : "records (recorded_by)"
    ADMINS ||--o{ ACTIVITY_LOGS : "performs"
    DEPARTMENTS ||--o{ STUDENTS : "enrolls"
    DEPARTMENTS ||--o{ SUBJECTS : "offers"
    STUDENTS ||--o{ ATTENDANCE : "has"
    SUBJECTS ||--o{ ATTENDANCE : "tracked_in"
    STUDENTS ||--o{ MARKS : "earns"
    SUBJECTS ||--o{ MARKS : "evaluated_in"

    ADMINS {
        int admin_id PK
        varchar username UK
        varchar full_name
        varchar email UK
        varchar password_hash
        varchar role
        timestamp last_login_at
    }

    DEPARTMENTS {
        int department_id PK
        varchar department_code UK
        varchar department_name UK
        varchar head_of_department
        varchar description
    }

    STUDENTS {
        int student_id PK
        varchar roll_number UK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar phone
        date date_of_birth
        enum gender
        varchar address
        int department_id FK
        tinyint semester
        date enrollment_date
        enum status
    }

    SUBJECTS {
        int subject_id PK
        varchar subject_code UK
        varchar subject_name
        int department_id FK
        tinyint semester
        tinyint credits
        int max_marks
    }

    ATTENDANCE {
        int attendance_id PK
        int student_id FK
        int subject_id FK
        date attendance_date
        enum status
        varchar remarks
        int recorded_by FK
    }

    MARKS {
        int mark_id PK
        int student_id FK
        int subject_id FK
        enum exam_type
        decimal marks_obtained
        decimal max_marks
        decimal percentage
        varchar grade
        int recorded_by FK
    }

    ACTIVITY_LOGS {
        int log_id PK
        int admin_id FK
        varchar action_type
        varchar entity_type
        varchar description
        varchar ip_address
        timestamp created_at
    }
```
