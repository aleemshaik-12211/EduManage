# EduManage — Testing Checklist

## Automated Unit Tests (`mvn test`)
- [ ] `PasswordUtilTest`: BCrypt hash generation, verification, wrong password rejection, blank input rejection.
- [ ] `GradeUtilTest`: Percentage calculation (`HALF_UP`) and grade thresholds (`A+` through `F`).
- [ ] `ValidationUtilTest`: Email, phone, date, integer, and enum checks.
- [ ] `CsvExportUtilTest`: RFC-4180 quoting and formula-injection neutralization (`=`, `+`, `-`, `@`).
- [ ] `ServiceValidationTest`: Duplicate student email rejection and department deletion guard.

## Functional & End-to-End Verification
- [ ] **Authentication**: Valid admin (`admin` / `Admin@123`) logs in; invalid password is rejected.
- [ ] **Route Protection**: Direct access to `/dashboard`, `/students`, `/departments`, `/attendance`, `/marks`, `/reports` without session redirects to `/login`.
- [ ] **Dashboard Analytics**: KPI cards and all 4 Chart.js charts reflect live MySQL counts and update when records change.
- [ ] **Student CRUD**: Create, read/profile, update, and delete persist in `edumanage_db`.
- [ ] **Validation**: Duplicate email, duplicate roll number, and invalid inputs are rejected with clear messages.
- [ ] **Search, Filter, Sort & Pagination**: Keyword search, department/semester/status filters, column sorting, and page links work accurately.
- [ ] **Attendance & Marks**: Attendance upserts save properly; marks automatically compute percentage & letter grade.
- [ ] **CSV Export**: `/export?type=students|attendance|marks` downloads valid UTF-8 CSV files.
- [ ] **Responsive UI & Theme**: Sidebar collapses into mobile drawer under `992px`; Light/Dark mode persists across reloads.
