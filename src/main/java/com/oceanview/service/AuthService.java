package com.oceanview.service;

import com.oceanview.dao.UserDAO;
import com.oceanview.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class AuthService {

    private UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) return null;
        if (password == null || password.trim().isEmpty()) return null;
        User user = userDAO.getUserByUsername(username.trim());
        if (user == null) return null;
        if (!user.isActive()) return null;
        if (BCrypt.checkpw(password, user.getPassword())) return user;
        return null;
    }

    public String register(String username, String password, String email, String fullName, String role) throws SQLException {
        // Validation
        if (username == null || username.trim().length() < 3) return "Username must be at least 3 characters.";
        if (!username.matches("[a-zA-Z0-9_]+")) return "Username can only contain letters, numbers and underscores.";
        if (password == null || password.length() < 6) return "Password must be at least 6 characters.";
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) return "Invalid email address.";
        if (fullName == null || fullName.trim().isEmpty()) return "Full name is required.";

        if (userDAO.usernameExists(username.trim())) return "Username already exists.";
        if (userDAO.emailExists(email.trim())) return "Email already registered.";

        User user = new User(username.trim(), password, email.trim(), fullName.trim(), role != null ? role : "GUEST");
        boolean created = userDAO.createUser(user);
        return created ? "SUCCESS" : "Registration failed. Please try again.";
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) throws SQLException {
        User user = userDAO.getUserById(userId);
        if (user == null) return false;
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) return false;
        if (newPassword == null || newPassword.length() < 6) return false;
        return userDAO.updatePassword(userId, newPassword);
    }
}
