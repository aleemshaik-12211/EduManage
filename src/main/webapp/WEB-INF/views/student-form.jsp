<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${isEdit ? 'Edit Student Profile' : 'Enroll New Student'}"/>
<c:set var="pageSubtitle" value="Complete academic, contact, and guardian information"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title><c:out value="${pageTitle}"/> | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <div class="mb-3">
                <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary btn-sm">
                    <i class="bi bi-arrow-left me-1"></i>Back to Students
                </a>
            </div>

            <div class="edu-card">
                <div class="edu-card-header">
                    <h2 class="h6 fw-bold mb-0">
                        <i class="bi bi-person-vcard-fill text-primary me-2"></i>
                        <c:out value="${isEdit ? 'Update Student Details' : 'Student Registration Form'}"/>
                    </h2>
                </div>
                <div class="edu-card-body">
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger" role="alert">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            <c:out value="${error}"/>
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/students" class="needs-validation" novalidate>
                        <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
                        <c:if test="${isEdit}">
                            <input type="hidden" name="studentId" value="${student.studentId}">
                        </c:if>

                        <div class="row g-3">
                            <div class="col-12 col-md-4">
                                <label for="rollNumber" class="form-label">Roll Number *</label>
                                <input type="text" class="form-control" id="rollNumber" name="rollNumber"
                                       value="<c:out value='${student.rollNumber}'/>" placeholder="EDU-2026-016" required>
                                <div class="invalid-feedback">Roll number is required.</div>
                            </div>

                            <div class="col-12 col-md-4">
                                <label for="firstName" class="form-label">First Name *</label>
                                <input type="text" class="form-control" id="firstName" name="firstName"
                                       value="<c:out value='${student.firstName}'/>" required>
                                <div class="invalid-feedback">First name is required.</div>
                            </div>

                            <div class="col-12 col-md-4">
                                <label for="lastName" class="form-label">Last Name *</label>
                                <input type="text" class="form-control" id="lastName" name="lastName"
                                       value="<c:out value='${student.lastName}'/>" required>
                                <div class="invalid-feedback">Last name is required.</div>
                            </div>

                            <div class="col-12 col-md-6">
                                <label for="email" class="form-label">Email Address *</label>
                                <input type="email" class="form-control" id="email" name="email"
                                       value="<c:out value='${student.email}'/>" placeholder="student@edumanage.edu" required>
                                <div class="invalid-feedback">Please provide a valid email address.</div>
                            </div>

                            <div class="col-12 col-md-6">
                                <label for="phone" class="form-label">Phone Number *</label>
                                <input type="text" class="form-control" id="phone" name="phone"
                                       value="<c:out value='${student.phone}'/>" placeholder="+1-555-0199" required>
                                <div class="invalid-feedback">Please enter a valid phone number.</div>
                            </div>

                            <div class="col-12 col-md-4">
                                <label for="dateOfBirth" class="form-label">Date of Birth *</label>
                                <input type="date" class="form-control" id="dateOfBirth" name="dateOfBirth"
                                       value="${student.dateOfBirth}" required>
                                <div class="invalid-feedback">Date of birth is required.</div>
                            </div>

                            <div class="col-12 col-md-4">
                                <label for="gender" class="form-label">Gender *</label>
                                <select id="gender" name="gender" class="form-select" required>
                                    <option value="">Select gender...</option>
                                    <option value="MALE" ${student.gender eq 'MALE' ? 'selected' : ''}>Male</option>
                                    <option value="FEMALE" ${student.gender eq 'FEMALE' ? 'selected' : ''}>Female</option>
                                    <option value="OTHER" ${student.gender eq 'OTHER' ? 'selected' : ''}>Other</option>
                                </select>
                                <div class="invalid-feedback">Please select gender.</div>
                            </div>

                            <div class="col-12 col-md-4">
                                <label for="enrollmentDate" class="form-label">Enrollment Date *</label>
                                <input type="date" class="form-control" id="enrollmentDate" name="enrollmentDate"
                                       value="${student.enrollmentDate}" required>
                                <div class="invalid-feedback">Enrollment date is required.</div>
                            </div>

                            <div class="col-12 col-md-4">
                                <label for="departmentId" class="form-label">Department *</label>
                                <select id="departmentId" name="departmentId" class="form-select" required>
                                    <option value="">Select department...</option>
                                    <c:forEach var="dept" items="${departments}">
                                        <option value="${dept.departmentId}" ${student.departmentId eq dept.departmentId ? 'selected' : ''}>
                                            <c:out value="${dept.departmentCode}"/> - <c:out value="${dept.departmentName}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Please select a department.</div>
                            </div>

                            <div class="col-12 col-md-4">
                                <label for="semester" class="form-label">Semester *</label>
                                <select id="semester" name="semester" class="form-select" required>
                                    <option value="">Select semester...</option>
                                    <c:forEach var="sem" begin="1" end="8">
                                        <option value="${sem}" ${student.semester eq sem ? 'selected' : ''}>Semester ${sem}</option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Please select semester.</div>
                            </div>

                            <div class="col-12 col-md-4">
                                <label for="status" class="form-label">Enrollment Status *</label>
                                <select id="status" name="status" class="form-select" required>
                                    <option value="ACTIVE" ${empty student.status or student.status eq 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                                    <option value="INACTIVE" ${student.status eq 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                                    <option value="GRADUATED" ${student.status eq 'GRADUATED' ? 'selected' : ''}>GRADUATED</option>
                                    <option value="SUSPENDED" ${student.status eq 'SUSPENDED' ? 'selected' : ''}>SUSPENDED</option>
                                </select>
                            </div>

                            <div class="col-12">
                                <label for="address" class="form-label">Residential Address *</label>
                                <input type="text" class="form-control" id="address" name="address"
                                       value="<c:out value='${student.address}'/>" required>
                                <div class="invalid-feedback">Address is required.</div>
                            </div>

                            <div class="col-12 col-md-6">
                                <label for="guardianName" class="form-label">Guardian Name</label>
                                <input type="text" class="form-control" id="guardianName" name="guardianName"
                                       value="<c:out value='${student.guardianName}'/>">
                            </div>

                            <div class="col-12 col-md-6">
                                <label for="guardianPhone" class="form-label">Guardian Phone</label>
                                <input type="text" class="form-control" id="guardianPhone" name="guardianPhone"
                                       value="<c:out value='${student.guardianPhone}'/>">
                            </div>
                        </div>

                        <div class="mt-4 d-flex justify-content-end gap-2">
                            <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary">Cancel</a>
                            <button type="submit" class="btn btn-primary px-4">
                                <i class="bi bi-check-lg me-1"></i>
                                <c:out value="${isEdit ? 'Save Changes' : 'Enroll Student'}"/>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </main>
    </div>
</div>

<%@ include file="/WEB-INF/components/toast.jspf" %>
<%@ include file="/WEB-INF/components/scripts.jspf" %>
</body>
</html>
