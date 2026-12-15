package com.edumanage.controller;

import com.edumanage.model.Admin;
import com.edumanage.service.ActivityLogService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Shared helper base class for EduManage servlet controllers.
 */
public abstract class BaseServlet extends HttpServlet {
    private final ActivityLogService activityLogService = new ActivityLogService();

    protected void audit(HttpServletRequest req, String actionType, String entityType, String description) {
        activityLogService.record(getCurrentAdminId(req), actionType, entityType, description, req.getRemoteAddr());
    }

    protected Admin getCurrentAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute("admin");
        return attr instanceof Admin ? (Admin) attr : null;
    }

    protected Integer getCurrentAdminId(HttpServletRequest req) {
        Admin admin = getCurrentAdmin(req);
        return admin != null ? admin.getAdminId() : null;
    }

    protected void setFlashSuccess(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute("flashSuccess", message);
    }

    protected void setFlashError(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute("flashError", message);
    }

    /**
     * Moves one-time session flash messages into request attributes for rendering.
     */
    protected void consumeFlashMessages(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object success = session.getAttribute("flashSuccess");
        if (success != null) {
            req.setAttribute("flashSuccess", success);
            session.removeAttribute("flashSuccess");
        }
        Object error = session.getAttribute("flashError");
        if (error != null) {
            req.setAttribute("flashError", error);
            session.removeAttribute("flashError");
        }
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }
}
