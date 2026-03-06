package com.oceanview.servlet;

import com.oceanview.dao.UserDAO;
import com.oceanview.model.User;
import com.oceanview.service.AuthService;
import com.oceanview.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/users/*")
public class UserManagementServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private AuthService authService = new AuthService();

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null && "ADMIN".equals(s.getAttribute("userRole"));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request)) { ResponseUtil.sendError(response, "Admin access required."); return; }
        try {
            List<User> users = userDAO.getAllUsers();
            // Remove passwords before sending
            users.forEach(u -> u.setPassword(""));
            ResponseUtil.sendSuccess(response, "OK", users);
        } catch (Exception e) {
            ResponseUtil.sendError(response, "Error: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request)) { ResponseUtil.sendError(response, "Admin access required."); return; }
        String path = request.getPathInfo();
        try {
            if ("/create".equals(path)) {
                String username = request.getParameter("username");
                String password = request.getParameter("password");
                String email = request.getParameter("email");
                String fullName = request.getParameter("fullName");
                String role = request.getParameter("role");
                String result = authService.register(username, password, email, fullName, role);
                if ("SUCCESS".equals(result)) ResponseUtil.sendSuccess(response, "User created.");
                else ResponseUtil.sendError(response, result);
            } else if (path != null && path.startsWith("/deactivate/")) {
                int id = Integer.parseInt(path.substring(12));
                boolean done = userDAO.deactivateUser(id);
                if (done) ResponseUtil.sendSuccess(response, "User deactivated.");
                else ResponseUtil.sendError(response, "Failed.");
            } else if (path != null && path.startsWith("/update/")) {
                int id = Integer.parseInt(path.substring(8));
                User user = userDAO.getUserById(id);
                if (user == null) { ResponseUtil.sendError(response, "User not found."); return; }
                user.setEmail(request.getParameter("email"));
                user.setFullName(request.getParameter("fullName"));
                user.setRole(request.getParameter("role"));
                boolean done = userDAO.updateUser(user);
                if (done) ResponseUtil.sendSuccess(response, "User updated.");
                else ResponseUtil.sendError(response, "Update failed.");
            }
        } catch (Exception e) {
            ResponseUtil.sendError(response, "Error: " + e.getMessage());
        }
    }
}
