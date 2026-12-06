# EduManage — System Architecture

EduManage follows a layered **Model-View-Controller (MVC)** architecture with strict separation of concerns. No SQL queries exist in JSP files, and all business validation lives in the service layer.

## Architecture Diagram

```mermaid
flowchart LR
    Browser["Browser (Bootstrap 5 + Chart.js + JS)"]
    Filters["Filters (CharacterEncodingFilter, AuthFilter)"]
    Controllers["Controllers (Jakarta Servlets)"]
    Services["Services (Validation & Business Logic)"]
    DAOs["DAOs (JDBC PreparedStatement)"]
    Pool["DBConnection (HikariCP)"]
    MySQL[("MySQL 8: edumanage_db")]
    Views["Views (JSP + JSTL + .jspf Components)"]

    Browser -->|HTTP Request| Filters
    Filters -->|Authenticated| Controllers
    Controllers --> Services
    Services --> DAOs
    DAOs --> Pool
    Pool --> MySQL
    Controllers -->|Request Attributes| Views
    Views -->|HTML Response| Browser
```

## Layer Responsibilities

1. **Filter Layer (`com.edumanage.filter`)**
   - `CharacterEncodingFilter`: Enforces UTF-8 encoding and baseline security headers (`X-Content-Type-Options`, `X-Frame-Options`).
   - `AuthFilter`: Protects administrative routes, validates active `HttpSession`, and disables browser caching on authenticated views.
   - `AppLifecycleListener`: Closes HikariCP cleanly on Tomcat shutdown.

2. **Controller Layer (`com.edumanage.controller`)**
   - Servlets (`LoginServlet`, `LogoutServlet`, `DashboardServlet`, `StudentServlet`, `DepartmentServlet`, `AttendanceServlet`, `MarksServlet`, `ReportExportServlet`) parse HTTP parameters, invoke services, handle `ValidationException` / `DataAccessException`, manage flash toast notifications via Post-Redirect-Get, and forward to JSP views under `WEB-INF/views/`.

3. **Service Layer (`com.edumanage.service`)**
   - Enforces domain validation, uniqueness rules (email, roll number, department code/name), referential delete guards, BCrypt authentication, automatic grade calculation, and RFC-4180 CSV export assembly.

4. **DAO Layer (`com.edumanage.dao`)**
   - Executes parameterized JDBC `PreparedStatement` queries against `edumanage_db` via `DBConnection`. Sorting columns are mapped via strict allowlists.

5. **View Layer (`src/main/webapp/`)**
   - Reusable `.jspf` partials (`head.jspf`, `sidebar.jspf`, `navbar.jspf`, `toast.jspf`, `delete-modal.jspf`, `scripts.jspf`) shared across all views with `<c:out>` XSS escaping.
