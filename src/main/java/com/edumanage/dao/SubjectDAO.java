package com.edumanage.dao;

import com.edumanage.model.Subject;
import com.edumanage.util.DBConnection;
import com.edumanage.util.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data access object for {@code subjects} table operations.
 */
public class SubjectDAO {

    public List<Subject> findAll() {
        String sql = "SELECT s.subject_id, s.subject_code, s.subject_name, s.department_id, "
                + "d.department_code, d.department_name, s.semester, s.credits, s.max_marks, s.created_at "
                + "FROM subjects s "
                + "JOIN departments d ON s.department_id = d.department_id "
                + "ORDER BY d.department_code ASC, s.semester ASC, s.subject_code ASC";
        List<Subject> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch subjects", ex);
        }
    }

    public Optional<Subject> findById(int subjectId) {
        String sql = "SELECT s.subject_id, s.subject_code, s.subject_name, s.department_id, "
                + "d.department_code, d.department_name, s.semester, s.credits, s.max_marks, s.created_at "
                + "FROM subjects s "
                + "JOIN departments d ON s.department_id = d.department_id "
                + "WHERE s.subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch subject by id", ex);
        }
    }

    public boolean existsByCode(String subjectCode) {
        String sql = "SELECT 1 FROM subjects WHERE UPPER(subject_code) = UPPER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subjectCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to check subject code uniqueness", ex);
        }
    }

    public int insert(Subject subject) {
        String sql = "INSERT INTO subjects (subject_code, subject_name, department_id, semester, credits, max_marks) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setInt(3, subject.getDepartmentId());
            ps.setInt(4, subject.getSemester());
            ps.setInt(5, subject.getCredits());
            ps.setInt(6, subject.getMaxMarks());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create subject", ex);
        }
    }

    public boolean delete(int subjectId) {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete subject", ex);
        }
    }

    private Subject mapRow(ResultSet rs) throws SQLException {
        Subject s = new Subject();
        s.setSubjectId(rs.getInt("subject_id"));
        s.setSubjectCode(rs.getString("subject_code"));
        s.setSubjectName(rs.getString("subject_name"));
        s.setDepartmentId(rs.getInt("department_id"));
        s.setDepartmentCode(rs.getString("department_code"));
        s.setDepartmentName(rs.getString("department_name"));
        s.setSemester(rs.getInt("semester"));
        s.setCredits(rs.getInt("credits"));
        s.setMaxMarks(rs.getInt("max_marks"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
