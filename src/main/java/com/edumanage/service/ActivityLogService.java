package com.edumanage.service;

import com.edumanage.dao.ActivityLogDAO;
import com.edumanage.model.ActivityLog;

import java.util.List;

/**
 * Records and queries administrative audit trail events.
 */
public class ActivityLogService {
    private final ActivityLogDAO activityLogDAO;

    public ActivityLogService() {
        this(new ActivityLogDAO());
    }

    public ActivityLogService(ActivityLogDAO activityLogDAO) {
        this.activityLogDAO = activityLogDAO;
    }

    public void record(Integer adminId, String actionType, String entityType, String description, String ipAddress) {
        try {
            ActivityLog log = new ActivityLog();
            log.setAdminId(adminId);
            log.setActionType(actionType);
            log.setEntityType(entityType);
            String desc = description != null && description.length() > 490
                    ? description.substring(0, 490) + "..."
                    : description;
            log.setDescription(desc);
            log.setIpAddress(ipAddress);
            activityLogDAO.insert(log);
        } catch (RuntimeException ignored) {
            // Audit logging must not block primary academic workflows
        }
    }

    public List<ActivityLog> getRecentLogs(String actionType, int limit) {
        return activityLogDAO.findRecentFiltered(actionType, limit);
    }
}

