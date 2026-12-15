package com.edumanage.controller;

import com.edumanage.model.Attendance;
import com.edumanage.service.AttendanceService;
import com.edumanage.service.StudentService;
import com.edumanage.service.SubjectService;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles individual and transactional batch attendance recording, filtering, and deletion.
 */
@WebServlet("/attendance")
public class AttendanceServlet extends BaseServlet {
    private final AttendanceService attendanceService = new AttendanceService();
    private final StudentService studentService = new StudentService();
    private final SubjectService subjectService = new SubjectService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        consumeFlashMessages(req);
        req.setAttribute("activeNav", "attendance");

        Integer studentId = ValidationUtil.parseIntOrNull(req.getParameter("studentId"));
        Integer subjectId = ValidationUtil.parseIntOrNull(req.getParameter("subjectId"));
        Date date = ValidationUtil.parseDateOrNull(req.getParameter("date"));
        String status = ValidationUtil.trimToNull(req.getParameter("status"));

        req.setAttribute("records", attendanceService.getAttendanceRecords(studentId, subjectId, date, status));
        req.setAttribute("students", studentService.getAllStudentsBasic());
        req.setAttribute("subjects", subjectService.getAllSubjects());
        req.setAttribute("selectedStudentId", studentId);
        req.setAttribute("selectedSubjectId", subjectId);
        req.setAttribute("selectedDate", date != null ? date.toString() : "");
        req.setAttribute("selectedStatus", status);
        req.setAttribute("today", LocalDate.now().toString());

        req.getRequestDispatcher("/WEB-INF/views/attendance.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ValidationUtil.trimToNull(req.getParameter("action"));

        try {
            if ("delete".equalsIgnoreCase(action)) {
                Integer id = ValidationUtil.parseIntOrNull(req.getParameter("id"));
                if (id == null) {
                    throw new ValidationException("Invalid attendance ID.");
                }
                attendanceService.deleteAttendance(id);
                audit(req, "DELETE_ATTENDANCE", "ATTENDANCE", "Deleted attendance log ID " + id);
                setFlashSuccess(req, "Attendance record removed.");
            } else if ("bulk".equalsIgnoreCase(action)) {
                handleBulkAttendance(req);
            } else {
                Attendance a = new Attendance();
                Integer studentId = ValidationUtil.parseIntOrNull(req.getParameter("studentId"));
                Integer subjectId = ValidationUtil.parseIntOrNull(req.getParameter("subjectId"));
                a.setStudentId(studentId != null ? studentId : 0);
                a.setSubjectId(subjectId != null ? subjectId : 0);
                a.setAttendanceDate(ValidationUtil.parseDateOrNull(req.getParameter("attendanceDate")));
                a.setStatus(req.getParameter("status"));
                a.setRemarks(req.getParameter("remarks"));
                a.setRecordedBy(getCurrentAdminId(req));

                attendanceService.saveAttendance(a);
                audit(req, "SAVE_ATTENDANCE", "ATTENDANCE",
                        "Saved " + a.getStatus() + " for student #" + a.getStudentId() + " on " + a.getAttendanceDate());
                setFlashSuccess(req, "Attendance saved for " + a.getAttendanceDate() + ".");
            }
        } catch (ValidationException ex) {
            setFlashError(req, ex.getMessage());
        }

        redirect(req, resp, "/attendance");
    }

    private void handleBulkAttendance(HttpServletRequest req) {
        Integer subjectId = ValidationUtil.parseIntOrNull(req.getParameter("subjectId"));
        Date date = ValidationUtil.parseDateOrNull(req.getParameter("attendanceDate"));
        String[] studentIds = req.getParameterValues("studentIds");

        if (studentIds == null || studentIds.length == 0) {
            throw new ValidationException("Please select at least one student for bulk roll-call.");
        }

        List<Attendance> batch = new ArrayList<>();
        Integer adminId = getCurrentAdminId(req);
        for (String rawId : studentIds) {
            Integer sid = ValidationUtil.parseIntOrNull(rawId);
            if (sid == null) continue;
            String stStatus = req.getParameter("status_" + sid);
            if (ValidationUtil.isBlank(stStatus)) {
                stStatus = "PRESENT";
            }
            Attendance entry = new Attendance();
            entry.setStudentId(sid);
            entry.setSubjectId(subjectId != null ? subjectId : 0);
            entry.setAttendanceDate(date);
            entry.setStatus(stStatus);
            entry.setRemarks("Batch roll-call");
            entry.setRecordedBy(adminId);
            batch.add(entry);
        }

        int savedCount = attendanceService.saveBulkAttendance(batch);
        audit(req, "BULK_ATTENDANCE", "ATTENDANCE",
                "Transactional batch roll-call saved " + savedCount + " record(s) for subject #" + subjectId + " on " + date);
        setFlashSuccess(req, "Batch attendance saved in a transaction for " + savedCount + " student(s).");
    }
}
