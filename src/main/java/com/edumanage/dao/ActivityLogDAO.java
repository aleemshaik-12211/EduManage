package com.edumanage.dao;

import com.edumanage.model.ActivityLog;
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
 * Data access object for {@code activity_logs} audit trail records.
 */
public class ActivityLogDAO {

    public void insert(ActivityLog log) {
        String sql = "INSERT INTO activity_logs (admin_id, action_type, entity_type, description, ip_address) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (log.getAdminId() != null) {
                ps.setInt(1, log.getAdminId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, log.getActionType());
            ps.setString(3, log.getEntityType());
            ps.setString(4, log.getDescription());
            ps.setString(5, log.getIpAddress());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to insert activity log", ex);
        }
    }

    public List<ActivityLog> findRecentFiltered(String actionType, int limit) {
        List<Object> params = new ArrayList<>();
        String where = "";
        if (actionType != null && !actionType.isBlank()) {
            where = " WHERE l.action_type = ?";
            params.add(actionType.trim().toUpperCase());
        }
        int safeLimit = Math.max(1, Math.min(limit, 200));
        String sql = "SELECT l.log_id, l.admin_id, a.username, a.full_name, "
                + "l.action_type, l.entity_type, l.description, l.ip_address, l.created_at "
                + "FROM activity_logs l "
                + "LEFT JOIN admins a ON l.admin_id = a.admin_id"
                + where
                + " ORDER BY l.created_at DESC, l.log_id DESC LIMIT ?";

        List<ActivityLog> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            for (Object param : params) {
                ps.setObject(idx++, param);
            }
            ps.setInt(idx, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ActivityLog log = new ActivityLog();
                    log.setLogId(rs.getInt("log_id"));
                    int admId = rs.getInt("admin_id");
                    log.setAdminId(rs.wasNull() ? null : admId);
                    log.setAdminUsername(rs.getString("username"));
                    log.setAdminFullName(rs.getString("full_name"));
                    log.setActionType(rs.getString("action_type"));
                    log.setEntityType(rs.getString("entity_type"));
                    log.setDescription(rs.getString("description"));
                    log.setIpAddress(rs.getString("ip_address"));
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(log);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch activity logs", ex);
        }
    }
}

