package com.edumanage.controller;

import com.edumanage.model.Attendance;
import com.edumanage.model.Mark;
import com.edumanage.model.PageResult;
import com.edumanage.model.Student;
import com.edumanage.service.AttendanceService;
import com.edumanage.service.DepartmentService;
import com.edumanage.service.MarksService;
import com.edumanage.service.StudentService;
import com.edumanage.util.GradeUtil;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Handles student directory listing, search/filtering/pagination, CRUD forms, and student profiles.
 */
@WebServlet("/students")
public class StudentServlet extends BaseServlet {
    private static final int DEFAULT_PAGE_SIZE = 8;

    private final StudentService studentService = new StudentService();
    private final DepartmentService departmentService = new DepartmentService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final MarksService marksService = new MarksService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        consumeFlashMessages(req);
        req.setAttribute("activeNav", "students");

        String action = ValidationUtil.trimToNull(req.getParameter("action"));
        if ("new".equalsIgnoreCase(action)) {
            showForm(req, resp, new Student(), false);
            return;
        }
        if ("edit".equalsIgnoreCase(action)) {
            Integer id = ValidationUtil.parseIntOrNull(req.getParameter("id"));
            if (id == null) {
                setFlashError(req, "Invalid student ID.");
                redirect(req, resp, "/students");
                return;
            }
            try {
                Student student = studentService.getStudentById(id);
                showForm(req, resp, student, true);
            } catch (ValidationException ex) {
                setFlashError(req, ex.getMessage());
                redirect(req, resp, "/students");
            }
            return;
        }
        if ("view".equalsIgnoreCase(action)) {
            Integer id = ValidationUtil.parseIntOrNull(req.getParameter("id"));
            if (id == null) {
                setFlashError(req, "Invalid student ID.");
                redirect(req, resp, "/students");
                return;
            }
            showProfile(req, resp, id);
            return;
        }

        listStudents(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("activeNav", "students");
        String action = ValidationUtil.trimToNull(req.getParameter("action"));

        if ("delete".equalsIgnoreCase(action)) {
            handleDelete(req, resp);
            return;
        }

        boolean isUpdate = "update".equalsIgnoreCase(action);
        Student student = bindStudentFromRequest(req, isUpdate);

        try {
            if (isUpdate) {
                studentService.updateStudent(student);
                audit(req, "UPDATE_STUDENT", "STUDENT", "Updated student " + student.getRollNumber() + " (" + student.getFullName() + ")");
                setFlashSuccess(req, "Student profile for " + student.getFullName() + " updated successfully.");
                redirect(req, resp, "/students?action=view&id=" + student.getStudentId());
            } else {
                int newId = studentService.createStudent(student);
                audit(req, "CREATE_STUDENT", "STUDENT", "Enrolled student " + student.getRollNumber() + " (" + student.getFullName() + ")");
                setFlashSuccess(req, "Student " + student.getFullName() + " enrolled successfully.");
                redirect(req, resp, "/students?action=view&id=" + newId);
            }
        } catch (ValidationException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("fieldErrors", ex.getFieldErrors());
            showForm(req, resp, student, isUpdate);
        }
    }

