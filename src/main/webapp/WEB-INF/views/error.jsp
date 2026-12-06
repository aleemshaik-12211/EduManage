<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Error | EduManage</title>
    <%@ include file="/WEB-INF/components/head.jspf" %>
</head>
<body class="login-page">
    <div class="edu-card p-5 text-center" style="max-width: 520px; width: 100%;">
        <div class="stat-icon icon-amber mx-auto mb-3" style="width: 58px; height: 58px; font-size: 1.6rem;">
            <i class="bi bi-exclamation-octagon-fill"></i>
        </div>
        <h1 class="h4 fw-bold mb-2">Something went wrong</h1>
        <p class="text-muted small mb-4">
            <c:choose>
                <c:when test="${not empty pageContext.errorData.statusCode and pageContext.errorData.statusCode eq 404}">
                    The requested page could not be found.
                </c:when>
                <c:when test="${not empty exception}">
                    <c:out value="${exception.message}"/>
                </c:when>
                <c:otherwise>
                    An unexpected error occurred while processing your request. Please verify database connectivity and try again.
                </c:otherwise>
            </c:choose>
        </p>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary px-4">
            <i class="bi bi-house-fill me-1"></i>Return to Dashboard
        </a>
    </div>
    <%@ include file="/WEB-INF/components/scripts.jspf" %>
</body>
</html>
