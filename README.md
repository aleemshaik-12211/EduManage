# EduManage — Student Management System

EduManage is a full-stack academic administration web application built with **Java 17**, **Jakarta Servlets & JSP (JSTL)**, **JDBC (`PreparedStatement` + HikariCP)**, **MySQL 8**, **Bootstrap 5**, and **Chart.js** following a strict **MVC** architecture.

## Key Features

- **Administrator Authentication**: Session-based login with BCrypt password hashing (`jbcrypt`), route protection (`AuthFilter`), and cache-control headers.
- **Executive Dashboard**: Real-time KPIs (total students, active students, departments, subjects, attendance rate, average exam score), Top Academic Performers, Low Attendance Alerts (< 75%), and interactive Chart.js visualizations backed by live SQL aggregations.
- **Student Lifecycle & Official Transcript**: Full CRUD operations, profile view with attendance/marks summaries, cumulative 4.0-scale GPA calculation, printable official transcript (`@media print`), duplicate email/roll-number prevention, and server-side + client-side validation.
- **Search, Filtering, Sorting & Pagination**: Keyword search across name/roll/email, multi-criteria filtering (department, semester, status), column sorting, and paginated tables.
- **Departments & Curriculum**: Department CRUD with referential-integrity protection and subject creation.
- **Single & Transactional Batch Attendance**: Individual attendance logs plus Batch Classroom Roll-Call saved atomically via JDBC transactions (`setAutoCommit(false)` + `executeBatch()`) and exam marks (`INTERNAL`, `MIDTERM`, `FINAL`) with automatic percentage and letter-grade computation (`A+` through `F`).
- **Audit Trail & REST Health API**: Enterprise `activity_logs` audit trail (`/activity`) and live JSON endpoints (`/api/health`, `/api/dashboard`, `/api/students`) exposing MySQL latency and HikariCP pool telemetry.
- **CSV Reports Center**: One-click UTF-8 CSV exports for student rosters, attendance logs, and academic results with spreadsheet formula-injection protection.
- **Responsive SaaS UI & Theme Toggle**: Dark navy sidebar, mobile drawer navigation, toast notifications, delete confirmation modal, and persistent Light/Dark mode.

## Tech Stack

- **Backend**: Java 17+, Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0, HikariCP, jBCrypt
- **Database**: MySQL 8.0+ (`edumanage_db`)
- **Frontend**: HTML5, CSS3, JavaScript (ES6), Bootstrap 5.3, Bootstrap Icons, Chart.js 4.4
- **Build & Runtime**: Apache Maven 3.9+, Apache Tomcat 10.1+

## Project Structure

```text
edumanage/
├── pom.xml
├── database/database.sql
├── docs/
│   ├── architecture.md
│   ├── database.md
│   ├── er-diagram.md
│   └── testing-checklist.md
└── src/
    ├── main/
    │   ├── java/com/edumanage/
    │   │   ├── controller/
    │   │   ├── dao/
    │   │   ├── filter/
    │   │   ├── model/
    │   │   ├── service/
    │   │   └── util/
    │   ├── resources/
    │   │   └── db.properties.example
    │   └── webapp/
    │       ├── login.jsp
    │       ├── assets/
    │       └── WEB-INF/
    │           ├── components/
    │           └── views/
    └── test/java/com/edumanage/
```

## Setup Instructions

### 1. Database Setup
1. Ensure MySQL 8.0+ is running on `localhost:3306`.
2. Execute the schema and seed script:
   ```bash
   mysql -u root -p < database/database.sql
   ```
3. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and update `db.username` / `db.password` (or set `EDUMANAGE_DB_URL`, `EDUMANAGE_DB_USER`, `EDUMANAGE_DB_PASSWORD` environment variables).

### 2. Build & Test with Maven
```bash
mvn clean test package
```
This produces `target/edumanage.war`.

### 3. Deploy to Apache Tomcat 10.1+
1. Copy `target/edumanage.war` into `<TOMCAT_HOME>/webapps/`.
2. Start Tomcat (`bin/startup.bat` or `bin/catalina.bat run`).
3. Open `http://localhost:8080/edumanage/login`.

### Default Admin Credentials
- **Username**: `admin`
- **Password**: `Admin@123`

## Documentation
- [Architecture Overview](docs/architecture.md)
- [Database Documentation](docs/database.md)
- [ER Diagram](docs/er-diagram.md)
- [Testing Checklist](docs/testing-checklist.md)