    private void listStudents(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = ValidationUtil.trimToNull(req.getParameter("keyword"));
        Integer departmentId = ValidationUtil.parseIntOrNull(req.getParameter("departmentId"));
        Integer semester = ValidationUtil.parseIntOrNull(req.getParameter("semester"));
        String status = ValidationUtil.trimToNull(req.getParameter("status"));
        String sortBy = ValidationUtil.trimToNull(req.getParameter("sortBy"));
        String sortDir = ValidationUtil.trimToNull(req.getParameter("sortDir"));
        Integer pageParam = ValidationUtil.parseIntOrNull(req.getParameter("page"));
        int page = (pageParam != null && pageParam > 0) ? pageParam : 1;

        if (sortBy == null) {
            sortBy = "student_id";
        }
        if (sortDir == null) {
            sortDir = "DESC";
        }

        PageResult<Student> pageResult = studentService.searchStudents(
                keyword, departmentId, semester, status, sortBy, sortDir, page, DEFAULT_PAGE_SIZE);

        req.setAttribute("pageResult", pageResult);
        req.setAttribute("departments", departmentService.getAllDepartments());
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedDepartmentId", departmentId);
        req.setAttribute("selectedSemester", semester);
        req.setAttribute("selectedStatus", status);
        req.setAttribute("sortBy", sortBy);
        req.setAttribute("sortDir", sortDir);

        req.getRequestDispatcher("/WEB-INF/views/students.jsp").forward(req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Student student, boolean isEdit)
            throws ServletException, IOException {
        req.setAttribute("student", student);
        req.setAttribute("isEdit", isEdit);
        req.setAttribute("departments", departmentService.getAllDepartments());
        req.getRequestDispatcher("/WEB-INF/views/student-form.jsp").forward(req, resp);
    }

    private void showProfile(HttpServletRequest req, HttpServletResponse resp, int studentId)
            throws ServletException, IOException {
        try {
            Student student = studentService.getStudentById(studentId);
            List<Attendance> attendanceHistory = attendanceService.getStudentAttendance(studentId);
            Map<String, Integer> attendanceSummary = attendanceService.getStudentAttendanceSummary(studentId);
            List<Mark> marks = marksService.getStudentMarks(studentId);

            double avgPercentage = 0.0;
            if (!marks.isEmpty()) {
                double sum = 0.0;
                for (Mark m : marks) {
                    if (m.getPercentage() != null) {
                        sum += m.getPercentage().doubleValue();
                    }
                }
                avgPercentage = Math.round((sum / marks.size()) * 10.0) / 10.0;
            }

            int totalClasses = attendanceSummary.getOrDefault("TOTAL", 0);
            int attendedClasses = attendanceSummary.getOrDefault("PRESENT", 0)
                    + attendanceSummary.getOrDefault("LATE", 0);
            double attendancePct = totalClasses > 0
                    ? Math.round(((attendedClasses * 100.0) / totalClasses) * 10.0) / 10.0
                    : 0.0;

            req.setAttribute("student", student);
            req.setAttribute("attendanceHistory", attendanceHistory);
            req.setAttribute("attendanceSummary", attendanceSummary);
            req.setAttribute("attendancePercentage", attendancePct);
            req.setAttribute("marks", marks);
            req.setAttribute("avgMarksPercentage", avgPercentage);
            req.setAttribute("gpa", GradeUtil.calculateGpa(marks));

            req.getRequestDispatcher("/WEB-INF/views/student-profile.jsp").forward(req, resp);
        } catch (ValidationException ex) {
            setFlashError(req, ex.getMessage());
            redirect(req, resp, "/students");
        }
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Integer id = ValidationUtil.parseIntOrNull(req.getParameter("id"));
        if (id == null) {
            setFlashError(req, "Invalid student ID for deletion.");
            redirect(req, resp, "/students");
            return;
        }
        try {
            Student existing = studentService.getStudentById(id);
            studentService.deleteStudent(id);
            audit(req, "DELETE_STUDENT", "STUDENT", "Deleted student " + existing.getRollNumber() + " (" + existing.getFullName() + ")");
            setFlashSuccess(req, "Student record deleted successfully.");
        } catch (ValidationException ex) {
            setFlashError(req, ex.getMessage());
        }
        redirect(req, resp, "/students");
    }

    private Student bindStudentFromRequest(HttpServletRequest req, boolean isUpdate) {
        Student s = new Student();
        if (isUpdate) {
            Integer id = ValidationUtil.parseIntOrNull(req.getParameter("studentId"));
            s.setStudentId(id != null ? id : 0);
        }
        s.setRollNumber(req.getParameter("rollNumber"));
        s.setFirstName(req.getParameter("firstName"));
        s.setLastName(req.getParameter("lastName"));
        s.setEmail(req.getParameter("email"));
        s.setPhone(req.getParameter("phone"));
        s.setDateOfBirth(ValidationUtil.parseDateOrNull(req.getParameter("dateOfBirth")));
        s.setGender(req.getParameter("gender"));
        s.setAddress(req.getParameter("address"));

        Integer deptId = ValidationUtil.parseIntOrNull(req.getParameter("departmentId"));
        s.setDepartmentId(deptId != null ? deptId : 0);

        Integer semester = ValidationUtil.parseIntOrNull(req.getParameter("semester"));
        s.setSemester(semester != null ? semester : 0);

        s.setEnrollmentDate(ValidationUtil.parseDateOrNull(req.getParameter("enrollmentDate")));
        s.setStatus(req.getParameter("status"));
        s.setGuardianName(req.getParameter("guardianName"));
        s.setGuardianPhone(req.getParameter("guardianPhone"));
        return s;
    }
}
