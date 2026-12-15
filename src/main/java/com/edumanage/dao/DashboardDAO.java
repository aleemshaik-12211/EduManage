package com.edumanage.dao;

import com.edumanage.model.DashboardStats;
import com.edumanage.model.Student;
import com.edumanage.model.StudentAlert;
import com.edumanage.util.DBConnection;
import com.edumanage.util.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data access object executing real-time analytical queries for the dashboard.
 */
public class DashboardDAO {

    public DashboardStats fetchDashboardStats() {
        DashboardStats stats = new DashboardStats();

        try (Connection conn = DBConnection.getConnection()) {
            loadCoreCounts(conn, stats);
            stats.setStudentsByDepartment(loadStudentsByDepartment(conn));
            stats.setAttendanceBreakdown(loadAttendanceBreakdown(conn));
            stats.setAvgMarksByDepartment(loadAvgMarksByDepartment(conn));
            stats.setGradeDistribution(loadGradeDistribution(conn));
            stats.setRecentStudents(loadRecentStudents(conn));
            stats.setTopPerformers(loadTopPerformers(conn));
            stats.setLowAttendanceAlerts(loadLowAttendanceAlerts(conn));
            return stats;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load dashboard analytics", ex);
        }
    }

    private void loadCoreCounts(Connection conn, DashboardStats stats) throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM students) AS total_students, "
                + "(SELECT COUNT(*) FROM students WHERE status = 'ACTIVE') AS active_students, "
                + "(SELECT COUNT(*) FROM departments) AS total_departments, "
                + "(SELECT COUNT(*) FROM subjects) AS total_subjects, "
                + "(SELECT COALESCE(ROUND(AVG(CASE WHEN status IN ('PRESENT','LATE') THEN 100.0 ELSE 0.0 END), 1), 0.0) FROM attendance) AS attendance_rate, "
                + "(SELECT COALESCE(ROUND(AVG(percentage), 1), 0.0) FROM marks) AS avg_marks";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.setTotalStudents(rs.getInt("total_students"));
                stats.setActiveStudents(rs.getInt("active_students"));
                stats.setTotalDepartments(rs.getInt("total_departments"));
                stats.setTotalSubjects(rs.getInt("total_subjects"));
                stats.setAttendanceRate(rs.getDouble("attendance_rate"));
                stats.setAverageMarksPercentage(rs.getDouble("avg_marks"));
            }
        }
    }

    private Map<String, Integer> loadStudentsByDepartment(Connection conn) throws SQLException {
        String sql = "SELECT d.department_code, COUNT(s.student_id) AS cnt "
                + "FROM departments d "
                + "LEFT JOIN students s ON d.department_id = s.department_id "
                + "GROUP BY d.department_id, d.department_code "
                + "ORDER BY cnt DESC, d.department_code ASC";
        Map<String, Integer> map = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("department_code"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    private Map<String, Integer> loadAttendanceBreakdown(Connection conn) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("PRESENT", 0);
        map.put("LATE", 0);
        map.put("EXCUSED", 0);
        map.put("ABSENT", 0);

        String sql = "SELECT status, COUNT(*) AS cnt FROM attendance GROUP BY status";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("status"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    private Map<String, Double> loadAvgMarksByDepartment(Connection conn) throws SQLException {
        String sql = "SELECT d.department_code, COALESCE(ROUND(AVG(m.percentage), 1), 0.0) AS avg_pct "
                + "FROM departments d "
                + "LEFT JOIN students s ON d.department_id = s.department_id "
                + "LEFT JOIN marks m ON s.student_id = m.student_id "
                + "GROUP BY d.department_id, d.department_code "
                + "ORDER BY d.department_code ASC";
        Map<String, Double> map = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("department_code"), rs.getDouble("avg_pct"));
            }
        }
        return map;
    }

    private Map<String, Integer> loadGradeDistribution(Connection conn) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String grade : new String[]{"A+", "A", "B+", "B", "C+", "C", "D", "F"}) {
            map.put(grade, 0);
        }
        String sql = "SELECT grade, COUNT(*) AS cnt FROM marks GROUP BY grade";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("grade"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    private List<Student> loadRecentStudents(Connection conn) throws SQLException {
        String sql = "SELECT s.student_id, s.roll_number, s.first_name, s.last_name, s.email, "
                + "s.semester, s.enrollment_date, s.status, d.department_code, d.department_name "
                + "FROM students s "
                + "JOIN departments d ON s.department_id = d.department_id "
                + "ORDER BY s.created_at DESC, s.student_id DESC LIMIT 5";
        List<Student> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getInt("student_id"));
                s.setRollNumber(rs.getString("roll_number"));
                s.setFirstName(rs.getString("first_name"));
                s.setLastName(rs.getString("last_name"));
                s.setEmail(rs.getString("email"));
                s.setSemester(rs.getInt("semester"));
                s.setEnrollmentDate(rs.getDate("enrollment_date"));
                s.setStatus(rs.getString("status"));
                s.setDepartmentCode(rs.getString("department_code"));
                s.setDepartmentName(rs.getString("department_name"));
                list.add(s);
            }
        }
        return list;
    }

    private List<StudentAlert> loadTopPerformers(Connection conn) throws SQLException {
        String sql = "SELECT s.student_id, s.roll_number, CONCAT(s.first_name, ' ', s.last_name) AS full_name, "
                + "d.department_code, ROUND(AVG(m.percentage), 1) AS avg_pct, COUNT(m.mark_id) AS exam_count "
                + "FROM students s "
                + "JOIN departments d ON s.department_id = d.department_id "
                + "JOIN marks m ON s.student_id = m.student_id "
                + "GROUP BY s.student_id, s.roll_number, s.first_name, s.last_name, d.department_code "
                + "ORDER BY avg_pct DESC, exam_count DESC LIMIT 5";
        List<StudentAlert> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StudentAlert alert = new StudentAlert();
                alert.setStudentId(rs.getInt("student_id"));
                alert.setRollNumber(rs.getString("roll_number"));
                alert.setFullName(rs.getString("full_name"));
                alert.setDepartmentCode(rs.getString("department_code"));
                alert.setMetricValue(rs.getDouble("avg_pct"));
                alert.setDetailText(rs.getInt("exam_count") + " exam(s)");
                list.add(alert);
            }
        }
        return list;
    }

    private List<StudentAlert> loadLowAttendanceAlerts(Connection conn) throws SQLException {
        String sql = "SELECT s.student_id, s.roll_number, CONCAT(s.first_name, ' ', s.last_name) AS full_name, "
                + "d.department_code, "
                + "ROUND(AVG(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 100.0 ELSE 0.0 END), 1) AS att_pct, "
                + "COUNT(a.attendance_id) AS total_sessions "
                + "FROM students s "
                + "JOIN departments d ON s.department_id = d.department_id "
                + "JOIN attendance a ON s.student_id = a.student_id "
                + "WHERE s.status = 'ACTIVE' "
                + "GROUP BY s.student_id, s.roll_number, s.first_name, s.last_name, d.department_code "
                + "HAVING att_pct < 75.0 "
                + "ORDER BY att_pct ASC, total_sessions DESC LIMIT 5";
        List<StudentAlert> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StudentAlert alert = new StudentAlert();
                alert.setStudentId(rs.getInt("student_id"));
                alert.setRollNumber(rs.getString("roll_number"));
                alert.setFullName(rs.getString("full_name"));
                alert.setDepartmentCode(rs.getString("department_code"));
                alert.setMetricValue(rs.getDouble("att_pct"));
                alert.setDetailText(rs.getInt("total_sessions") + " session(s)");
                list.add(alert);
            }
        }
        return list;
    }
}
