package com.edumanage.service;

import com.edumanage.dao.DepartmentDAO;
import com.edumanage.dao.SubjectDAO;
import com.edumanage.model.Subject;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;

import java.util.List;

/**
 * Business logic and validation for subject management.
 */
public class SubjectService {
    private final SubjectDAO subjectDAO;
    private final DepartmentDAO departmentDAO;

    public SubjectService() {
        this(new SubjectDAO(), new DepartmentDAO());
    }

    public SubjectService(SubjectDAO subjectDAO, DepartmentDAO departmentDAO) {
        this.subjectDAO = subjectDAO;
        this.departmentDAO = departmentDAO;
    }

    public List<Subject> getAllSubjects() {
        return subjectDAO.findAll();
    }

    public int createSubject(Subject subject) {
        String code = ValidationUtil.trimToNull(subject.getSubjectCode());
        if (code == null || code.length() < 2 || code.length() > 20) {
            throw new ValidationException("Subject code must be 2 to 20 characters.");
        }
        code = code.toUpperCase();
        subject.setSubjectCode(code);
        if (subjectDAO.existsByCode(code)) {
            throw new ValidationException("Subject code '" + code + "' already exists.");
        }

        String name = ValidationUtil.trimToNull(subject.getSubjectName());
        if (name == null || name.length() < 3 || name.length() > 120) {
            throw new ValidationException("Subject name must be 3 to 120 characters.");
        }
        subject.setSubjectName(name);

        if (subject.getDepartmentId() <= 0 || departmentDAO.findById(subject.getDepartmentId()).isEmpty()) {
            throw new ValidationException("Please select a valid department.");
        }
        if (subject.getSemester() < 1 || subject.getSemester() > 8) {
            throw new ValidationException("Semester must be between 1 and 8.");
        }
        if (subject.getCredits() < 1 || subject.getCredits() > 10) {
            throw new ValidationException("Credits must be between 1 and 10.");
        }
        if (subject.getMaxMarks() < 10 || subject.getMaxMarks() > 500) {
            throw new ValidationException("Maximum marks must be between 10 and 500.");
        }
        return subjectDAO.insert(subject);
    }
}
