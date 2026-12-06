<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Executive Dashboard"/>
<c:set var="pageSubtitle" value="Real-time academic telemetry and enrollment insights"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Dashboard | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <!-- KPI Summary Row -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="edu-card stat-card h-100">
                        <div>
                            <div class="stat-label">Total Students</div>
                            <div class="stat-value"><c:out value="${stats.totalStudents}"/></div>
                            <div class="stat-meta"><c:out value="${stats.activeStudents}"/> currently active</div>
                        </div>
                        <span class="stat-icon icon-indigo"><i class="bi bi-people-fill"></i></span>
                    </div>
                </div>

                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="edu-card stat-card h-100">
                        <div>
                            <div class="stat-label">Departments</div>
                            <div class="stat-value"><c:out value="${stats.totalDepartments}"/></div>
                            <div class="stat-meta"><c:out value="${stats.totalSubjects}"/> active subjects</div>
                        </div>
                        <span class="stat-icon icon-sky"><i class="bi bi-building-fill"></i></span>
                    </div>
                </div>

                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="edu-card stat-card h-100">
                        <div>
                            <div class="stat-label">Attendance Rate</div>
                            <div class="stat-value"><c:out value="${stats.attendanceRate}"/>%</div>
                            <div class="stat-meta">Present &amp; late vs total logs</div>
                        </div>
                        <span class="stat-icon icon-emerald"><i class="bi bi-calendar2-check-fill"></i></span>
                    </div>
                </div>

                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="edu-card stat-card h-100">
                        <div>
                            <div class="stat-label">Average Score</div>
                            <div class="stat-value"><c:out value="${stats.averageMarksPercentage}"/>%</div>
                            <div class="stat-meta">Across recorded examinations</div>
                        </div>
                        <span class="stat-icon icon-amber"><i class="bi bi-award-fill"></i></span>
                    </div>
                </div>
            </div>

            <!-- Charts Row 1 -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-lg-8">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <div>
                                <h2 class="h6 fw-bold mb-0">Students by Department</h2>
                                <span class="text-muted small">Live enrollment headcount per academic unit</span>
                            </div>
                        </div>
                        <div class="edu-card-body">
                            <div style="height: 280px;">
                                <canvas id="deptEnrollmentChart"></canvas>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-12 col-lg-4">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <div>
                                <h2 class="h6 fw-bold mb-0">Attendance Breakdown</h2>
                                <span class="text-muted small">Overall session distribution</span>
                            </div>
                        </div>
                        <div class="edu-card-body">
                            <div style="height: 280px;">
                                <canvas id="attendanceBreakdownChart"></canvas>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Charts Row 2 -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-lg-6">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <div>
                                <h2 class="h6 fw-bold mb-0">Average Marks by Department</h2>
                                <span class="text-muted small">Mean examination percentage</span>
                            </div>
                        </div>
                        <div class="edu-card-body">
                            <div style="height: 250px;">
                                <canvas id="avgMarksDeptChart"></canvas>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-12 col-lg-6">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <div>
                                <h2 class="h6 fw-bold mb-0">Grade Distribution</h2>
                                <span class="text-muted small">Frequency of computed letter grades</span>
                            </div>
                        </div>
                        <div class="edu-card-body">
                            <div style="height: 250px;">
                                <canvas id="gradeDistributionChart"></canvas>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Recent Enrollments -->
            <div class="edu-card">
                <div class="edu-card-header">
                    <div>
                        <h2 class="h6 fw-bold mb-0">Recent Student Enrollments</h2>
                        <span class="text-muted small">Latest 5 students added to edumanage_db</span>
                    </div>
                    <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary btn-sm">
                        View All Students <i class="bi bi-arrow-right ms-1"></i>
                    </a>
                </div>
                <div class="table-responsive">
                    <table class="table edu-table align-middle">
                        <thead>
                        <tr>
                            <th>Roll No.</th>
                            <th>Student</th>
                            <th>Department</th>
                            <th>Semester</th>
                            <th>Status</th>
                            <th class="text-end">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
                            <c:when test="${empty stats.recentStudents}">
                                <tr>
                                    <td colspan="6" class="text-center py-4 text-muted">No students found.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="student" items="${stats.recentStudents}">
                                    <tr>
                                        <td class="fw-semibold"><c:out value="${student.rollNumber}"/></td>
                                        <td>
                                            <div class="d-flex align-items-center gap-2">
                                                <span class="avatar-pill"><c:out value="${student.initials}"/></span>
                                                <div>
                                                    <div class="fw-semibold"><c:out value="${student.fullName}"/></div>
                                                    <div class="small text-muted"><c:out value="${student.email}"/></div>
                                                </div>
                                            </div>
                                        </td>
                                        <td><span class="badge badge-soft-neutral"><c:out value="${student.departmentCode}"/></span></td>
                                        <td>Sem <c:out value="${student.semester}"/></td>
                                        <td>
                                            <span class="badge ${student.status eq 'ACTIVE' ? 'badge-soft-success' : (student.status eq 'GRADUATED' ? 'badge-soft-info' : 'badge-soft-warning')}">
                                                <c:out value="${student.status}"/>
                                            </span>
                                        </td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/students?action=view&id=${student.studentId}"
                                               class="btn btn-sm btn-outline-secondary">
                                                Profile
                                            </a>
                                        </td>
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

<script id="dashboardChartData" type="application/json">
{
  "deptLabels": ${deptLabelsJson},
  "deptCounts": ${deptCountsJson},
  "attLabels": ${attLabelsJson},
  "attCounts": ${attCountsJson},
  "avgMarksLabels": ${avgMarksLabelsJson},
  "avgMarksValues": ${avgMarksValuesJson},
  "gradeLabels": ${gradeLabelsJson},
  "gradeCounts": ${gradeCountsJson}
}
</script>
<%@ include file="/WEB-INF/components/toast.jspf" %>
<%@ include file="/WEB-INF/components/scripts.jspf" %>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/charts.js"></script>
</body>
</html>
