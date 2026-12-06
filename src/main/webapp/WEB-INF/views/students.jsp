<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Students Directory"/>
<c:set var="pageSubtitle" value="Search, filter, sort, enroll, and manage student profiles"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Students | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <!-- Search & Filter Bar -->
            <div class="edu-card mb-4">
                <div class="edu-card-body">
                    <form method="get" action="${pageContext.request.contextPath}/students" class="row g-3 align-items-end">
                        <div class="col-12 col-md-4 col-lg-3">
                            <label for="keyword" class="form-label">Search</label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="bi bi-search"></i></span>
                                <input type="text" id="keyword" name="keyword" class="form-control"
                                       placeholder="Name, roll no, or email"
                                       value="<c:out value='${keyword}'/>">
                            </div>
                        </div>

                        <div class="col-6 col-md-3 col-lg-2">
                            <label for="departmentId" class="form-label">Department</label>
                            <select id="departmentId" name="departmentId" class="form-select">
                                <option value="">All Departments</option>
                                <c:forEach var="dept" items="${departments}">
                                    <option value="${dept.departmentId}" ${selectedDepartmentId eq dept.departmentId ? 'selected' : ''}>
                                        <c:out value="${dept.departmentCode}"/> - <c:out value="${dept.departmentName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="col-6 col-md-2 col-lg-2">
                            <label for="semester" class="form-label">Semester</label>
                            <select id="semester" name="semester" class="form-select">
                                <option value="">All</option>
                                <c:forEach var="sem" begin="1" end="8">
                                    <option value="${sem}" ${selectedSemester eq sem ? 'selected' : ''}>Semester ${sem}</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="col-6 col-md-3 col-lg-2">
                            <label for="status" class="form-label">Status</label>
                            <select id="status" name="status" class="form-select">
                                <option value="">All Statuses</option>
                                <option value="ACTIVE" ${selectedStatus eq 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                                <option value="INACTIVE" ${selectedStatus eq 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                                <option value="GRADUATED" ${selectedStatus eq 'GRADUATED' ? 'selected' : ''}>GRADUATED</option>
                                <option value="SUSPENDED" ${selectedStatus eq 'SUSPENDED' ? 'selected' : ''}>SUSPENDED</option>
                            </select>
                        </div>

                        <div class="col-6 col-md-4 col-lg-3 d-flex gap-2">
                            <button type="submit" class="btn btn-primary flex-grow-1">
                                <i class="bi bi-funnel-fill me-1"></i>Filter
                            </button>
                            <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary" title="Reset filters">
                                <i class="bi bi-arrow-counterclockwise"></i>
                            </a>
                        </div>
                    </form>
                </div>
            </div>

            <!-- Students Table Card -->
            <div class="edu-card">
                <div class="edu-card-header">
                    <div>
                        <h2 class="h6 fw-bold mb-0">
                            Enrolled Students
                            <span class="badge badge-soft-neutral ms-2"><c:out value="${pageResult.totalItems}"/> total</span>
                        </h2>
                    </div>
                    <div class="d-flex flex-wrap gap-2">
                        <c:url var="exportStudentsUrl" value="/export">
                            <c:param name="type" value="students"/>
                            <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                            <c:if test="${not empty selectedDepartmentId}"><c:param name="departmentId" value="${selectedDepartmentId}"/></c:if>
                            <c:if test="${not empty selectedSemester}"><c:param name="semester" value="${selectedSemester}"/></c:if>
                            <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                        </c:url>
                        <a href="${exportStudentsUrl}" class="btn btn-outline-secondary btn-sm">
                            <i class="bi bi-download me-1"></i>Export CSV
                        </a>
                        <a href="${pageContext.request.contextPath}/students?action=new" class="btn btn-primary btn-sm">
                            <i class="bi bi-person-plus-fill me-1"></i>New Student
                        </a>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table edu-table align-middle">
                        <thead>
                        <tr>
                            <th>
                                <c:url var="sortRollUrl" value="/students">
                                    <c:param name="sortBy" value="roll_number"/>
                                    <c:param name="sortDir" value="${sortBy eq 'roll_number' and sortDir eq 'ASC' ? 'DESC' : 'ASC'}"/>
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                                    <c:if test="${not empty selectedDepartmentId}"><c:param name="departmentId" value="${selectedDepartmentId}"/></c:if>
                                    <c:if test="${not empty selectedSemester}"><c:param name="semester" value="${selectedSemester}"/></c:if>
                                    <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                                </c:url>
                                <a href="${sortRollUrl}" class="text-decoration-none text-reset">
                                    Roll No. <i class="bi bi-arrow-down-up small"></i>
                                </a>
                            </th>
                            <th>
                                <c:url var="sortNameUrl" value="/students">
                                    <c:param name="sortBy" value="name"/>
                                    <c:param name="sortDir" value="${sortBy eq 'name' and sortDir eq 'ASC' ? 'DESC' : 'ASC'}"/>
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                                    <c:if test="${not empty selectedDepartmentId}"><c:param name="departmentId" value="${selectedDepartmentId}"/></c:if>
                                    <c:if test="${not empty selectedSemester}"><c:param name="semester" value="${selectedSemester}"/></c:if>
                                    <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                                </c:url>
                                <a href="${sortNameUrl}" class="text-decoration-none text-reset">
                                    Student <i class="bi bi-arrow-down-up small"></i>
                                </a>
                            </th>
                            <th>Department</th>
                            <th>
                                <c:url var="sortSemUrl" value="/students">
                                    <c:param name="sortBy" value="semester"/>
                                    <c:param name="sortDir" value="${sortBy eq 'semester' and sortDir eq 'ASC' ? 'DESC' : 'ASC'}"/>
                                    <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                                    <c:if test="${not empty selectedDepartmentId}"><c:param name="departmentId" value="${selectedDepartmentId}"/></c:if>
                                    <c:if test="${not empty selectedSemester}"><c:param name="semester" value="${selectedSemester}"/></c:if>
                                    <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                                </c:url>
                                <a href="${sortSemUrl}" class="text-decoration-none text-reset">
                                    Semester <i class="bi bi-arrow-down-up small"></i>
                                </a>
                            </th>
                            <th>Phone</th>
                            <th>Status</th>
                            <th class="text-end">Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
                            <c:when test="${empty pageResult.items}">
                                <tr>
                                    <td colspan="7" class="text-center py-5 text-muted">
                                        <i class="bi bi-inbox fs-2 d-block mb-2"></i>
                                        No students match your current filter criteria.
                                    </td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="student" items="${pageResult.items}">
                                    <tr>
                                        <td class="fw-semibold"><c:out value="${student.rollNumber}"/></td>
                                        <td>
                                            <div class="d-flex align-items-center gap-2">
                                                <span class="avatar-pill"><c:out value="${student.initials}"/></span>
                                                <div>
                                                    <a href="${pageContext.request.contextPath}/students?action=view&id=${student.studentId}"
                                                       class="fw-semibold text-decoration-none text-reset">
                                                        <c:out value="${student.fullName}"/>
                                                    </a>
                                                    <div class="small text-muted"><c:out value="${student.email}"/></div>
                                                </div>
                                            </div>
                                        </td>
                                        <td>
                                            <span class="badge badge-soft-neutral"><c:out value="${student.departmentCode}"/></span>
                                        </td>
                                        <td>Sem <c:out value="${student.semester}"/></td>
                                        <td class="small"><c:out value="${student.phone}"/></td>
                                        <td>
                                            <span class="badge ${student.status eq 'ACTIVE' ? 'badge-soft-success' : (student.status eq 'GRADUATED' ? 'badge-soft-info' : (student.status eq 'SUSPENDED' ? 'badge-soft-danger' : 'badge-soft-warning'))}">
                                                <c:out value="${student.status}"/>
                                            </span>
                                        </td>
                                        <td class="text-end text-nowrap">
                                            <a href="${pageContext.request.contextPath}/students?action=view&id=${student.studentId}"
                                               class="btn btn-sm btn-outline-secondary" title="View Profile">
                                                <i class="bi bi-eye"></i>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/students?action=edit&id=${student.studentId}"
                                               class="btn btn-sm btn-outline-secondary" title="Edit Student">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                            <button type="button"
                                                    class="btn btn-sm btn-outline-danger"
                                                    title="Delete Student"
                                                    data-delete-trigger="true"
                                                    data-delete-url="${pageContext.request.contextPath}/students"
                                                    data-delete-id="${student.studentId}"
                                                    data-delete-name="${student.fullName} (${student.rollNumber})">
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

                <!-- Pagination -->
                <c:if test="${pageResult.totalPages > 1}">
                    <div class="edu-card-header border-top border-bottom-0">
                        <div class="small text-muted">
                            Page <c:out value="${pageResult.currentPage}"/> of <c:out value="${pageResult.totalPages}"/>
                        </div>
                        <nav aria-label="Student pagination">
                            <ul class="pagination pagination-sm mb-0">
                                <c:forEach var="p" begin="1" end="${pageResult.totalPages}">
                                    <c:url var="pageUrl" value="/students">
                                        <c:param name="page" value="${p}"/>
                                        <c:param name="sortBy" value="${sortBy}"/>
                                        <c:param name="sortDir" value="${sortDir}"/>
                                        <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                                        <c:if test="${not empty selectedDepartmentId}"><c:param name="departmentId" value="${selectedDepartmentId}"/></c:if>
                                        <c:if test="${not empty selectedSemester}"><c:param name="semester" value="${selectedSemester}"/></c:if>
                                        <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                                    </c:url>
                                    <li class="page-item ${p eq pageResult.currentPage ? 'active' : ''}">
                                        <a class="page-link" href="${pageUrl}">${p}</a>
                                    </li>
                                </c:forEach>
                            </ul>
                        </nav>
                    </div>
                </c:if>
            </div>
        </main>
    </div>
</div>

<%@ include file="/WEB-INF/components/delete-modal.jspf" %>
<%@ include file="/WEB-INF/components/toast.jspf" %>
<%@ include file="/WEB-INF/components/scripts.jspf" %>
</body>
</html>
