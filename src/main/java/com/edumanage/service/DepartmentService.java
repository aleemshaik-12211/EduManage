package com.edumanage.service;

import com.edumanage.dao.DepartmentDAO;
import com.edumanage.model.Department;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic and validation for department management.
 */
public class DepartmentService {
    private final DepartmentDAO departmentDAO;

    public DepartmentService() {
        this(new DepartmentDAO());
    }

    public DepartmentService(DepartmentDAO departmentDAO) {
        this.departmentDAO = departmentDAO;
    }

    public List<Department> getAllDepartmentsWithCounts() {
        return departmentDAO.findAllWithCounts();
    }

    public List<Department> getAllDepartments() {
        return departmentDAO.findAll();
    }

    public Department getById(int departmentId) {
        return departmentDAO.findById(departmentId)
                .orElseThrow(() -> new ValidationException("Department not found."));
    }

    public int createDepartment(Department department) {
        validate(department, null);
        return departmentDAO.insert(department);
    }

    public void updateDepartment(Department department) {
        if (department.getDepartmentId() <= 0) {
            throw new ValidationException("Invalid department ID.");
        }
        getById(department.getDepartmentId());
        validate(department, department.getDepartmentId());
        departmentDAO.update(department);
    }

    public void deleteDepartment(int departmentId) {
        getById(departmentId);
        int students = departmentDAO.countStudents(departmentId);
        if (students > 0) {
            throw new ValidationException(
                    "Cannot delete department because " + students + " student(s) are assigned to it.");
        }
        int subjects = departmentDAO.countSubjects(departmentId);
        if (subjects > 0) {
            throw new ValidationException(
                    "Cannot delete department because " + subjects + " subject(s) belong to it.");
        }
        departmentDAO.delete(departmentId);
    }

    private void validate(Department dept, Integer excludeId) {
        Map<String, String> errors = new LinkedHashMap<>();

        String code = ValidationUtil.trimToNull(dept.getDepartmentCode());
        if (code == null || code.length() < 2 || code.length() > 16) {
            errors.put("departmentCode", "Department code must be 2 to 16 characters.");
        } else {
            code = code.toUpperCase();
            dept.setDepartmentCode(code);
            if (departmentDAO.existsByCode(code, excludeId)) {
                errors.put("departmentCode", "Department code '" + code + "' already exists.");
            }
        }

        String name = ValidationUtil.trimToNull(dept.getDepartmentName());
        if (name == null || name.length() < 3 || name.length() > 120) {
            errors.put("departmentName", "Department name must be 3 to 120 characters.");
        } else {
            dept.setDepartmentName(name);
            if (departmentDAO.existsByName(name, excludeId)) {
                errors.put("departmentName", "Department name '" + name + "' already exists.");
            }
        }

        String hod = ValidationUtil.trimToNull(dept.getHeadOfDepartment());
        if (hod == null || hod.length() < 3 || hod.length() > 100) {
            errors.put("headOfDepartment", "Head of department is required (3 to 100 characters).");
        } else {
            dept.setHeadOfDepartment(hod);
        }

        String desc = ValidationUtil.trimToNull(dept.getDescription());
        if (desc != null && desc.length() > 500) {
            errors.put("description", "Description must not exceed 500 characters.");
        } else {
            dept.setDescription(desc);
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(String.join(" ", errors.values()), errors);
        }
    }
}
