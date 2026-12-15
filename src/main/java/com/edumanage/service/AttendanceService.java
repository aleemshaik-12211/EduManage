package com.edumanage.service;

import com.edumanage.dao.AttendanceDAO;
import com.edumanage.dao.StudentDAO;
import com.edumanage.dao.SubjectDAO;
import com.edumanage.model.Attendance;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Business logic and validation for attendance recording and reporting.
 */
public class AttendanceService {
    private static final Set<String> VALID_STATUSES = Set.of("PRESENT", "ABSENT", "LATE", "EXCUSED");

    private final AttendanceDAO attendanceDAO;
    private final StudentDAO studentDAO;
    private final SubjectDAO subjectDAO;

    public AttendanceService() {
        this(new AttendanceDAO(), new StudentDAO(), new SubjectDAO());
    }

    public AttendanceService(AttendanceDAO attendanceDAO, StudentDAO studentDAO, SubjectDAO subjectDAO) {
        this.attendanceDAO = attendanceDAO;
        this.studentDAO = studentDAO;
        this.subjectDAO = subjectDAO;
    }

    public List<Attendance> getAttendanceRecords(Integer studentId, Integer subjectId, Date date, String status) {
        return attendanceDAO.findFiltered(studentId, subjectId, date, status);
    }

    public List<Attendance> getStudentAttendance(int studentId) {
        return attendanceDAO.findByStudentId(studentId);
    }

    public Map<String, Integer> getStudentAttendanceSummary(int studentId) {
        return attendanceDAO.getStudentAttendanceSummary(studentId);
    }

    public void saveAttendance(Attendance attendance) {
        if (attendance.getStudentId() <= 0 || studentDAO.findById(attendance.getStudentId()).isEmpty()) {
            throw new ValidationException("Please select a valid student.");
        }
        if (attendance.getSubjectId() <= 0 || subjectDAO.findById(attendance.getSubjectId()).isEmpty()) {
            throw new ValidationException("Please select a valid subject.");
        }
        if (attendance.getAttendanceDate() == null) {
            throw new ValidationException("Attendance date is required.");
        }
        String status = ValidationUtil.trimToNull(attendance.getStatus());
        if (!ValidationUtil.isValidEnum(status, VALID_STATUSES)) {
            throw new ValidationException("Attendance status must be PRESENT, ABSENT, LATE, or EXCUSED.");
        }
        attendance.setStatus(status.toUpperCase());

        String remarks = ValidationUtil.trimToNull(attendance.getRemarks());
        if (remarks != null && remarks.length() > 255) {
            throw new ValidationException("Remarks must not exceed 255 characters.");
        }
        attendance.setRemarks(remarks);

        attendanceDAO.upsert(attendance);
    }

    public int saveBulkAttendance(List<Attendance> entries) {
        if (entries == null || entries.isEmpty()) {
            throw new ValidationException("Select at least one student to record bulk attendance.");
        }
        for (Attendance attendance : entries) {
            if (attendance.getSubjectId() <= 0 || subjectDAO.findById(attendance.getSubjectId()).isEmpty()) {
                throw new ValidationException("Please select a valid subject.");
            }
            if (attendance.getAttendanceDate() == null) {
                throw new ValidationException("Attendance date is required.");
            }
            String status = ValidationUtil.trimToNull(attendance.getStatus());
            if (!ValidationUtil.isValidEnum(status, VALID_STATUSES)) {
                throw new ValidationException("Attendance status must be PRESENT, ABSENT, LATE, or EXCUSED.");
            }
            attendance.setStatus(status.toUpperCase());
            attendance.setRemarks(ValidationUtil.trimToNull(attendance.getRemarks()));
        }
        return attendanceDAO.upsertBatch(entries);
    }

    public void deleteAttendance(int attendanceId) {
        if (!attendanceDAO.delete(attendanceId)) {
            throw new ValidationException("Attendance record not found.");
        }
    }
}
