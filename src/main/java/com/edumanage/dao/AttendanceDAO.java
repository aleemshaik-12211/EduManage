package com.edumanage.dao;

import com.edumanage.model.Attendance;
import com.edumanage.util.DBConnection;
import com.edumanage.util.DataAccessException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data access object for {@code attendance} recording, filtering, and analytics.
 */
public class AttendanceDAO {

    public List<Attendance> findFiltered(Integer studentId, Integer subjectId, Date date, String status) {
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (studentId != null && studentId > 0) {
            conditions.add("a.student_id = ?");
            params.add(studentId);
        }
        if (subjectId != null && subjectId > 0) {
            conditions.add("a.subject_id = ?");
            params.add(subjectId);
        }
        if (date != null) {
            conditions.add("a.attendance_date = ?");
            params.add(date);
        }
        if (status != null && !status.isBlank()) {
            conditions.add("a.status = ?");
            params.add(status.trim().toUpperCase());
        }

        String where = conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
        String sql = baseSelect() + where
                + " ORDER BY a.attendance_date DESC, s.roll_number ASC, sub.subject_code ASC LIMIT 200";

        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch attendance records", ex);
        }
    }

    public List<Attendance> findByStudentId(int studentId) {
        String sql = baseSelect() + " WHERE a.student_id = ? ORDER BY a.attendance_date DESC";
        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch student attendance", ex);
        }
    }

    public Map<String, Integer> getStudentAttendanceSummary(int studentId) {
        Map<String, Integer> summary = new LinkedHashMap<>();
        summary.put("TOTAL", 0);
        summary.put("PRESENT", 0);
        summary.put("ABSENT", 0);
        summary.put("LATE", 0);
        summary.put("EXCUSED", 0);

        String sql = "SELECT status, COUNT(*) AS cnt FROM attendance WHERE student_id = ? GROUP BY status";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                int total = 0;
                while (rs.next()) {
                    int cnt = rs.getInt("cnt");
                    summary.put(rs.getString("status"), cnt);
                    total += cnt;
                }
                summary.put("TOTAL", total);
            }
            return summary;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to compute student attendance summary", ex);
        }
    }

    public void upsert(Attendance attendance) {
        String sql = "INSERT INTO attendance (student_id, subject_id, attendance_date, status, remarks, recorded_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks), "
                + "recorded_by = VALUES(recorded_by)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attendance.getStudentId());
            ps.setInt(2, attendance.getSubjectId());
            ps.setDate(3, attendance.getAttendanceDate());
            ps.setString(4, attendance.getStatus());
            ps.setString(5, attendance.getRemarks());
            if (attendance.getRecordedBy() != null) {
                ps.setInt(6, attendance.getRecordedBy());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save attendance record", ex);
        }
    }

    /**
     * Atomically upserts a batch of attendance entries inside a single JDBC transaction.
     */
    public int upsertBatch(List<Attendance> entries) {
        if (entries == null || entries.isEmpty()) {
            return 0;
        }
        String sql = "INSERT INTO attendance (student_id, subject_id, attendance_date, status, remarks, recorded_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks), "
                + "recorded_by = VALUES(recorded_by)";

        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Attendance attendance : entries) {
                    ps.setInt(1, attendance.getStudentId());
                    ps.setInt(2, attendance.getSubjectId());
                    ps.setDate(3, attendance.getAttendanceDate());
                    ps.setString(4, attendance.getStatus());
                    ps.setString(5, attendance.getRemarks());
                    if (attendance.getRecordedBy() != null) {
                        ps.setInt(6, attendance.getRecordedBy());
                    } else {
                        ps.setNull(6, Types.INTEGER);
                    }
                    ps.addBatch();
                }
                int[] results = ps.executeBatch();
                conn.commit();
                return results.length;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save bulk attendance batch", ex);
        }
    }

    public boolean delete(int attendanceId) {
        String sql = "DELETE FROM attendance WHERE attendance_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attendanceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete attendance record", ex);
        }
    }

    private String baseSelect() {
        return "SELECT a.attendance_id, a.student_id, s.roll_number, "
                + "CONCAT(s.first_name, ' ', s.last_name) AS student_name, "
                + "a.subject_id, sub.subject_code, sub.subject_name, "
                + "a.attendance_date, a.status, a.remarks, a.recorded_by, a.created_at "
                + "FROM attendance a "
                + "JOIN students s ON a.student_id = s.student_id "
                + "JOIN subjects sub ON a.subject_id = sub.subject_id";
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setAttendanceId(rs.getInt("attendance_id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setRollNumber(rs.getString("roll_number"));
        a.setStudentName(rs.getString("student_name"));
        a.setSubjectId(rs.getInt("subject_id"));
        a.setSubjectCode(rs.getString("subject_code"));
        a.setSubjectName(rs.getString("subject_name"));
        a.setAttendanceDate(rs.getDate("attendance_date"));
        a.setStatus(rs.getString("status"));
        a.setRemarks(rs.getString("remarks"));
        int recBy = rs.getInt("recorded_by");
        a.setRecordedBy(rs.wasNull() ? null : recBy);
        a.setCreatedAt(rs.getTimestamp("created_at"));
        return a;
    }
}
