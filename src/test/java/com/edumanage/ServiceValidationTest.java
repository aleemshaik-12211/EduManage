package com.edumanage;

import com.edumanage.dao.DepartmentDAO;
import com.edumanage.dao.StudentDAO;
import com.edumanage.model.Department;
import com.edumanage.model.Student;
import com.edumanage.service.DepartmentService;
import com.edumanage.service.StudentService;
import com.edumanage.util.ValidationException;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ServiceValidationTest {

    @Test
    void rejectsDuplicateEmailOnStudentCreate() {
        StudentDAO stubStudentDao = new StudentDAO() {
            @Override
            public boolean existsByEmail(String email, Integer excludeId) {
                return "dup@edumanage.edu".equalsIgnoreCase(email);
            }

            @Override
            public boolean existsByRollNumber(String rollNumber, Integer excludeId) {
                return false;
            }
        };
        DepartmentDAO stubDeptDao = new DepartmentDAO() {
            @Override
            public Optional<Department> findById(int departmentId) {
                Department d = new Department();
                d.setDepartmentId(1);
                return Optional.of(d);
            }
        };

        StudentService service = new StudentService(stubStudentDao, stubDeptDao);
        Student s = buildValidStudent("dup@edumanage.edu");

        ValidationException ex = assertThrows(ValidationException.class, () -> service.createStudent(s));
        assertTrue(ex.getMessage().toLowerCase().contains("already registered"));
    }

    @Test
    void rejectsDepartmentDeleteWhenStudentsExist() {
        DepartmentDAO stubDeptDao = new DepartmentDAO() {
            @Override
            public Optional<Department> findById(int departmentId) {
                Department d = new Department();
                d.setDepartmentId(1);
                return Optional.of(d);
            }

            @Override
            public int countStudents(int departmentId) {
                return 3;
            }
        };

        DepartmentService service = new DepartmentService(stubDeptDao);
        ValidationException ex = assertThrows(ValidationException.class, () -> service.deleteDepartment(1));
        assertTrue(ex.getMessage().contains("3 student(s)"));
    }

    private Student buildValidStudent(String email) {
        Student s = new Student();
        s.setRollNumber("EDU-2026-999");
        s.setFirstName("Test");
        s.setLastName("Student");
        s.setEmail(email);
        s.setPhone("+1-555-0199");
        s.setDateOfBirth(Date.valueOf("2004-01-15"));
        s.setGender("FEMALE");
        s.setAddress("100 Campus Dr");
        s.setDepartmentId(1);
        s.setSemester(3);
        s.setEnrollmentDate(Date.valueOf("2025-08-20"));
        s.setStatus("ACTIVE");
        return s;
    }
}
