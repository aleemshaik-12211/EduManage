package com.edumanage.service;

import com.edumanage.dao.MarksDAO;
import com.edumanage.dao.StudentDAO;
import com.edumanage.dao.SubjectDAO;
import com.edumanage.model.Mark;
import com.edumanage.util.GradeUtil;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Business logic, validation, and automatic grade calculation for student marks.
 */
public class MarksService {
    private static final Set<String> VALID_EXAM_TYPES = Set.of("INTERNAL", "MIDTERM", "FINAL");

    private final MarksDAO marksDAO;
    private final StudentDAO studentDAO;
    private final SubjectDAO subjectDAO;

    public MarksService() {
        this(new MarksDAO(), new StudentDAO(), new SubjectDAO());
    }

    public MarksService(MarksDAO marksDAO, StudentDAO studentDAO, SubjectDAO subjectDAO) {
        this.marksDAO = marksDAO;
        this.studentDAO = studentDAO;
        this.subjectDAO = subjectDAO;
    }

    public List<Mark> getMarks(Integer studentId, Integer subjectId, String examType) {
        return marksDAO.findFiltered(studentId, subjectId, examType);
    }

    public List<Mark> getStudentMarks(int studentId) {
        return marksDAO.findByStudentId(studentId);
    }

    public void saveMark(Mark mark) {
        if (mark.getStudentId() <= 0 || studentDAO.findById(mark.getStudentId()).isEmpty()) {
            throw new ValidationException("Please select a valid student.");
        }
        if (mark.getSubjectId() <= 0 || subjectDAO.findById(mark.getSubjectId()).isEmpty()) {
            throw new ValidationException("Please select a valid subject.");
        }
        String examType = ValidationUtil.trimToNull(mark.getExamType());
        if (!ValidationUtil.isValidEnum(examType, VALID_EXAM_TYPES)) {
            throw new ValidationException("Exam type must be INTERNAL, MIDTERM, or FINAL.");
        }
        mark.setExamType(examType.toUpperCase());

        BigDecimal obtained = mark.getMarksObtained();
        BigDecimal max = mark.getMaxMarks();
        if (max == null || max.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Maximum marks must be greater than 0.");
        }
        if (obtained == null || obtained.compareTo(BigDecimal.ZERO) < 0 || obtained.compareTo(max) > 0) {
            throw new ValidationException("Marks obtained must be between 0 and " + max + ".");
        }

        BigDecimal percentage = GradeUtil.calculatePercentage(obtained, max);
        mark.setPercentage(percentage);
        mark.setGrade(GradeUtil.calculateGrade(percentage));

        String remarks = ValidationUtil.trimToNull(mark.getRemarks());
        if (remarks != null && remarks.length() > 255) {
            throw new ValidationException("Remarks must not exceed 255 characters.");
        }
        mark.setRemarks(remarks);

        marksDAO.upsert(mark);
    }

    public void deleteMark(int markId) {
        if (!marksDAO.delete(markId)) {
            throw new ValidationException("Marks record not found.");
        }
    }
}
