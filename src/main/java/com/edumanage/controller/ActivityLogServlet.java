package com.edumanage.controller;

import com.edumanage.service.ActivityLogService;
import com.edumanage.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Displays the enterprise audit trail of administrative actions.
 */
@WebServlet("/activity")
public class ActivityLogServlet extends BaseServlet {
    private final ActivityLogService activityLogService = new ActivityLogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        consumeFlashMessages(req);
        req.setAttribute("activeNav", "activity");

        String actionType = ValidationUtil.trimToNull(req.getParameter("actionType"));
        req.setAttribute("selectedActionType", actionType);
        req.setAttribute("logs", activityLogService.getRecentLogs(actionType, 100));

        req.getRequestDispatcher("/WEB-INF/views/activity.jsp").forward(req, resp);
    }
}

