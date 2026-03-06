package com.oceanview.service;

import com.oceanview.dao.UserDAO;
import com.oceanview.model.User;
import com.oceanview.util.ValidationUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

/**
 * UserService - Business Logic for User management and authentication.
 * Implements the HotelManagementSystem.login() behavior from the class diagram.
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Authenticate user (matches class diagram: HotelManagementSystem.login())
     * @return User object if login successful, null otherwise
     */
    public User authenticate(String username, String password) {
        if (!ValidationUtil.isNotEmpty(username) || !ValidationUtil.isNotEmpty(password)) {
            return null;
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null) return null;
        if (!user.isActive()) return null;
        // BCrypt password check
        if (BCrypt.checkpw(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    /**
     * Register a new user account.
     */
    public String register(String username, String password, String confirmPassword,
                           String email, String fullName, String role) {
        // Validations
        if (!ValidationUtil.isNotEmpty(username)) return "Username is required.";
        if (!ValidationUtil.isValidUsername(username)) return "Username must be 4-20 characters (letters, numbers, underscore).";
        if (!ValidationUtil.isNotEmpty(password)) return "Password is required.";
        if (!ValidationUtil.isValidPassword(password)) return "Password must be 8+ chars with uppercase, lowercase, digit, and special character.";
        if (!password.equals(confirmPassword)) return "Passwords do not match.";
        if (!ValidationUtil.isNotEmpty(email)) return "Email is required.";
        if (!ValidationUtil.isValidEmail(email)) return "Invalid email format.";
        if (!ValidationUtil.isNotEmpty(fullName)) return "Full name is required.";
        if (userDAO.existsByUsername(username)) return "Username already exists.";
        if (userDAO.existsByEmail(email)) return "Email already registered.";

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setEmail(email.trim());
        user.setFullName(fullName.trim());
        user.setRole(role != null ? role : "USER");
        user.setActive(true);

        if (userDAO.save(user)) return "SUCCESS";
        return "Registration failed. Please try again.";
    }

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public List<User> getUsersByRole(String role) {
        return userDAO.findByRole(role);
    }

    public User findById(int id) {
        return userDAO.findById(id);
    }

    public boolean updateUser(User user) {
        return userDAO.update(user);
    }

    public boolean deactivateUser(int userId) {
        return userDAO.deactivate(userId);
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        User user = userDAO.findById(userId);
        if (user == null) return false;
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) return false;
        if (!ValidationUtil.isValidPassword(newPassword)) return false;
        return userDAO.updatePassword(userId, newPassword);
    }

    public boolean adminChangePassword(int userId, String newPassword) {
        if (!ValidationUtil.isValidPassword(newPassword)) return false;
        return userDAO.updatePassword(userId, newPassword);
    }

    public int countByRole(String role) {
        return userDAO.countByRole(role);
    }
}
