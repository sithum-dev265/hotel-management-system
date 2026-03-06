package com.oceanview.servlet;

import com.oceanview.model.User;
import com.oceanview.service.UserService;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


@WebServlet("/api/auth/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        Map<String, Object> result = new HashMap<>();

        User user = userService.authenticate(username, password);

        if (user != null) {
            // Create session
            HttpSession session = req.getSession(true);
            session.setAttribute("loggedInUser", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userRole", user.getRole());
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            result.put("success", true);
            result.put("role", user.getRole());
            result.put("username", user.getUsername());
            result.put("fullName", user.getFullName());
            result.put("message", "Login successful! Welcome, " + user.getFullName());
        } else {
            resp.setStatus(401);
            result.put("success", false);
            result.put("message", "Invalid username or password.");
        }

        resp.getWriter().write(gson.toJson(result));
    }
}
