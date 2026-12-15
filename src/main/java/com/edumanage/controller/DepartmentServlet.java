package com.edumanage.controller;

import com.edumanage.model.Department;
import com.edumanage.model.Subject;
import com.edumanage.service.DepartmentService;
import com.edumanage.service.SubjectService;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Handles academic department CRUD and subject creation.
 */
@WebServlet("/departments")
public class DepartmentServlet extends BaseServlet {
    private final DepartmentService departmentService = new DepartmentService();
    private final SubjectService subjectService = new SubjectService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        consumeFlashMessages(req);
        req.setAttribute("activeNav", "departments");

        Integer editId = ValidationUtil.parseIntOrNull(req.getParameter("editId"));
        if (editId != null) {
            try {
                req.setAttribute("editDepartment", departmentService.getById(editId));
            } catch (ValidationException ex) {
                setFlashError(req, ex.getMessage());
            }
        }

        req.setAttribute("departments", departmentService.getAllDepartmentsWithCounts());
        req.setAttribute("subjects", subjectService.getAllSubjects());
        req.getRequestDispatcher("/WEB-INF/views/departments.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ValidationUtil.trimToNull(req.getParameter("action"));

        try {
            if ("create".equalsIgnoreCase(action)) {
                Department dept = bindDepartment(req, false);
                departmentService.createDepartment(dept);
                audit(req, "CREATE_DEPARTMENT", "DEPARTMENT", "Created department " + dept.getDepartmentCode() + " - " + dept.getDepartmentName());
                setFlashSuccess(req, "Department '" + dept.getDepartmentName() + "' added.");
            } else if ("update".equalsIgnoreCase(action)) {
                Department dept = bindDepartment(req, true);
                departmentService.updateDepartment(dept);
                audit(req, "UPDATE_DEPARTMENT", "DEPARTMENT", "Updated department " + dept.getDepartmentCode() + " - " + dept.getDepartmentName());
                setFlashSuccess(req, "Department '" + dept.getDepartmentName() + "' updated.");
            } else if ("delete".equalsIgnoreCase(action)) {
                Integer id = ValidationUtil.parseIntOrNull(req.getParameter("id"));
                if (id == null) {
                    throw new ValidationException("Invalid department ID.");
                }
                Department existing = departmentService.getById(id);
                departmentService.deleteDepartment(id);
                audit(req, "DELETE_DEPARTMENT", "DEPARTMENT", "Deleted department " + existing.getDepartmentCode());
                setFlashSuccess(req, "Department deleted successfully.");
            } else if ("createSubject".equalsIgnoreCase(action)) {
                Subject subject = bindSubject(req);
                subjectService.createSubject(subject);
                audit(req, "CREATE_SUBJECT", "SUBJECT", "Added subject " + subject.getSubjectCode() + " - " + subject.getSubjectName());
                setFlashSuccess(req, "Subject '" + subject.getSubjectCode() + "' added.");
            } else {
                setFlashError(req, "Unsupported department operation.");
            }
        } catch (ValidationException ex) {
            setFlashError(req, ex.getMessage());
        }

        redirect(req, resp, "/departments");
    }

    private Department bindDepartment(HttpServletRequest req, boolean includeId) {
        Department d = new Department();
        if (includeId) {
            Integer id = ValidationUtil.parseIntOrNull(req.getParameter("departmentId"));
            d.setDepartmentId(id != null ? id : 0);
        }
        d.setDepartmentCode(req.getParameter("departmentCode"));
        d.setDepartmentName(req.getParameter("departmentName"));
        d.setHeadOfDepartment(req.getParameter("headOfDepartment"));
        d.setDescription(req.getParameter("description"));
        return d;
    }

    private Subject bindSubject(HttpServletRequest req) {
        Subject s = new Subject();
        s.setSubjectCode(req.getParameter("subjectCode"));
        s.setSubjectName(req.getParameter("subjectName"));
        Integer deptId = ValidationUtil.parseIntOrNull(req.getParameter("departmentId"));
        s.setDepartmentId(deptId != null ? deptId : 0);
        Integer semester = ValidationUtil.parseIntOrNull(req.getParameter("semester"));
        s.setSemester(semester != null ? semester : 0);
        Integer credits = ValidationUtil.parseIntOrNull(req.getParameter("credits"));
        s.setCredits(credits != null ? credits : 4);
        Integer maxMarks = ValidationUtil.parseIntOrNull(req.getParameter("maxMarks"));
        s.setMaxMarks(maxMarks != null ? maxMarks : 100);
        return s;
    }
}
