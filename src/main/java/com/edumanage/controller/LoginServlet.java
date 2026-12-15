package com.edumanage.controller;

import com.edumanage.model.Admin;
import com.edumanage.service.AuthService;
import com.edumanage.util.DataAccessException;
import com.edumanage.util.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Handles administrator login screen rendering and authentication.
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (getCurrentAdmin(req) != null) {
            redirect(req, resp, "/dashboard");
            return;
        }
        consumeFlashMessages(req);
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            Admin admin = authService.authenticate(username, password);
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute("admin", admin);
            newSession.setMaxInactiveInterval(30 * 60);
            newSession.setAttribute("flashSuccess", "Welcome back, " + admin.getFullName() + "!");
            audit(req, "LOGIN", "ADMIN", "Administrator " + admin.getUsername() + " signed in");
            redirect(req, resp, "/dashboard");
        } catch (ValidationException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("enteredUsername", username);
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        } catch (DataAccessException ex) {
            req.setAttribute("error", "Database connection error. Please ensure MySQL edumanage_db is running.");
            req.setAttribute("enteredUsername", username);
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}
