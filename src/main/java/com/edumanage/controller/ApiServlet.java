package com.edumanage.controller;

import com.edumanage.dao.DashboardDAO;
import com.edumanage.model.DashboardStats;
import com.edumanage.model.PageResult;
import com.edumanage.model.Student;
import com.edumanage.service.StudentService;
import com.edumanage.util.DBConnection;
import com.edumanage.util.ValidationUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * Lightweight REST JSON endpoints for system health telemetry, dashboard metrics, and student search.
 */
@WebServlet("/api/*")
public class ApiServlet extends BaseServlet {
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || "/health".equalsIgnoreCase(pathInfo)) {
            writeHealthJson(resp);
            return;
        }
        if ("/dashboard".equalsIgnoreCase(pathInfo)) {
            writeDashboardJson(resp);
            return;
        }
        if ("/students".equalsIgnoreCase(pathInfo)) {
            writeStudentsJson(req, resp);
            return;
        }

        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        try (PrintWriter out = resp.getWriter()) {
            out.write("{\"error\":\"Unknown API endpoint\"}");
        }
    }

    private void writeHealthJson(HttpServletResponse resp) throws IOException {
        Map<String, Object> health = DBConnection.getHealthSnapshot();
        boolean up = Boolean.TRUE.equals(health.get("databaseConnected"));
        resp.setStatus(up ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);

        StringBuilder json = new StringBuilder();
        json.append('{');
        json.append("\"status\":").append(jsonStr(up ? "UP" : "DOWN"));
        for (Map.Entry<String, Object> entry : health.entrySet()) {
            json.append(',').append(jsonStr(entry.getKey())).append(':');
            Object val = entry.getValue();
            if (val instanceof Number || val instanceof Boolean) {
                json.append(val);
            } else {
                json.append(jsonStr(val != null ? val.toString() : null));
            }
        }
        json.append('}');

        try (PrintWriter out = resp.getWriter()) {
            out.write(json.toString());
        }
    }

    private void writeDashboardJson(HttpServletResponse resp) throws IOException {
        DashboardStats stats = dashboardDAO.fetchDashboardStats();
        String json = "{"
                + "\"totalStudents\":" + stats.getTotalStudents() + ","
                + "\"activeStudents\":" + stats.getActiveStudents() + ","
                + "\"totalDepartments\":" + stats.getTotalDepartments() + ","
                + "\"totalSubjects\":" + stats.getTotalSubjects() + ","
                + "\"attendanceRate\":" + stats.getAttendanceRate() + ","
                + "\"averageMarksPercentage\":" + stats.getAverageMarksPercentage()
                + "}";
        try (PrintWriter out = resp.getWriter()) {
            out.write(json);
        }
    }

    private void writeStudentsJson(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = ValidationUtil.trimToNull(req.getParameter("q"));
        PageResult<Student> page = studentService.searchStudents(q, null, null, null, "roll_number", "ASC", 1, 15);
        StringBuilder sb = new StringBuilder();
        sb.append("{\"total\":").append(page.getTotalItems()).append(",\"students\":[");
        for (int i = 0; i < page.getItems().size(); i++) {
            Student s = page.getItems().get(i);
            if (i > 0) sb.append(',');
            sb.append('{')
                    .append("\"id\":").append(s.getStudentId()).append(',')
                    .append("\"rollNumber\":").append(jsonStr(s.getRollNumber())).append(',')
                    .append("\"name\":").append(jsonStr(s.getFullName())).append(',')
                    .append("\"email\":").append(jsonStr(s.getEmail())).append(',')
                    .append("\"department\":").append(jsonStr(s.getDepartmentCode())).append(',')
                    .append("\"semester\":").append(s.getSemester()).append(',')
                    .append("\"status\":").append(jsonStr(s.getStatus()))
                    .append('}');
        }
        sb.append("]}");
        try (PrintWriter out = resp.getWriter()) {
            out.write(sb.toString());
        }
    }

    private String jsonStr(String value) {
        if (value == null) {
            return "null";
        }
        String escaped = value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
        return "\"" + escaped + "\"";
    }
}

