package com.edumanage.controller;

import com.edumanage.dao.DashboardDAO;
import com.edumanage.model.DashboardStats;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Loads live database analytics and forwards to the executive dashboard view.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        consumeFlashMessages(req);
        DashboardStats stats = dashboardDAO.fetchDashboardStats();

        req.setAttribute("stats", stats);
        req.setAttribute("deptLabelsJson", toJsonStringArray(stats.getStudentsByDepartment().keySet()));
        req.setAttribute("deptCountsJson", toJsonNumberArray(stats.getStudentsByDepartment().values()));
        req.setAttribute("attLabelsJson", toJsonStringArray(stats.getAttendanceBreakdown().keySet()));
        req.setAttribute("attCountsJson", toJsonNumberArray(stats.getAttendanceBreakdown().values()));
        req.setAttribute("avgMarksLabelsJson", toJsonStringArray(stats.getAvgMarksByDepartment().keySet()));
        req.setAttribute("avgMarksValuesJson", toJsonNumberArray(stats.getAvgMarksByDepartment().values()));
        req.setAttribute("gradeLabelsJson", toJsonStringArray(stats.getGradeDistribution().keySet()));
        req.setAttribute("gradeCountsJson", toJsonNumberArray(stats.getGradeDistribution().values()));
        req.setAttribute("activeNav", "dashboard");

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }

    private String toJsonStringArray(Iterable<String> items) {
        List<String> escaped = new ArrayList<>();
        for (String item : items) {
            String safe = item == null ? "" : item.replace("\\", "\\\\").replace("\"", "\\\"");
            escaped.add("\"" + safe + "\"");
        }
        return "[" + String.join(",", escaped) + "]";
    }

    private String toJsonNumberArray(Iterable<? extends Number> numbers) {
        List<String> parts = new ArrayList<>();
        for (Number n : numbers) {
            parts.add(n == null ? "0" : n.toString());
        }
        return "[" + String.join(",", parts) + "]";
    }
}
