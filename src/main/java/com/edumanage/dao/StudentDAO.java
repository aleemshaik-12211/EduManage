package com.edumanage.dao;

import com.edumanage.model.PageResult;
import com.edumanage.model.Student;
import com.edumanage.util.DBConnection;
import com.edumanage.util.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data access object for {@code students} CRUD, search, filtering, sorting, and pagination.
 */
public class StudentDAO {

    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "roll_number", "s.roll_number",
            "name", "s.first_name",
            "department", "d.department_name",
            "semester", "s.semester",
            "enrollment_date", "s.enrollment_date",
            "status", "s.status",
            "student_id", "s.student_id"
    );

    public PageResult<Student> searchPaginated(String keyword, Integer departmentId, Integer semester,
                                             String status, String sortBy, String sortDir,
                                             int page, int pageSize) {
        List<Object> params = new ArrayList<>();
        String whereClause = buildWhereClause(keyword, departmentId, semester, status, params);

        String countSql = "SELECT COUNT(*) FROM students s "
                + "JOIN departments d ON s.department_id = d.department_id "
                + whereClause;

        int totalItems = 0;
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement countPs = conn.prepareStatement(countSql)) {
                bindParams(countPs, params);
                try (ResultSet rs = countPs.executeQuery()) {
                    if (rs.next()) {
                        totalItems = rs.getInt(1);
                    }
                }
            }

            int safePageSize = Math.max(1, Math.min(pageSize, 100));
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / safePageSize));
            int safePage = Math.min(Math.max(1, page), totalPages);
            int offset = (safePage - 1) * safePageSize;

            String orderColumn = SORT_COLUMNS.getOrDefault(sortBy, "s.student_id");
            String orderDir = "ASC".equalsIgnoreCase(sortDir) ? "ASC" : "DESC";

            String dataSql = baseSelect()
                    + whereClause
                    + " ORDER BY " + orderColumn + " " + orderDir + ", s.student_id DESC "
                    + "LIMIT ? OFFSET ?";

            List<Student> items = new ArrayList<>();
            try (PreparedStatement dataPs = conn.prepareStatement(dataSql)) {
                int idx = bindParams(dataPs, params);
                dataPs.setInt(idx++, safePageSize);
                dataPs.setInt(idx, offset);
                try (ResultSet rs = dataPs.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapRow(rs));
                    }
                }
            }
            return new PageResult<>(items, safePage, safePageSize, totalItems);
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to search students", ex);
        }
    }

    public List<Student> findAllForExport(String keyword, Integer departmentId, Integer semester, String status) {
        List<Object> params = new ArrayList<>();
        String whereClause = buildWhereClause(keyword, departmentId, semester, status, params);
        String sql = baseSelect() + whereClause + " ORDER BY s.roll_number ASC";

        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to export students", ex);
        }
    }

    public List<Student> findAllActiveBasic() {
        String sql = baseSelect() + " WHERE s.status = 'ACTIVE' ORDER BY s.first_name ASC, s.last_name ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list active students", ex);
        }
    }

    public List<Student> findAllBasic() {
        String sql = baseSelect() + " ORDER BY s.roll_number ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list all students", ex);
        }
    }

    public Optional<Student> findById(int studentId) {
        String sql = baseSelect() + " WHERE s.student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find student by id", ex);
        }
    }

    public boolean existsByEmail(String email, Integer excludeStudentId) {
        String sql = excludeStudentId == null
                ? "SELECT 1 FROM students WHERE LOWER(email) = LOWER(?) LIMIT 1"
                : "SELECT 1 FROM students WHERE LOWER(email) = LOWER(?) AND student_id <> ? LIMIT 1";
        return existsQuery(sql, email, excludeStudentId);
    }

    public boolean existsByRollNumber(String rollNumber, Integer excludeStudentId) {
        String sql = excludeStudentId == null
                ? "SELECT 1 FROM students WHERE UPPER(roll_number) = UPPER(?) LIMIT 1"
                : "SELECT 1 FROM students WHERE UPPER(roll_number) = UPPER(?) AND student_id <> ? LIMIT 1";
        return existsQuery(sql, rollNumber, excludeStudentId);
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
            throw new DataAccessException("Failed to verify student uniqueness", ex);
        }
    }

    public int insert(Student student) {
        String sql = "INSERT INTO students ("
                + "roll_number, first_name, last_name, email, phone, date_of_birth, gender, "
                + "address, department_id, semester, enrollment_date, status, guardian_name, guardian_phone"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setStudentFields(ps, student);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to insert student", ex);
        }
    }

    public boolean update(Student student) {
        String sql = "UPDATE students SET "
                + "roll_number = ?, first_name = ?, last_name = ?, email = ?, phone = ?, "
                + "date_of_birth = ?, gender = ?, address = ?, department_id = ?, semester = ?, "
                + "enrollment_date = ?, status = ?, guardian_name = ?, guardian_phone = ? "
                + "WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setStudentFields(ps, student);
            ps.setInt(15, student.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update student", ex);
        }
    }

    public boolean delete(int studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete student", ex);
        }
    }

    private void setStudentFields(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getRollNumber());
        ps.setString(2, s.getFirstName());
        ps.setString(3, s.getLastName());
        ps.setString(4, s.getEmail());
        ps.setString(5, s.getPhone());
        ps.setDate(6, s.getDateOfBirth());
        ps.setString(7, s.getGender());
        ps.setString(8, s.getAddress());
        ps.setInt(9, s.getDepartmentId());
        ps.setInt(10, s.getSemester());
        ps.setDate(11, s.getEnrollmentDate());
        ps.setString(12, s.getStatus());
        ps.setString(13, s.getGuardianName());
        ps.setString(14, s.getGuardianPhone());
    }

    private String baseSelect() {
        return "SELECT s.student_id, s.roll_number, s.first_name, s.last_name, s.email, s.phone, "
                + "s.date_of_birth, s.gender, s.address, s.department_id, d.department_code, "
                + "d.department_name, s.semester, s.enrollment_date, s.status, "
                + "s.guardian_name, s.guardian_phone, s.created_at, s.updated_at "
                + "FROM students s "
                + "JOIN departments d ON s.department_id = d.department_id";
    }

    private String buildWhereClause(String keyword, Integer departmentId, Integer semester,
                                    String status, List<Object> params) {
        List<String> conditions = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            conditions.add("(s.roll_number LIKE ? OR s.first_name LIKE ? OR s.last_name LIKE ? "
                    + "OR CONCAT(s.first_name, ' ', s.last_name) LIKE ? OR s.email LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (departmentId != null && departmentId > 0) {
            conditions.add("s.department_id = ?");
            params.add(departmentId);
        }
        if (semester != null && semester > 0) {
            conditions.add("s.semester = ?");
            params.add(semester);
        }
        if (status != null && !status.isBlank()) {
            conditions.add("s.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (conditions.isEmpty()) {
            return "";
        }
        return " WHERE " + String.join(" AND ", conditions);
    }

    private int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int idx = 1;
        for (Object param : params) {
            ps.setObject(idx++, param);
        }
        return idx;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setRollNumber(rs.getString("roll_number"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setDateOfBirth(rs.getDate("date_of_birth"));
        s.setGender(rs.getString("gender"));
        s.setAddress(rs.getString("address"));
        s.setDepartmentId(rs.getInt("department_id"));
        s.setDepartmentCode(rs.getString("department_code"));
        s.setDepartmentName(rs.getString("department_name"));
        s.setSemester(rs.getInt("semester"));
        s.setEnrollmentDate(rs.getDate("enrollment_date"));
        s.setStatus(rs.getString("status"));
        s.setGuardianName(rs.getString("guardian_name"));
        s.setGuardianPhone(rs.getString("guardian_phone"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        s.setUpdatedAt(rs.getTimestamp("updated_at"));
        return s;
    }
}
