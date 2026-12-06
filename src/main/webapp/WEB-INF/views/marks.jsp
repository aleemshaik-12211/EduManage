<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Marks & Results"/>
<c:set var="pageSubtitle" value="Record examination scores with automated percentage and letter grading"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Marks &amp; Results | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <div class="row g-3">
                <!-- Marks Entry Form -->
                <div class="col-12 col-lg-4">
                    <div class="edu-card">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0"><i class="bi bi-award-fill text-primary me-2"></i>Enter / Update Marks</h2>
                        </div>
                        <div class="edu-card-body">
                            <form method="post" action="${pageContext.request.contextPath}/marks" class="needs-validation" novalidate>
                                <div class="mb-3">
                                    <label for="marksStudentId" class="form-label">Student *</label>
                                    <select id="marksStudentId" name="studentId" class="form-select" required>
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
                                    <label for="marksSubjectId" class="form-label">Subject *</label>
                                    <select id="marksSubjectId" name="subjectId" class="form-select" required>
                                        <option value="">Select subject...</option>
                                        <c:forEach var="sub" items="${subjects}">
                                            <option value="${sub.subjectId}" ${selectedSubjectId eq sub.subjectId ? 'selected' : ''}>
                                                <c:out value="${sub.subjectCode}"/> — <c:out value="${sub.subjectName}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                    <div class="invalid-feedback">Please select a subject.</div>
                                </div>

                                <div class="mb-3">
                                    <label for="examType" class="form-label">Exam Type *</label>
                                    <select id="examType" name="examType" class="form-select" required>
                                        <option value="INTERNAL">INTERNAL</option>
                                        <option value="MIDTERM">MIDTERM</option>
                                        <option value="FINAL" selected>FINAL</option>
                                    </select>
                                </div>

                                <div class="row g-2 mb-3">
                                    <div class="col-6">
                                        <label for="marksObtainedInput" class="form-label">Marks Obtained *</label>
                                        <input type="number" step="0.01" min="0" class="form-control"
                                               id="marksObtainedInput" name="marksObtained" placeholder="85.5" required>
                                        <div class="invalid-feedback">Enter valid marks.</div>
                                    </div>
                                    <div class="col-6">
                                        <label for="maxMarksInput" class="form-label">Max Marks *</label>
                                        <input type="number" step="0.01" min="1" class="form-control"
                                               id="maxMarksInput" name="maxMarks" value="100" required>
                                    </div>
                                </div>

                                <div class="mb-3 p-2 rounded-3 border d-flex justify-content-between align-items-center"
                                     style="background: var(--bg-card-subtle); border-color: var(--border-color) !important;">
                                    <span class="small fw-semibold text-muted">Computed Preview:</span>
                                    <span id="liveGradePreview" class="fw-bold text-primary">--</span>
                                </div>

                                <div class="mb-3">
                                    <label for="marksRemarks" class="form-label">Remarks</label>
                                    <input type="text" class="form-control" id="marksRemarks" name="remarks" placeholder="Instructor note">
                                </div>

                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-check-lg me-1"></i>Save Marks
                                </button>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- Filter & Marks Table -->
                <div class="col-12 col-lg-8">
                    <div class="edu-card mb-3">
                        <div class="edu-card-body">
                            <form method="get" action="${pageContext.request.contextPath}/marks" class="row g-2 align-items-end">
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
                                    <label class="form-label">Exam Type</label>
                                    <select name="examType" class="form-select">
                                        <option value="">All Exams</option>
                                        <option value="INTERNAL" ${selectedExamType eq 'INTERNAL' ? 'selected' : ''}>INTERNAL</option>
                                        <option value="MIDTERM" ${selectedExamType eq 'MIDTERM' ? 'selected' : ''}>MIDTERM</option>
                                        <option value="FINAL" ${selectedExamType eq 'FINAL' ? 'selected' : ''}>FINAL</option>
                                    </select>
                                </div>
                                <div class="col-12 col-md-2">
                                    <button type="submit" class="btn btn-primary w-100">Filter</button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <div class="edu-card">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0">Academic Results</h2>
                            <a href="${pageContext.request.contextPath}/export?type=marks" class="btn btn-sm btn-outline-secondary">
                                <i class="bi bi-download me-1"></i>Export CSV
                            </a>
                        </div>
                        <div class="table-responsive">
                            <table class="table edu-table align-middle">
                                <thead>
                                <tr>
                                    <th>Student</th>
                                    <th>Subject</th>
                                    <th>Exam</th>
                                    <th>Marks</th>
                                    <th>%</th>
                                    <th>Grade</th>
                                    <th class="text-end">Action</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:choose>
                                    <c:when test="${empty marksList}">
                                        <tr>
                                            <td colspan="7" class="text-center py-4 text-muted">No marks recorded for these filters.</td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="m" items="${marksList}">
                                            <tr>
                                                <td>
                                                    <div class="fw-semibold"><c:out value="${m.studentName}"/></div>
                                                    <div class="small text-muted"><c:out value="${m.rollNumber}"/></div>
                                                </td>
                                                <td>
                                                    <div class="fw-semibold"><c:out value="${m.subjectCode}"/></div>
                                                    <div class="small text-muted"><c:out value="${m.subjectName}"/></div>
                                                </td>
                                                <td><span class="badge badge-soft-neutral"><c:out value="${m.examType}"/></span></td>
                                                <td class="fw-semibold"><c:out value="${m.marksObtained}"/> / <c:out value="${m.maxMarks}"/></td>
                                                <td><c:out value="${m.percentage}"/>%</td>
                                                <td>
                                                    <span class="badge ${m.grade eq 'F' ? 'badge-soft-danger' : 'badge-soft-success'} fw-bold">
                                                        <c:out value="${m.grade}"/>
                                                    </span>
                                                </td>
                                                <td class="text-end">
                                                    <button type="button"
                                                            class="btn btn-sm btn-outline-danger"
                                                            data-delete-trigger="true"
                                                            data-delete-url="${pageContext.request.contextPath}/marks"
                                                            data-delete-id="${m.markId}"
                                                            data-delete-name="${m.subjectCode} marks for ${m.studentName}">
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
