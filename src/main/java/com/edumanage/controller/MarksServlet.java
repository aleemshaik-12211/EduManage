package com.edumanage.controller;

import com.edumanage.model.Mark;
import com.edumanage.service.MarksService;
import com.edumanage.service.StudentService;
import com.edumanage.service.SubjectService;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Handles student examination marks entry, automatic grading, and filtering.
 */
@WebServlet("/marks")
public class MarksServlet extends BaseServlet {
    private final MarksService marksService = new MarksService();
    private final StudentService studentService = new StudentService();
    private final SubjectService subjectService = new SubjectService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        consumeFlashMessages(req);
        req.setAttribute("activeNav", "marks");

        Integer studentId = ValidationUtil.parseIntOrNull(req.getParameter("studentId"));
        Integer subjectId = ValidationUtil.parseIntOrNull(req.getParameter("subjectId"));
        String examType = ValidationUtil.trimToNull(req.getParameter("examType"));

        req.setAttribute("marksList", marksService.getMarks(studentId, subjectId, examType));
        req.setAttribute("students", studentService.getAllStudentsBasic());
        req.setAttribute("subjects", subjectService.getAllSubjects());
        req.setAttribute("selectedStudentId", studentId);
        req.setAttribute("selectedSubjectId", subjectId);
        req.setAttribute("selectedExamType", examType);

        req.getRequestDispatcher("/WEB-INF/views/marks.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ValidationUtil.trimToNull(req.getParameter("action"));

        try {
            if ("delete".equalsIgnoreCase(action)) {
                Integer id = ValidationUtil.parseIntOrNull(req.getParameter("id"));
                if (id == null) {
                    throw new ValidationException("Invalid marks ID.");
                }
                marksService.deleteMark(id);
                audit(req, "DELETE_MARKS", "MARKS", "Deleted marks entry ID " + id);
                setFlashSuccess(req, "Marks entry deleted.");
            } else {
                Mark mark = new Mark();
                Integer studentId = ValidationUtil.parseIntOrNull(req.getParameter("studentId"));
                Integer subjectId = ValidationUtil.parseIntOrNull(req.getParameter("subjectId"));
                mark.setStudentId(studentId != null ? studentId : 0);
                mark.setSubjectId(subjectId != null ? subjectId : 0);
                mark.setExamType(req.getParameter("examType"));
                mark.setMarksObtained(ValidationUtil.parseBigDecimalOrNull(req.getParameter("marksObtained")));
                BigDecimal maxMarks = ValidationUtil.parseBigDecimalOrNull(req.getParameter("maxMarks"));
                mark.setMaxMarks(maxMarks != null ? maxMarks : BigDecimal.valueOf(100));
                mark.setRemarks(req.getParameter("remarks"));
                mark.setRecordedBy(getCurrentAdminId(req));

                marksService.saveMark(mark);
                audit(req, "SAVE_MARKS", "MARKS",
                        "Saved " + mark.getExamType() + " marks (" + mark.getPercentage() + "% / " + mark.getGrade() + ") for student #" + mark.getStudentId());
                setFlashSuccess(req, "Marks saved! Calculated grade: " + mark.getGrade()
                        + " (" + mark.getPercentage() + "%).");
            }
        } catch (ValidationException ex) {
            setFlashError(req, ex.getMessage());
        }

        redirect(req, resp, "/marks");
    }
}
