package com.oceanview.servlet;

import com.oceanview.model.User;
import com.oceanview.service.AuthService;
import com.oceanview.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {

    private AuthService authService = new AuthService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getPathInfo();

        try {
            if ("/login".equals(path)) {
                String username = request.getParameter("username");
                String password = request.getParameter("password");
                User user = authService.login(username, password);
                if (user != null) {
                    HttpSession session = request.getSession(true);
                    session.setAttribute("loggedInUser", user);
                    session.setAttribute("userId", user.getId());
                    session.setAttribute("userRole", user.getRole());
                    session.setMaxInactiveInterval(30 * 60);
                    java.util.Map<String, Object> data = new java.util.HashMap<>();
                    data.put("id", user.getId());
                    data.put("username", user.getUsername());
                    data.put("role", user.getRole());
                    data.put("fullName", user.getFullName());
                    ResponseUtil.sendSuccess(response, "Login successful", data);
                } else {
                    ResponseUtil.sendError(response, "Invalid username or password.");
                }
            } else if ("/register".equals(path)) {
                String username = request.getParameter("username");
                String password = request.getParameter("password");
                String email = request.getParameter("email");
                String fullName = request.getParameter("fullName");
                String role = "GUEST"; // Default role for self-registration
                String result = authService.register(username, password, email, fullName, role);
                if ("SUCCESS".equals(result)) {
                    ResponseUtil.sendSuccess(response, "Registration successful! Please login.");
                } else {
                    ResponseUtil.sendError(response, result);
                }
            } else if ("/logout".equals(path)) {
                HttpSession session = request.getSession(false);
                if (session != null) session.invalidate();
                ResponseUtil.sendSuccess(response, "Logged out successfully.");
            } else if ("/change-password".equals(path)) {
                HttpSession session = request.getSession(false);
                if (session == null || session.getAttribute("userId") == null) {
                    ResponseUtil.sendError(response, "Not authenticated.");
                    return;
                }
                int userId = (int) session.getAttribute("userId");
                String oldPass = request.getParameter("oldPassword");
                String newPass = request.getParameter("newPassword");
                boolean changed = authService.changePassword(userId, oldPass, newPass);
                if (changed) ResponseUtil.sendSuccess(response, "Password changed successfully.");
                else ResponseUtil.sendError(response, "Current password is incorrect or new password too short.");
            } else {
                response.sendError(404);
            }
        } catch (Exception e) {
            ResponseUtil.sendError(response, "Server error: " + e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        if ("/status".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("loggedInUser") != null) {
                User user = (User) session.getAttribute("loggedInUser");
                java.util.Map<String, Object> data = new java.util.HashMap<>();
                data.put("loggedIn", true);
                data.put("username", user.getUsername());
                data.put("role", user.getRole());
                data.put("fullName", user.getFullName());
                ResponseUtil.sendJson(response, data);
            } else {
                java.util.Map<String, Object> data = new java.util.HashMap<>();
                data.put("loggedIn", false);
                ResponseUtil.sendJson(response, data);
            }
        }
    }
}
