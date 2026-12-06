<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Reports & CSV Export"/>
<c:set var="pageSubtitle" value="Download filtered institutional datasets for Excel, BI tools, and audits"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Reports | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <div class="row g-3 mb-4">
                <!-- Student Directory Export -->
                <div class="col-12 col-lg-4">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0"><i class="bi bi-people-fill text-primary me-2"></i>Student Roster CSV</h2>
                        </div>
                        <div class="edu-card-body">
                            <p class="small text-muted mb-3">
                                Exports <c:out value="${stats.totalStudents}"/> enrolled student records with department, guardian, and contact details.
                            </p>
                            <form method="get" action="${pageContext.request.contextPath}/export">
                                <input type="hidden" name="type" value="students">
                                <div class="mb-2">
                                    <label class="form-label">Department</label>
                                    <select name="departmentId" class="form-select">
                                        <option value="">All Departments</option>
                                        <c:forEach var="dept" items="${departments}">
                                            <option value="${dept.departmentId}"><c:out value="${dept.departmentCode}"/> - <c:out value="${dept.departmentName}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Status</label>
                                    <select name="status" class="form-select">
                                        <option value="">All Statuses</option>
                                        <option value="ACTIVE">ACTIVE</option>
                                        <option value="INACTIVE">INACTIVE</option>
                                        <option value="GRADUATED">GRADUATED</option>
                                        <option value="SUSPENDED">SUSPENDED</option>
                                    </select>
                                </div>
                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-download me-1"></i>Download Students CSV
                                </button>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- Attendance Export -->
                <div class="col-12 col-lg-4">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0"><i class="bi bi-calendar2-check-fill text-success me-2"></i>Attendance Logs CSV</h2>
                        </div>
                        <div class="edu-card-body">
                            <p class="small text-muted mb-3">
                                Current institution attendance rate: <strong><c:out value="${stats.attendanceRate}"/>%</strong>. Export session logs by subject or status.
                            </p>
                            <form method="get" action="${pageContext.request.contextPath}/export">
                                <input type="hidden" name="type" value="attendance">
                                <div class="mb-2">
                                    <label class="form-label">Subject</label>
                                    <select name="subjectId" class="form-select">
                                        <option value="">All Subjects</option>
                                        <c:forEach var="sub" items="${subjects}">
                                            <option value="${sub.subjectId}"><c:out value="${sub.subjectCode}"/> - <c:out value="${sub.subjectName}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Status</label>
                                    <select name="status" class="form-select">
                                        <option value="">All Statuses</option>
                                        <option value="PRESENT">PRESENT</option>
                                        <option value="ABSENT">ABSENT</option>
                                        <option value="LATE">LATE</option>
                                        <option value="EXCUSED">EXCUSED</option>
                                    </select>
                                </div>
                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-download me-1"></i>Download Attendance CSV
                                </button>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- Marks Export -->
                <div class="col-12 col-lg-4">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0"><i class="bi bi-award-fill text-warning me-2"></i>Academic Marks CSV</h2>
                        </div>
                        <div class="edu-card-body">
                            <p class="small text-muted mb-3">
                                Mean exam percentage: <strong><c:out value="${stats.averageMarksPercentage}"/>%</strong>. Export marks, percentages, and grades.
                            </p>
                            <form method="get" action="${pageContext.request.contextPath}/export">
                                <input type="hidden" name="type" value="marks">
                                <div class="mb-2">
                                    <label class="form-label">Subject</label>
                                    <select name="subjectId" class="form-select">
                                        <option value="">All Subjects</option>
                                        <c:forEach var="sub" items="${subjects}">
                                            <option value="${sub.subjectId}"><c:out value="${sub.subjectCode}"/> - <c:out value="${sub.subjectName}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Exam Type</label>
                                    <select name="examType" class="form-select">
                                        <option value="">All Exams</option>
                                        <option value="INTERNAL">INTERNAL</option>
                                        <option value="MIDTERM">MIDTERM</option>
                                        <option value="FINAL">FINAL</option>
                                    </select>
                                </div>
                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-download me-1"></i>Download Marks CSV
                                </button>
                            </form>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Department Summary Snapshot -->
            <div class="edu-card">
                <div class="edu-card-header">
                    <h2 class="h6 fw-bold mb-0">Department Enrollment Snapshot</h2>
                </div>
                <div class="table-responsive">
                    <table class="table edu-table align-middle">
                        <thead>
                        <tr>
                            <th>Code</th>
                            <th>Department Name</th>
                            <th>Head of Department</th>
                            <th>Enrolled Students</th>
                            <th>Subjects Offered</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="dept" items="${departments}">
                            <tr>
                                <td><span class="badge badge-soft-neutral"><c:out value="${dept.departmentCode}"/></span></td>
                                <td class="fw-semibold"><c:out value="${dept.departmentName}"/></td>
                                <td><c:out value="${dept.headOfDepartment}"/></td>
                                <td><c:out value="${dept.studentCount}"/></td>
                                <td><c:out value="${dept.subjectCount}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    </div>
</div>

<%@ include file="/WEB-INF/components/toast.jspf" %>
<%@ include file="/WEB-INF/components/scripts.jspf" %>
</body>
</html>
