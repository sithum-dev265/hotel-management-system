package com.oceanview.servlet;

import com.oceanview.service.UserService;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * RegisterServlet - Handles new user registration (POST /api/auth/register)
 */
@WebServlet("/api/auth/register")
public class RegisterServlet extends HttpServlet {

    private final UserService userService = new UserService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String email = req.getParameter("email");
        String fullName = req.getParameter("fullName");

        Map<String, Object> result = new HashMap<>();

        String outcome = userService.register(username, password, confirmPassword, email, fullName, "USER");

        if ("SUCCESS".equals(outcome)) {
            result.put("success", true);
            result.put("message", "Registration successful! Please login.");
        } else {
            resp.setStatus(400);
            result.put("success", false);
            result.put("message", outcome);
        }

        resp.getWriter().write(gson.toJson(result));
    }
}
