package com.edumanage.service;

import com.edumanage.dao.DepartmentDAO;
import com.edumanage.dao.StudentDAO;
import com.edumanage.model.PageResult;
import com.edumanage.model.Student;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Business logic and validation for student CRUD, filtering, and profile operations.
 */
public class StudentService {
    private static final Set<String> VALID_GENDERS = Set.of("MALE", "FEMALE", "OTHER");
    private static final Set<String> VALID_STATUSES = Set.of("ACTIVE", "INACTIVE", "GRADUATED", "SUSPENDED");

    private final StudentDAO studentDAO;
    private final DepartmentDAO departmentDAO;

    public StudentService() {
        this(new StudentDAO(), new DepartmentDAO());
    }

    public StudentService(StudentDAO studentDAO, DepartmentDAO departmentDAO) {
        this.studentDAO = studentDAO;
        this.departmentDAO = departmentDAO;
    }

    public PageResult<Student> searchStudents(String keyword, Integer departmentId, Integer semester,
                                            String status, String sortBy, String sortDir,
                                            int page, int pageSize) {
        return studentDAO.searchPaginated(keyword, departmentId, semester, status, sortBy, sortDir, page, pageSize);
    }

    public List<Student> getAllStudentsBasic() {
        return studentDAO.findAllBasic();
    }

    public Student getStudentById(int studentId) {
        return studentDAO.findById(studentId)
                .orElseThrow(() -> new ValidationException("Student record not found."));
    }

    public int createStudent(Student student) {
        validate(student, null);
        return studentDAO.insert(student);
    }

    public void updateStudent(Student student) {
        if (student.getStudentId() <= 0) {
            throw new ValidationException("Invalid student ID.");
        }
        getStudentById(student.getStudentId());
        validate(student, student.getStudentId());
        studentDAO.update(student);
    }

    public void deleteStudent(int studentId) {
        getStudentById(studentId);
        if (!studentDAO.delete(studentId)) {
            throw new ValidationException("Unable to delete student record.");
        }
    }

    private void validate(Student s, Integer excludeStudentId) {
        Map<String, String> errors = new LinkedHashMap<>();

        String roll = ValidationUtil.trimToNull(s.getRollNumber());
        if (roll == null || roll.length() < 3 || roll.length() > 30) {
            errors.put("rollNumber", "Roll number must be 3 to 30 characters.");
        } else {
            roll = roll.toUpperCase();
            s.setRollNumber(roll);
            if (studentDAO.existsByRollNumber(roll, excludeStudentId)) {
                errors.put("rollNumber", "Roll number '" + roll + "' is already assigned to another student.");
            }
        }

        String firstName = ValidationUtil.trimToNull(s.getFirstName());
        if (firstName == null || firstName.length() > 60) {
            errors.put("firstName", "First name is required (max 60 characters).");
        } else {
            s.setFirstName(firstName);
        }

        String lastName = ValidationUtil.trimToNull(s.getLastName());
        if (lastName == null || lastName.length() > 60) {
            errors.put("lastName", "Last name is required (max 60 characters).");
        } else {
            s.setLastName(lastName);
        }

        String email = ValidationUtil.trimToNull(s.getEmail());
        if (!ValidationUtil.isValidEmail(email)) {
            errors.put("email", "Please provide a valid email address.");
        } else {
            email = email.toLowerCase();
            s.setEmail(email);
            if (studentDAO.existsByEmail(email, excludeStudentId)) {
                errors.put("email", "Email '" + email + "' is already registered to another student.");
            }
        }

        String phone = ValidationUtil.trimToNull(s.getPhone());
        if (!ValidationUtil.isValidPhone(phone)) {
            errors.put("phone", "Phone number must be 7 to 20 valid characters.");
        } else {
            s.setPhone(phone);
        }

        if (s.getDateOfBirth() == null) {
            errors.put("dateOfBirth", "Date of birth is required.");
        }

        String gender = ValidationUtil.trimToNull(s.getGender());
        if (!ValidationUtil.isValidEnum(gender, VALID_GENDERS)) {
            errors.put("gender", "Gender must be MALE, FEMALE, or OTHER.");
        } else {
            s.setGender(gender.toUpperCase());
        }

        String address = ValidationUtil.trimToNull(s.getAddress());
        if (address == null || address.length() > 255) {
            errors.put("address", "Address is required (max 255 characters).");
        } else {
            s.setAddress(address);
        }

        if (s.getDepartmentId() <= 0 || departmentDAO.findById(s.getDepartmentId()).isEmpty()) {
            errors.put("departmentId", "Please select a valid department.");
        }

        if (s.getSemester() < 1 || s.getSemester() > 8) {
            errors.put("semester", "Semester must be between 1 and 8.");
        }

        if (s.getEnrollmentDate() == null) {
            errors.put("enrollmentDate", "Enrollment date is required.");
        } else if (s.getDateOfBirth() != null && !s.getEnrollmentDate().after(s.getDateOfBirth())) {
            errors.put("enrollmentDate", "Enrollment date must be after date of birth.");
        }

        String status = ValidationUtil.trimToNull(s.getStatus());
        if (!ValidationUtil.isValidEnum(status, VALID_STATUSES)) {
            errors.put("status", "Invalid student status.");
        } else {
            s.setStatus(status.toUpperCase());
        }

        String guardianName = ValidationUtil.trimToNull(s.getGuardianName());
        if (guardianName != null && guardianName.length() > 100) {
            errors.put("guardianName", "Guardian name must not exceed 100 characters.");
        } else {
            s.setGuardianName(guardianName);
        }

        String guardianPhone = ValidationUtil.trimToNull(s.getGuardianPhone());
        if (guardianPhone != null && !ValidationUtil.isValidPhone(guardianPhone)) {
            errors.put("guardianPhone", "Guardian phone format is invalid.");
        } else {
            s.setGuardianPhone(guardianPhone);
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(String.join(" ", errors.values()), errors);
        }
    }
}
