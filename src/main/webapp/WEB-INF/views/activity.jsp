<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Audit Trail"/>
<c:set var="pageSubtitle" value="Real-time administrative activity and compliance log"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Audit Trail | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/components/sidebar.jspf" %>

    <div class="main-wrapper">
        <%@ include file="/WEB-INF/components/navbar.jspf" %>

        <main class="workspace-content">
            <div class="edu-card mb-3">
                <div class="edu-card-body">
                    <form method="get" action="${pageContext.request.contextPath}/activity" class="row g-2 align-items-end">
                        <div class="col-12 col-md-5 col-lg-4">
                            <label for="actionType" class="form-label">Filter by Action Type</label>
                            <select id="actionType" name="actionType" class="form-select">
                                <option value="">All Events</option>
                                <option value="LOGIN" ${selectedActionType eq 'LOGIN' ? 'selected' : ''}>LOGIN</option>
                                <option value="CREATE_STUDENT" ${selectedActionType eq 'CREATE_STUDENT' ? 'selected' : ''}>CREATE_STUDENT</option>
                                <option value="UPDATE_STUDENT" ${selectedActionType eq 'UPDATE_STUDENT' ? 'selected' : ''}>UPDATE_STUDENT</option>
                                <option value="DELETE_STUDENT" ${selectedActionType eq 'DELETE_STUDENT' ? 'selected' : ''}>DELETE_STUDENT</option>
                                <option value="BULK_ATTENDANCE" ${selectedActionType eq 'BULK_ATTENDANCE' ? 'selected' : ''}>BULK_ATTENDANCE</option>
                                <option value="SAVE_ATTENDANCE" ${selectedActionType eq 'SAVE_ATTENDANCE' ? 'selected' : ''}>SAVE_ATTENDANCE</option>
                                <option value="SAVE_MARKS" ${selectedActionType eq 'SAVE_MARKS' ? 'selected' : ''}>SAVE_MARKS</option>
                                <option value="CREATE_DEPARTMENT" ${selectedActionType eq 'CREATE_DEPARTMENT' ? 'selected' : ''}>CREATE_DEPARTMENT</option>
                                <option value="EXPORT_CSV" ${selectedActionType eq 'EXPORT_CSV' ? 'selected' : ''}>EXPORT_CSV</option>
                            </select>
                        </div>
                        <div class="col-12 col-md-4 col-lg-3 d-flex gap-2">
                            <button type="submit" class="btn btn-primary">Filter Logs</button>
                            <a href="${pageContext.request.contextPath}/activity" class="btn btn-outline-secondary">Reset</a>
                        </div>
                    </form>
                </div>
            </div>

            <div class="edu-card">
                <div class="edu-card-header">
                    <h2 class="h6 fw-bold mb-0"><i class="bi bi-journal-text text-primary me-2"></i>Recent Activity Events</h2>
                    <span class="badge badge-soft-neutral"><c:out value="${logs.size()}"/> entries</span>
                </div>
                <div class="table-responsive">
                    <table class="table edu-table align-middle">
                        <thead>
                        <tr>
                            <th>Timestamp</th>
                            <th>Action</th>
                            <th>Entity</th>
                            <th>Description</th>
                            <th>Admin</th>
                            <th>IP</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
                            <c:when test="${empty logs}">
                                <tr>
                                    <td colspan="6" class="text-center py-4 text-muted">No activity logs found.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="log" items="${logs}">
                                    <tr>
                                        <td class="small text-nowrap text-muted"><c:out value="${log.createdAt}"/></td>
                                        <td>
                                            <span class="badge ${log.actionType.startsWith('DELETE') ? 'badge-soft-danger' : (log.actionType eq 'LOGIN' ? 'badge-soft-info' : 'badge-soft-success')}">
                                                <c:out value="${log.actionType}"/>
                                            </span>
                                        </td>
                                        <td class="small fw-semibold"><c:out value="${log.entityType}"/></td>
                                        <td class="small"><c:out value="${log.description}"/></td>
                                        <td class="small"><c:out value="${empty log.adminUsername ? 'System' : log.adminUsername}"/></td>
                                        <td class="small text-muted"><c:out value="${empty log.ipAddress ? '—' : log.ipAddress}"/></td>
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

<%@ include file="/WEB-INF/components/toast.jspf" %>
<%@ include file="/WEB-INF/components/scripts.jspf" %>
</body>
</html>

