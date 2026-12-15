package com.edumanage.controller;

import com.edumanage.dao.DashboardDAO;
import com.edumanage.service.DepartmentService;
import com.edumanage.service.ReportService;
import com.edumanage.service.SubjectService;
import com.edumanage.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.time.LocalDate;

/**
 * Renders the Reports Center and streams CSV exports for students, attendance, and marks.
 */
@WebServlet(urlPatterns = {"/reports", "/export"})
public class ReportExportServlet extends BaseServlet {
    private final ReportService reportService = new ReportService();
    private final DepartmentService departmentService = new DepartmentService();
    private final SubjectService subjectService = new SubjectService();
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String servletPath = req.getServletPath();
        if ("/export".equals(servletPath)) {
            handleCsvExport(req, resp);
            return;
        }

        consumeFlashMessages(req);
        req.setAttribute("activeNav", "reports");
        req.setAttribute("stats", dashboardDAO.fetchDashboardStats());
        req.setAttribute("departments", departmentService.getAllDepartmentsWithCounts());
        req.setAttribute("subjects", subjectService.getAllSubjects());
        req.getRequestDispatcher("/WEB-INF/views/reports.jsp").forward(req, resp);
    }

    private void handleCsvExport(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String type = ValidationUtil.trimToNull(req.getParameter("type"));
        if (type == null) {
            type = "students";
        }

        String csvContent;
        String filePrefix;

        if ("attendance".equalsIgnoreCase(type)) {
            Integer studentId = ValidationUtil.parseIntOrNull(req.getParameter("studentId"));
            Integer subjectId = ValidationUtil.parseIntOrNull(req.getParameter("subjectId"));
            Date date = ValidationUtil.parseDateOrNull(req.getParameter("date"));
            String status = ValidationUtil.trimToNull(req.getParameter("status"));
            csvContent = reportService.exportAttendanceCsv(studentId, subjectId, date, status);
            filePrefix = "edumanage-attendance";
        } else if ("marks".equalsIgnoreCase(type)) {
            Integer studentId = ValidationUtil.parseIntOrNull(req.getParameter("studentId"));
            Integer subjectId = ValidationUtil.parseIntOrNull(req.getParameter("subjectId"));
            String examType = ValidationUtil.trimToNull(req.getParameter("examType"));
            csvContent = reportService.exportMarksCsv(studentId, subjectId, examType);
            filePrefix = "edumanage-marks";
        } else {
            String keyword = ValidationUtil.trimToNull(req.getParameter("keyword"));
            Integer departmentId = ValidationUtil.parseIntOrNull(req.getParameter("departmentId"));
            Integer semester = ValidationUtil.parseIntOrNull(req.getParameter("semester"));
            String status = ValidationUtil.trimToNull(req.getParameter("status"));
            csvContent = reportService.exportStudentsCsv(keyword, departmentId, semester, status);
            filePrefix = "edumanage-students";
        }

        String filename = filePrefix + "-" + LocalDate.now() + ".csv";
        audit(req, "EXPORT_CSV", "REPORT", "Exported " + filename);
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        try (PrintWriter writer = resp.getWriter()) {
            // UTF-8 BOM helps Microsoft Excel detect UTF-8 characters cleanly
            writer.write('\uFEFF');
            writer.write(csvContent);
        }
    }
}
