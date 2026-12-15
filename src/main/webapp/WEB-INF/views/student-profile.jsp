<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Profile"/>
<c:set var="pageSubtitle" value="${student.rollNumber} — ${student.fullName}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title><c:out value="${student.fullName}"/> | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <div class="print-only-header">
                <div>
                    <h2 class="h4 fw-bold mb-0">EduManage Academic Transcript</h2>
                    <div class="small text-muted">Official Student Academic &amp; Attendance Statement</div>
                </div>
                <div class="text-end small">
                    <div><strong>Roll No:</strong> <c:out value="${student.rollNumber}"/></div>
                    <div><strong>Department:</strong> <c:out value="${student.departmentName}"/></div>
                </div>
            </div>

            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3 no-print">
                <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary btn-sm">
                    <i class="bi bi-arrow-left me-1"></i>Back to Directory
                </a>
                <div class="d-flex gap-2">
                    <button type="button" onclick="window.print()" class="btn btn-outline-secondary btn-sm">
                        <i class="bi bi-printer-fill me-1"></i>Print Transcript
                    </button>
                    <a href="${pageContext.request.contextPath}/students?action=edit&id=${student.studentId}" class="btn btn-primary btn-sm">
                        <i class="bi bi-pencil-fill me-1"></i>Edit Profile
                    </a>
                    <button type="button"
                            class="btn btn-outline-danger btn-sm"
                            data-delete-trigger="true"
                            data-delete-url="${pageContext.request.contextPath}/students"
                            data-delete-id="${student.studentId}"
                            data-delete-name="${student.fullName} (${student.rollNumber})">
                        <i class="bi bi-trash3-fill me-1"></i>Delete
                    </button>
                </div>
            </div>

            <div class="row g-3 mb-4">
                <!-- Profile Card -->
                <div class="col-12 col-lg-5">
                    <div class="edu-card h-100">
                        <div class="edu-card-body">
                            <div class="d-flex align-items-center gap-3 mb-4">
                                <span class="avatar-pill" style="width: 56px; height: 56px; font-size: 1.2rem;">
                                    <c:out value="${student.initials}"/>
                                </span>
                                <div>
                                    <h2 class="h5 fw-bold mb-1"><c:out value="${student.fullName}"/></h2>
                                    <div class="text-muted small">
                                        <c:out value="${student.rollNumber}"/> &middot;
                                        <span class="badge badge-soft-neutral"><c:out value="${student.departmentCode}"/></span>
                                        <span class="badge ${student.status eq 'ACTIVE' ? 'badge-soft-success' : 'badge-soft-warning'}">
                                            <c:out value="${student.status}"/>
                                        </span>
                                    </div>
                                </div>
                            </div>

                            <dl class="row small mb-0 gy-2">
                                <dt class="col-5 text-muted">Department</dt>
                                <dd class="col-7 mb-0"><c:out value="${student.departmentName}"/></dd>

                                <dt class="col-5 text-muted">Semester</dt>
                                <dd class="col-7 mb-0">Semester <c:out value="${student.semester}"/></dd>

                                <dt class="col-5 text-muted">Email</dt>
                                <dd class="col-7 mb-0"><c:out value="${student.email}"/></dd>

                                <dt class="col-5 text-muted">Phone</dt>
                                <dd class="col-7 mb-0"><c:out value="${student.phone}"/></dd>

                                <dt class="col-5 text-muted">Date of Birth</dt>
                                <dd class="col-7 mb-0"><c:out value="${student.dateOfBirth}"/> (<c:out value="${student.gender}"/>)</dd>

                                <dt class="col-5 text-muted">Enrollment Date</dt>
                                <dd class="col-7 mb-0"><c:out value="${student.enrollmentDate}"/></dd>

                                <dt class="col-5 text-muted">Address</dt>
                                <dd class="col-7 mb-0"><c:out value="${student.address}"/></dd>

                                <dt class="col-5 text-muted">Guardian</dt>
                                <dd class="col-7 mb-0">
                                    <c:out value="${empty student.guardianName ? 'N/A' : student.guardianName}"/>
                                    <c:if test="${not empty student.guardianPhone}">
                                        (<c:out value="${student.guardianPhone}"/>)
                                    </c:if>
                                </dd>
                            </dl>
                        </div>
                    </div>
                </div>

                <!-- Summary Metrics + Marks -->
                <div class="col-12 col-lg-7">
                    <div class="row g-3 mb-3">
                        <div class="col-12 col-sm-4">
                            <div class="edu-card stat-card h-100">
                                <div>
                                    <div class="stat-label">Attendance</div>
                                    <div class="stat-value"><c:out value="${attendancePercentage}"/>%</div>
                                    <div class="stat-meta"><c:out value="${attendanceSummary['TOTAL']}"/> session(s)</div>
                                </div>
                                <span class="stat-icon icon-emerald"><i class="bi bi-calendar2-check-fill"></i></span>
                            </div>
                        </div>
                        <div class="col-6 col-sm-4">
                            <div class="edu-card stat-card h-100">
                                <div>
                                    <div class="stat-label">Avg Score</div>
                                    <div class="stat-value"><c:out value="${avgMarksPercentage}"/>%</div>
                                    <div class="stat-meta"><c:out value="${marks.size()}"/> exam(s)</div>
                                </div>
                                <span class="stat-icon icon-amber"><i class="bi bi-award-fill"></i></span>
                            </div>
                        </div>
                        <div class="col-6 col-sm-4">
                            <div class="edu-card stat-card h-100">
                                <div>
                                    <div class="stat-label">GPA (4.0)</div>
                                    <div class="stat-value"><c:out value="${gpa}"/></div>
                                    <div class="stat-meta">Cumulative GPA</div>
                                </div>
                                <span class="stat-icon icon-indigo"><i class="bi bi-mortarboard-fill"></i></span>
                            </div>
                        </div>
                    </div>

                    <div class="edu-card">
                        <div class="edu-card-header">
                            <h3 class="h6 fw-bold mb-0">Academic Marks &amp; Grades</h3>
                            <a href="${pageContext.request.contextPath}/marks?studentId=${student.studentId}" class="btn btn-sm btn-outline-secondary">Manage Marks</a>
                        </div>
                        <div class="table-responsive">
                            <table class="table edu-table align-middle">
                                <thead>
                                <tr>
                                    <th>Subject</th>
                                    <th>Exam</th>
                                    <th>Score</th>
                                    <th>Percentage</th>
                                    <th>Grade</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:choose>
                                    <c:when test="${empty marks}">
                                        <tr>
                                            <td colspan="5" class="text-center py-4 text-muted">No marks recorded yet.</td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="m" items="${marks}">
                                            <tr>
                                                <td>
                                                    <div class="fw-semibold"><c:out value="${m.subjectCode}"/></div>
                                                    <div class="small text-muted"><c:out value="${m.subjectName}"/></div>
                                                </td>
                                                <td><span class="badge badge-soft-neutral"><c:out value="${m.examType}"/></span></td>
                                                <td><c:out value="${m.marksObtained}"/> / <c:out value="${m.maxMarks}"/></td>
                                                <td><c:out value="${m.percentage}"/>%</td>
                                                <td><span class="badge badge-soft-success fw-bold"><c:out value="${m.grade}"/></span></td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Attendance History -->
            <div class="edu-card">
                <div class="edu-card-header">
                    <h3 class="h6 fw-bold mb-0">Attendance History</h3>
                    <a href="${pageContext.request.contextPath}/attendance?studentId=${student.studentId}" class="btn btn-sm btn-outline-secondary">Log Attendance</a>
                </div>
                <div class="table-responsive">
                    <table class="table edu-table align-middle">
                        <thead>
                        <tr>
                            <th>Date</th>
                            <th>Subject</th>
                            <th>Status</th>
                            <th>Remarks</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
                            <c:when test="${empty attendanceHistory}">
                                <tr>
                                    <td colspan="4" class="text-center py-4 text-muted">No attendance records logged yet.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="att" items="${attendanceHistory}">
                                    <tr>
                                        <td class="fw-semibold"><c:out value="${att.attendanceDate}"/></td>
                                        <td><c:out value="${att.subjectCode}"/> — <c:out value="${att.subjectName}"/></td>
                                        <td>
                                            <span class="badge ${att.status eq 'PRESENT' ? 'badge-soft-success' : (att.status eq 'LATE' ? 'badge-soft-warning' : (att.status eq 'EXCUSED' ? 'badge-soft-info' : 'badge-soft-danger'))}">
                                                <c:out value="${att.status}"/>
                                            </span>
                                        </td>
                                        <td class="small text-muted"><c:out value="${empty att.remarks ? '—' : att.remarks}"/></td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    </div>
</div>

<%@ include file="/WEB-INF/components/delete-modal.jspf" %>
<%@ include file="/WEB-INF/components/toast.jspf" %>
<%@ include file="/WEB-INF/components/scripts.jspf" %>
</body>
</html>
