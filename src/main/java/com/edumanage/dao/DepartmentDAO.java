package com.edumanage.dao;

import com.edumanage.model.Department;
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
 * Data access object for {@code departments} CRUD and aggregate counts.
 */
public class DepartmentDAO {

    public List<Department> findAllWithCounts() {
        String sql = "SELECT d.department_id, d.department_code, d.department_name, "
                + "d.head_of_department, d.description, d.created_at, d.updated_at, "
                + "(SELECT COUNT(*) FROM students s WHERE s.department_id = d.department_id) AS student_count, "
                + "(SELECT COUNT(*) FROM subjects sub WHERE sub.department_id = d.department_id) AS subject_count "
                + "FROM departments d ORDER BY d.department_name ASC";
        List<Department> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs, true));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch departments with counts", ex);
        }
    }

    public List<Department> findAll() {
        String sql = "SELECT department_id, department_code, department_name, "
                + "head_of_department, description, created_at, updated_at "
                + "FROM departments ORDER BY department_name ASC";
        List<Department> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs, false));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch departments", ex);
        }
    }

    public Optional<Department> findById(int departmentId) {
        String sql = "SELECT d.department_id, d.department_code, d.department_name, "
                + "d.head_of_department, d.description, d.created_at, d.updated_at, "
                + "(SELECT COUNT(*) FROM students s WHERE s.department_id = d.department_id) AS student_count, "
                + "(SELECT COUNT(*) FROM subjects sub WHERE sub.department_id = d.department_id) AS subject_count "
                + "FROM departments d WHERE d.department_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs, true));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find department by id", ex);
        }
    }

    public boolean existsByCode(String code, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT 1 FROM departments WHERE UPPER(department_code) = UPPER(?) LIMIT 1"
                : "SELECT 1 FROM departments WHERE UPPER(department_code) = UPPER(?) AND department_id <> ? LIMIT 1";
        return existsQuery(sql, code, excludeId);
    }

    public boolean existsByName(String name, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT 1 FROM departments WHERE LOWER(department_name) = LOWER(?) LIMIT 1"
                : "SELECT 1 FROM departments WHERE LOWER(department_name) = LOWER(?) AND department_id <> ? LIMIT 1";
        return existsQuery(sql, name, excludeId);
    }

    private boolean existsQuery(String sql, String value, Integer excludeId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to check department uniqueness", ex);
        }
    }

    public int insert(Department department) {
        String sql = "INSERT INTO departments (department_code, department_name, head_of_department, description) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, department.getDepartmentCode());
            ps.setString(2, department.getDepartmentName());
            ps.setString(3, department.getHeadOfDepartment());
            ps.setString(4, department.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create department", ex);
        }
    }

    public boolean update(Department department) {
        String sql = "UPDATE departments SET department_code = ?, department_name = ?, "
                + "head_of_department = ?, description = ? WHERE department_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department.getDepartmentCode());
            ps.setString(2, department.getDepartmentName());
            ps.setString(3, department.getHeadOfDepartment());
            ps.setString(4, department.getDescription());
            ps.setInt(5, department.getDepartmentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update department", ex);
        }
    }

    public boolean delete(int departmentId) {
        String sql = "DELETE FROM departments WHERE department_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete department", ex);
        }
    }

    public int countStudents(int departmentId) {
        String sql = "SELECT COUNT(*) FROM students WHERE department_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count students in department", ex);
        }
    }

    public int countSubjects(int departmentId) {
        String sql = "SELECT COUNT(*) FROM subjects WHERE department_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count subjects in department", ex);
        }
    }

    private Department mapRow(ResultSet rs, boolean includeCounts) throws SQLException {
        Department d = new Department();
        d.setDepartmentId(rs.getInt("department_id"));
        d.setDepartmentCode(rs.getString("department_code"));
        d.setDepartmentName(rs.getString("department_name"));
        d.setHeadOfDepartment(rs.getString("head_of_department"));
        d.setDescription(rs.getString("description"));
        d.setCreatedAt(rs.getTimestamp("created_at"));
        d.setUpdatedAt(rs.getTimestamp("updated_at"));
        if (includeCounts) {
            d.setStudentCount(rs.getInt("student_count"));
            d.setSubjectCount(rs.getInt("subject_count"));
        }
        return d;
    }
}
