<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Departments & Subjects"/>
<c:set var="pageSubtitle" value="Manage academic departments, heads, and curriculum subjects"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Departments | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <div class="row g-3 mb-4">
                <!-- Department Form -->
                <div class="col-12 col-lg-4">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0">
                                <i class="bi bi-building-add text-primary me-2"></i>
                                <c:out value="${not empty editDepartment ? 'Edit Department' : 'Add Department'}"/>
                            </h2>
                            <c:if test="${not empty editDepartment}">
                                <a href="${pageContext.request.contextPath}/departments" class="btn btn-sm btn-outline-secondary">Cancel</a>
                            </c:if>
                        </div>
                        <div class="edu-card-body">
                            <form method="post" action="${pageContext.request.contextPath}/departments" class="needs-validation" novalidate>
                                <input type="hidden" name="action" value="${not empty editDepartment ? 'update' : 'create'}">
                                <c:if test="${not empty editDepartment}">
                                    <input type="hidden" name="departmentId" value="${editDepartment.departmentId}">
                                </c:if>

                                <div class="mb-3">
                                    <label for="departmentCode" class="form-label">Department Code *</label>
                                    <input type="text" class="form-control" id="departmentCode" name="departmentCode"
                                           value="<c:out value='${editDepartment.departmentCode}'/>" placeholder="e.g. AI" required>
                                    <div class="invalid-feedback">Department code is required.</div>
                                </div>

                                <div class="mb-3">
                                    <label for="departmentName" class="form-label">Department Name *</label>
                                    <input type="text" class="form-control" id="departmentName" name="departmentName"
                                           value="<c:out value='${editDepartment.departmentName}'/>" placeholder="Artificial Intelligence" required>
                                    <div class="invalid-feedback">Department name is required.</div>
                                </div>

                                <div class="mb-3">
                                    <label for="headOfDepartment" class="form-label">Head of Department *</label>
                                    <input type="text" class="form-control" id="headOfDepartment" name="headOfDepartment"
                                           value="<c:out value='${editDepartment.headOfDepartment}'/>" placeholder="Prof. Ada Lovelace" required>
                                    <div class="invalid-feedback">Head of department is required.</div>
                                </div>

                                <div class="mb-3">
                                    <label for="description" class="form-label">Description</label>
                                    <textarea class="form-control" id="description" name="description" rows="2"><c:out value="${editDepartment.description}"/></textarea>
                                </div>

                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-check-lg me-1"></i>
                                    <c:out value="${not empty editDepartment ? 'Update Department' : 'Create Department'}"/>
                                </button>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- Departments Table -->
                <div class="col-12 col-lg-8">
                    <div class="edu-card h-100">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0">Academic Departments</h2>
                            <span class="badge badge-soft-neutral"><c:out value="${departments.size()}"/> units</span>
                        </div>
                        <div class="table-responsive">
                            <table class="table edu-table align-middle">
                                <thead>
                                <tr>
                                    <th>Code</th>
                                    <th>Department</th>
                                    <th>Head</th>
                                    <th>Students</th>
                                    <th>Subjects</th>
                                    <th class="text-end">Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="dept" items="${departments}">
                                    <tr>
                                        <td><span class="badge badge-soft-neutral fw-bold"><c:out value="${dept.departmentCode}"/></span></td>
                                        <td>
                                            <div class="fw-semibold"><c:out value="${dept.departmentName}"/></div>
                                            <div class="small text-muted text-truncate" style="max-width: 240px;">
                                                <c:out value="${dept.description}"/>
                                            </div>
                                        </td>
                                        <td class="small"><c:out value="${dept.headOfDepartment}"/></td>
                                        <td><span class="badge badge-soft-success"><c:out value="${dept.studentCount}"/></span></td>
                                        <td><span class="badge badge-soft-info"><c:out value="${dept.subjectCount}"/></span></td>
                                        <td class="text-end text-nowrap">
                                            <a href="${pageContext.request.contextPath}/departments?editId=${dept.departmentId}"
                                               class="btn btn-sm btn-outline-secondary" title="Edit">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                            <button type="button"
                                                    class="btn btn-sm btn-outline-danger"
                                                    title="Delete"
                                                    data-delete-trigger="true"
                                                    data-delete-url="${pageContext.request.contextPath}/departments"
                                                    data-delete-id="${dept.departmentId}"
                                                    data-delete-name="${dept.departmentName}">
                                                <i class="bi bi-trash3"></i>
                                            </button>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Subjects Section -->
            <div class="row g-3">
                <div class="col-12 col-lg-4">
                    <div class="edu-card">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0"><i class="bi bi-journal-plus text-primary me-2"></i>Add Subject</h2>
                        </div>
                        <div class="edu-card-body">
                            <form method="post" action="${pageContext.request.contextPath}/departments" class="needs-validation" novalidate>
                                <input type="hidden" name="action" value="createSubject">

                                <div class="mb-2">
                                    <label for="subjectCode" class="form-label">Subject Code *</label>
                                    <input type="text" class="form-control" id="subjectCode" name="subjectCode" placeholder="CS601" required>
                                </div>
                                <div class="mb-2">
                                    <label for="subjectName" class="form-label">Subject Name *</label>
                                    <input type="text" class="form-control" id="subjectName" name="subjectName" placeholder="Distributed Systems" required>
                                </div>
                                <div class="mb-2">
                                    <label for="subjDeptId" class="form-label">Department *</label>
                                    <select id="subjDeptId" name="departmentId" class="form-select" required>
                                        <option value="">Select department...</option>
                                        <c:forEach var="dept" items="${departments}">
                                            <option value="${dept.departmentId}"><c:out value="${dept.departmentCode}"/> - <c:out value="${dept.departmentName}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="row g-2 mb-3">
                                    <div class="col-4">
                                        <label for="subjSem" class="form-label">Sem *</label>
                                        <input type="number" class="form-control" id="subjSem" name="semester" min="1" max="8" value="3" required>
                                    </div>
                                    <div class="col-4">
                                        <label for="subjCredits" class="form-label">Credits *</label>
                                        <input type="number" class="form-control" id="subjCredits" name="credits" min="1" max="10" value="4" required>
                                    </div>
                                    <div class="col-4">
                                        <label for="subjMax" class="form-label">Max *</label>
                                        <input type="number" class="form-control" id="subjMax" name="maxMarks" min="10" max="500" value="100" required>
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-plus-lg me-1"></i>Add Subject
                                </button>
                            </form>
                        </div>
                    </div>
                </div>

                <div class="col-12 col-lg-8">
                    <div class="edu-card">
                        <div class="edu-card-header">
                            <h2 class="h6 fw-bold mb-0">Curriculum Subjects</h2>
                            <span class="badge badge-soft-neutral"><c:out value="${subjects.size()}"/> subjects</span>
                        </div>
                        <div class="table-responsive">
                            <table class="table edu-table align-middle">
                                <thead>
                                <tr>
                                    <th>Code</th>
                                    <th>Subject</th>
                                    <th>Department</th>
                                    <th>Semester</th>
                                    <th>Credits</th>
                                    <th>Max Marks</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="sub" items="${subjects}">
                                    <tr>
                                        <td class="fw-semibold"><c:out value="${sub.subjectCode}"/></td>
                                        <td><c:out value="${sub.subjectName}"/></td>
                                        <td><span class="badge badge-soft-neutral"><c:out value="${sub.departmentCode}"/></span></td>
                                        <td>Sem <c:out value="${sub.semester}"/></td>
                                        <td><c:out value="${sub.credits}"/></td>
                                        <td><c:out value="${sub.maxMarks}"/></td>
                                    </tr>
                                </c:forEach>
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
