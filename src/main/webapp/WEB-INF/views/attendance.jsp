<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Attendance Management"/>
<c:set var="pageSubtitle" value="Record daily student attendance by subject and review logs"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Attendance | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <!-- Batch Classroom Roll-Call (JDBC Transaction) -->
            <div class="edu-card mb-4">
                <div class="edu-card-header">
                    <div>
                        <h2 class="h6 fw-bold mb-0">
                            <i class="bi bi-people-fill text-primary me-2"></i>Batch Classroom Roll-Call
                        </h2>
                        <span class="text-muted small">Saves multiple students atomically in a single JDBC transaction</span>
                    </div>
                    <button class="btn btn-outline-secondary btn-sm" type="button" data-bs-toggle="collapse" data-bs-target="#bulkRollCallPanel" aria-expanded="false">
                        <i class="bi bi-chevron-down me-1"></i>Toggle Batch Panel
                    </button>
                </div>
                <div id="bulkRollCallPanel" class="collapse">
                    <div class="edu-card-body">
                        <form method="post" action="${pageContext.request.contextPath}/attendance" class="needs-validation" novalidate>
                            <input type="hidden" name="action" value="bulk">
                            <div class="row g-3 mb-3 align-items-end">
                                <div class="col-12 col-md-5">
                                    <label for="bulkSubjectId" class="form-label">Subject *</label>
                                    <select id="bulkSubjectId" name="subjectId" class="form-select" required>
                                        <option value="">Select subject...</option>
                                        <c:forEach var="sub" items="${subjects}">
                                            <option value="${sub.subjectId}">
                                                <c:out value="${sub.subjectCode}"/> — <c:out value="${sub.subjectName}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-6 col-md-3">
                                    <label for="bulkDate" class="form-label">Date *</label>
                                    <input type="date" id="bulkDate" name="attendanceDate" class="form-control" value="${today}" required>
                                </div>
                                <div class="col-6 col-md-4 d-flex gap-2">
                                    <button type="button" id="markAllPresentBtn" class="btn btn-outline-secondary flex-grow-1">
                                        <i class="bi bi-check2-all me-1"></i>Select &amp; Mark All Present
                                    </button>
                                    <button type="submit" class="btn btn-primary">
                                        <i class="bi bi-cloud-upload-fill me-1"></i>Save Batch
                                    </button>
                                </div>
                            </div>

                            <div class="table-responsive" style="max-height: 280px; overflow-y: auto;">
                                <table class="table edu-table table-sm align-middle">
                                    <thead>
                                    <tr>
                                        <th style="width: 40px;">
                                            <input type="checkbox" id="bulkSelectAll" class="form-check-input" title="Select all students">
                                        </th>
                                        <th>Roll No.</th>
                                        <th>Student</th>
                                        <th>Dept</th>
                                        <th style="width: 170px;">Status</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="st" items="${students}">
                                        <tr>
                                            <td>
                                                <input type="checkbox" class="form-check-input bulk-student-check" name="studentIds" value="${st.studentId}">
                                            </td>
                                            <td class="fw-semibold small"><c:out value="${st.rollNumber}"/></td>
                                            <td class="small"><c:out value="${st.fullName}"/></td>
                                            <td><span class="badge badge-soft-neutral"><c:out value="${st.departmentCode}"/></span></td>
                                            <td>
                                                <select name="status_${st.studentId}" class="form-select form-select-sm bulk-status-select">
                                                    <option value="PRESENT">PRESENT</option>
                                                    <option value="ABSENT">ABSENT</option>
                                                    <option value="LATE">LATE</option>
                                                    <option value="EXCUSED">EXCUSED</option>
                                                </select>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <div class="row g-3">
                <!-- Mark Attendance Form -->
                <div class="col-12 col-lg-4">
                    <div class="edu-card">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0"><i class="bi bi-calendar-plus-fill text-primary me-2"></i>Record Attendance</h2>
                        </div>
                        <div class="edu-card-body">
                            <form method="post" action="${pageContext.request.contextPath}/attendance" class="needs-validation" novalidate>
                                <div class="mb-3">
                                    <label for="attStudentId" class="form-label">Student *</label>
                                    <select id="attStudentId" name="studentId" class="form-select" required>
                                        <option value="">Select student...</option>
                                        <c:forEach var="st" items="${students}">
                                            <option value="${st.studentId}" ${selectedStudentId eq st.studentId ? 'selected' : ''}>
                                                <c:out value="${st.rollNumber}"/> — <c:out value="${st.fullName}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                    <div class="invalid-feedback">Please select a student.</div>
                                </div>

                                <div class="mb-3">
                                    <label for="attSubjectId" class="form-label">Subject *</label>
                                    <select id="attSubjectId" name="subjectId" class="form-select" required>
                                        <option value="">Select subject...</option>
                                        <c:forEach var="sub" items="${subjects}">
                                            <option value="${sub.subjectId}" ${selectedSubjectId eq sub.subjectId ? 'selected' : ''}>
                                                <c:out value="${sub.subjectCode}"/> — <c:out value="${sub.subjectName}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                    <div class="invalid-feedback">Please select a subject.</div>
                                </div>

                                <div class="row g-2 mb-3">
                                    <div class="col-6">
                                        <label for="attendanceDate" class="form-label">Date *</label>
                                        <input type="date" class="form-control" id="attendanceDate" name="attendanceDate"
                                               value="${not empty selectedDate ? selectedDate : today}" required>
                                    </div>
                                    <div class="col-6">
                                        <label for="attStatus" class="form-label">Status *</label>
                                        <select id="attStatus" name="status" class="form-select" required>
                                            <option value="PRESENT">PRESENT</option>
                                            <option value="ABSENT">ABSENT</option>
                                            <option value="LATE">LATE</option>
                                            <option value="EXCUSED">EXCUSED</option>
                                        </select>
                                    </div>
                                </div>

                                <div class="mb-3">
                                    <label for="attRemarks" class="form-label">Remarks</label>
                                    <input type="text" class="form-control" id="attRemarks" name="remarks" placeholder="Optional note">
                                </div>

                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-check-circle-fill me-1"></i>Save Attendance
                                </button>
                                <div class="form-text mt-2">
                                    Duplicate student + subject + date entries automatically update the existing record.
                                </div>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- Filter & Logs -->
                <div class="col-12 col-lg-8">
                    <div class="edu-card mb-3">
                        <div class="edu-card-body">
                            <form method="get" action="${pageContext.request.contextPath}/attendance" class="row g-2 align-items-end">
                                <div class="col-12 col-md-4">
                                    <label class="form-label">Student</label>
                                    <select name="studentId" class="form-select">
                                        <option value="">All Students</option>
                                        <c:forEach var="st" items="${students}">
                                            <option value="${st.studentId}" ${selectedStudentId eq st.studentId ? 'selected' : ''}>
                                                <c:out value="${st.rollNumber}"/> — <c:out value="${st.fullName}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-6 col-md-3">
                                    <label class="form-label">Subject</label>
                                    <select name="subjectId" class="form-select">
                                        <option value="">All Subjects</option>
                                        <c:forEach var="sub" items="${subjects}">
                                            <option value="${sub.subjectId}" ${selectedSubjectId eq sub.subjectId ? 'selected' : ''}>
                                                <c:out value="${sub.subjectCode}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-6 col-md-3">
                                    <label class="form-label">Status</label>
                                    <select name="status" class="form-select">
                                        <option value="">All</option>
                                        <option value="PRESENT" ${selectedStatus eq 'PRESENT' ? 'selected' : ''}>PRESENT</option>
                                        <option value="ABSENT" ${selectedStatus eq 'ABSENT' ? 'selected' : ''}>ABSENT</option>
                                        <option value="LATE" ${selectedStatus eq 'LATE' ? 'selected' : ''}>LATE</option>
                                        <option value="EXCUSED" ${selectedStatus eq 'EXCUSED' ? 'selected' : ''}>EXCUSED</option>
                                    </select>
                                </div>
                                <div class="col-12 col-md-2 d-flex gap-1">
                                    <button type="submit" class="btn btn-primary w-100">Filter</button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <div class="edu-card">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0">Attendance Logs</h2>
                            <a href="${pageContext.request.contextPath}/export?type=attendance" class="btn btn-sm btn-outline-secondary">
                                <i class="bi bi-download me-1"></i>Export CSV
                            </a>
                        </div>
                        <div class="table-responsive">
                            <table class="table edu-table align-middle">
                                <thead>
                                <tr>
                                    <th>Date</th>
                                    <th>Student</th>
                                    <th>Subject</th>
                                    <th>Status</th>
                                    <th>Remarks</th>
                                    <th class="text-end">Action</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:choose>
                                    <c:when test="${empty records}">
                                        <tr>
                                            <td colspan="6" class="text-center py-4 text-muted">No attendance logs found.</td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="r" items="${records}">
                                            <tr>
                                                <td class="fw-semibold text-nowrap"><c:out value="${r.attendanceDate}"/></td>
                                                <td>
                                                    <div class="fw-semibold"><c:out value="${r.studentName}"/></div>
                                                    <div class="small text-muted"><c:out value="${r.rollNumber}"/></div>
                                                </td>
                                                <td>
                                                    <span class="badge badge-soft-neutral"><c:out value="${r.subjectCode}"/></span>
                                                </td>
                                                <td>
                                                    <span class="badge ${r.status eq 'PRESENT' ? 'badge-soft-success' : (r.status eq 'LATE' ? 'badge-soft-warning' : (r.status eq 'EXCUSED' ? 'badge-soft-info' : 'badge-soft-danger'))}">
                                                        <c:out value="${r.status}"/>
                                                    </span>
                                                </td>
                                                <td class="small text-muted"><c:out value="${empty r.remarks ? '—' : r.remarks}"/></td>
                                                <td class="text-end">
                                                    <button type="button"
                                                            class="btn btn-sm btn-outline-danger"
                                                            data-delete-trigger="true"
                                                            data-delete-url="${pageContext.request.contextPath}/attendance"
                                                            data-delete-id="${r.attendanceId}"
                                                            data-delete-name="attendance for ${r.studentName} on ${r.attendanceDate}">
                                                        <i class="bi bi-trash3"></i>
                                                    </button>
                                                </td>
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
        </main>
    </div>
</div>

<%@ include file="/WEB-INF/components/delete-modal.jspf" %>
<%@ include file="/WEB-INF/components/toast.jspf" %>
<%@ include file="/WEB-INF/components/scripts.jspf" %>
</body>
</html>
