<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Sign In | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body class="login-page">
    <div class="login-shell">
        <section class="login-hero">
            <div>
                <div class="d-flex align-items-center gap-3 mb-4">
                    <span class="brand-icon"><i class="bi bi-mortarboard-fill"></i></span>
                    <div>
                        <div class="fw-bold fs-4">EduManage</div>
                        <div class="text-white-50 small">Academic Operations Suite</div>
                    </div>
                </div>
                <h2 class="fw-bold display-6 mb-3" style="letter-spacing: -0.03em;">
                    Manage students, attendance, and academic outcomes in one place.
                </h2>
                <p class="text-white-50 mb-4">
                    Built on Java 17, Servlets, JSP, JDBC, and MySQL 8 with real-time department analytics and CSV reporting.
                </p>
            </div>

            <div>
                <div class="feature-chip"><i class="bi bi-shield-lock-fill"></i><span>BCrypt-secured administrator authentication</span></div>
                <div class="feature-chip"><i class="bi bi-bar-chart-line-fill"></i><span>Live department enrollment &amp; grade telemetry</span></div>
                <div class="feature-chip"><i class="bi bi-file-earmark-spreadsheet-fill"></i><span>One-click CSV academic &amp; attendance exports</span></div>
            </div>
        </section>

        <section class="login-form-pane d-flex flex-column justify-content-center">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold mb-1">Administrator Sign In</h3>
                    <p class="text-muted small mb-0">Enter your credentials to access the dashboard.</p>
                </div>
                <button id="themeToggleBtn" type="button" class="btn btn-outline-secondary btn-sm" title="Toggle theme">
                    <i id="themeToggleIcon" class="bi bi-moon-stars-fill"></i>
                </button>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger d-flex align-items-center gap-2 py-2" role="alert">
                    <i class="bi bi-exclamation-triangle-fill"></i>
                    <span><c:out value="${error}"/></span>
                </div>
            </c:if>

            <c:if test="${not empty flashError}">
                <div class="alert alert-warning d-flex align-items-center gap-2 py-2" role="alert">
                    <i class="bi bi-lock-fill"></i>
                    <span><c:out value="${flashError}"/></span>
                </div>
            </c:if>

            <c:if test="${not empty flashSuccess}">
                <div class="alert alert-success d-flex align-items-center gap-2 py-2" role="alert">
                    <i class="bi bi-check-circle-fill"></i>
                    <span><c:out value="${flashSuccess}"/></span>
                </div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/login" class="needs-validation" novalidate>
                <div class="mb-3">
                    <label for="username" class="form-label">Username</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-person-fill"></i></span>
                        <input type="text"
                               class="form-control"
                               id="username"
                               name="username"
                               value="<c:out value='${enteredUsername}'/>"
                               placeholder="admin"
                               required
                               autofocus>
                        <div class="invalid-feedback">Please enter your username.</div>
                    </div>
                </div>

                <div class="mb-4">
                    <label for="password" class="form-label">Password</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-key-fill"></i></span>
                        <input type="password"
                               class="form-control"
                               id="password"
                               name="password"
                               placeholder="••••••••"
                               required>
                        <div class="invalid-feedback">Please enter your password.</div>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                    <i class="bi bi-box-arrow-in-right me-2"></i>Sign In to Dashboard
                </button>
            </form>

            <div class="mt-4 p-3 rounded-3 border" style="background: var(--bg-card-subtle); border-color: var(--border-color) !important;">
                <div class="small fw-semibold mb-1"><i class="bi bi-info-circle me-1 text-primary"></i>Demo Admin Credentials</div>
                <div class="small text-muted">
                    Username: <code>admin</code> &middot; Password: <code>Admin@123</code>
                </div>
            </div>
        </section>
    </div>

    <%@ include file="/WEB-INF/components/scripts.jspf" %>
</body>
</html>
