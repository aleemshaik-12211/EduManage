package com.edumanage.service;

import com.edumanage.dao.AdminDAO;
import com.edumanage.model.Admin;
import com.edumanage.util.PasswordUtil;
import com.edumanage.util.ValidationException;
import com.edumanage.util.ValidationUtil;

import java.util.Optional;

/**
 * Handles administrator authentication and password verification.
 */
public class AuthService {
    private final AdminDAO adminDAO;

    public AuthService() {
        this(new AdminDAO());
    }

    public AuthService(AdminDAO adminDAO) {
        this.adminDAO = adminDAO;
    }

    /**
     * Authenticates an administrator with username and plaintext password.
     */
    public Admin authenticate(String username, String password) {
        String cleanUsername = ValidationUtil.trimToNull(username);
        if (cleanUsername == null || password == null || password.isEmpty()) {
            throw new ValidationException("Username and password are required.");
        }

        Optional<Admin> found = adminDAO.findByUsername(cleanUsername);
        if (found.isEmpty()) {
            throw new ValidationException("Invalid username or password.");
        }

        Admin admin = found.get();
        if (!PasswordUtil.verifyPassword(password, admin.getPasswordHash())) {
            throw new ValidationException("Invalid username or password.");
        }

        adminDAO.updateLastLogin(admin.getAdminId());
        return admin;
    }
}
