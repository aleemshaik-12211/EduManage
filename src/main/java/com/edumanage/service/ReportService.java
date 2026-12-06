package com.edumanage.service;

import com.edumanage.dao.AttendanceDAO;
import com.edumanage.dao.MarksDAO;
import com.edumanage.dao.StudentDAO;
import com.edumanage.model.Attendance;
import com.edumanage.model.Mark;
import com.edumanage.model.Student;
import com.edumanage.util.CsvExportUtil;

import java.sql.Date;
import java.util.Arrays;
import java.util.List;

/**
 * Generates downloadable CSV reports for students, attendance, and academic marks.
 */
public class ReportService {
    private final StudentDAO studentDAO;
    private final AttendanceDAO attendanceDAO;
    private final MarksDAO marksDAO;

    public ReportService() {
        this(new StudentDAO(), new AttendanceDAO(), new MarksDAO());
    }

    public ReportService(StudentDAO studentDAO, AttendanceDAO attendanceDAO, MarksDAO marksDAO) {
        this.studentDAO = studentDAO;
        this.attendanceDAO = attendanceDAO;
        this.marksDAO = marksDAO;
    }

    public String exportStudentsCsv(String keyword, Integer departmentId, Integer semester, String status) {
        List<Student> students = studentDAO.findAllForExport(keyword, departmentId, semester, status);
        StringBuilder sb = new StringBuilder();
        sb.append(CsvExportUtil.toCsvRow(Arrays.asList(
                "Roll Number", "First Name", "Last Name", "Email", "Phone",
                "Gender", "Date of Birth", "Department", "Semester",
                "Enrollment Date", "Status", "Guardian Name", "Guardian Phone"
        )));
        for (Student s : students) {
            sb.append(CsvExportUtil.toCsvRow(Arrays.asList(
                    s.getRollNumber(),
                    s.getFirstName(),
                    s.getLastName(),
                    s.getEmail(),
                    s.getPhone(),
                    s.getGender(),
                    s.getDateOfBirth(),
                    s.getDepartmentName(),
                    s.getSemester(),
                    s.getEnrollmentDate(),
                    s.getStatus(),
                    s.getGuardianName(),
                    s.getGuardianPhone()
            )));
        }
        return sb.toString();
    }

    public String exportAttendanceCsv(Integer studentId, Integer subjectId, Date date, String status) {
        List<Attendance> records = attendanceDAO.findFiltered(studentId, subjectId, date, status);
        StringBuilder sb = new StringBuilder();
        sb.append(CsvExportUtil.toCsvRow(Arrays.asList(
                "Date", "Roll Number", "Student Name", "Subject Code", "Subject Name", "Status", "Remarks"
        )));
        for (Attendance a : records) {
            sb.append(CsvExportUtil.toCsvRow(Arrays.asList(
                    a.getAttendanceDate(),
                    a.getRollNumber(),
                    a.getStudentName(),
                    a.getSubjectCode(),
                    a.getSubjectName(),
                    a.getStatus(),
                    a.getRemarks()
            )));
        }
        return sb.toString();
    }

    public String exportMarksCsv(Integer studentId, Integer subjectId, String examType) {
        List<Mark> marks = marksDAO.findFiltered(studentId, subjectId, examType);
        StringBuilder sb = new StringBuilder();
        sb.append(CsvExportUtil.toCsvRow(Arrays.asList(
                "Roll Number", "Student Name", "Subject Code", "Subject Name",
                "Exam Type", "Marks Obtained", "Max Marks", "Percentage", "Grade", "Remarks"
        )));
        for (Mark m : marks) {
            sb.append(CsvExportUtil.toCsvRow(Arrays.asList(
                    m.getRollNumber(),
                    m.getStudentName(),
                    m.getSubjectCode(),
                    m.getSubjectName(),
                    m.getExamType(),
                    m.getMarksObtained(),
                    m.getMaxMarks(),
                    m.getPercentage(),
                    m.getGrade(),
                    m.getRemarks()
            )));
        }
        return sb.toString();
    }
}
