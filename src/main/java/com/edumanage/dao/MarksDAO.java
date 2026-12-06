package com.edumanage.dao;

import com.edumanage.model.Mark;
import com.edumanage.util.DBConnection;
import com.edumanage.util.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for {@code marks} storage, queries, and report exports.
 */
public class MarksDAO {

    public List<Mark> findFiltered(Integer studentId, Integer subjectId, String examType) {
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (studentId != null && studentId > 0) {
            conditions.add("m.student_id = ?");
            params.add(studentId);
        }
        if (subjectId != null && subjectId > 0) {
            conditions.add("m.subject_id = ?");
            params.add(subjectId);
        }
        if (examType != null && !examType.isBlank()) {
            conditions.add("m.exam_type = ?");
            params.add(examType.trim().toUpperCase());
        }

        String where = conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
        String sql = baseSelect() + where
                + " ORDER BY m.updated_at DESC, s.roll_number ASC, sub.subject_code ASC LIMIT 250";

        List<Mark> list = new ArrayList<>();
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
            throw new DataAccessException("Failed to fetch marks", ex);
        }
    }

    public List<Mark> findByStudentId(int studentId) {
        String sql = baseSelect() + " WHERE m.student_id = ? ORDER BY sub.subject_code ASC, m.exam_type ASC";
        List<Mark> list = new ArrayList<>();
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
            throw new DataAccessException("Failed to fetch student marks", ex);
        }
    }

    public void upsert(Mark mark) {
        String sql = "INSERT INTO marks (student_id, subject_id, exam_type, marks_obtained, max_marks, grade, remarks, recorded_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE marks_obtained = VALUES(marks_obtained), "
                + "max_marks = VALUES(max_marks), grade = VALUES(grade), "
                + "remarks = VALUES(remarks), recorded_by = VALUES(recorded_by)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mark.getStudentId());
            ps.setInt(2, mark.getSubjectId());
            ps.setString(3, mark.getExamType());
            ps.setBigDecimal(4, mark.getMarksObtained());
            ps.setBigDecimal(5, mark.getMaxMarks());
            ps.setString(6, mark.getGrade());
            ps.setString(7, mark.getRemarks());
            if (mark.getRecordedBy() != null) {
                ps.setInt(8, mark.getRecordedBy());
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save marks record", ex);
        }
    }

    public boolean delete(int markId) {
        String sql = "DELETE FROM marks WHERE mark_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, markId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete marks record", ex);
        }
    }

    private String baseSelect() {
        return "SELECT m.mark_id, m.student_id, s.roll_number, "
                + "CONCAT(s.first_name, ' ', s.last_name) AS student_name, "
                + "m.subject_id, sub.subject_code, sub.subject_name, "
                + "m.exam_type, m.marks_obtained, m.max_marks, m.percentage, "
                + "m.grade, m.remarks, m.recorded_by, m.created_at, m.updated_at "
                + "FROM marks m "
                + "JOIN students s ON m.student_id = s.student_id "
                + "JOIN subjects sub ON m.subject_id = sub.subject_id";
    }

    private Mark mapRow(ResultSet rs) throws SQLException {
        Mark m = new Mark();
        m.setMarkId(rs.getInt("mark_id"));
        m.setStudentId(rs.getInt("student_id"));
        m.setRollNumber(rs.getString("roll_number"));
        m.setStudentName(rs.getString("student_name"));
        m.setSubjectId(rs.getInt("subject_id"));
        m.setSubjectCode(rs.getString("subject_code"));
        m.setSubjectName(rs.getString("subject_name"));
        m.setExamType(rs.getString("exam_type"));
        m.setMarksObtained(rs.getBigDecimal("marks_obtained"));
        m.setMaxMarks(rs.getBigDecimal("max_marks"));
        m.setPercentage(rs.getBigDecimal("percentage"));
        m.setGrade(rs.getString("grade"));
        m.setRemarks(rs.getString("remarks"));
        int recBy = rs.getInt("recorded_by");
        m.setRecordedBy(rs.wasNull() ? null : recBy);
        m.setCreatedAt(rs.getTimestamp("created_at"));
        m.setUpdatedAt(rs.getTimestamp("updated_at"));
        return m;
    }
}
