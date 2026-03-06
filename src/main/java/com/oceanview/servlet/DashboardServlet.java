package com.oceanview.servlet;

import com.oceanview.dao.RoomDAO;
import com.oceanview.model.User;
import com.oceanview.service.ReservationService;
import com.oceanview.service.UserService;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * DashboardServlet - Provides dashboard statistics and session info.
 */
@WebServlet("/api/dashboard/*")
public class DashboardServlet extends HttpServlet {

    private final ReservationService reservationService = new ReservationService();
    private final UserService userService = new UserService();
    private final RoomDAO roomDAO = new RoomDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        Map<String, Object> result = new HashMap<>();

        String pathInfo = req.getPathInfo();

        if ("/session".equals(pathInfo)) {
            if (session != null && session.getAttribute("loggedInUser") != null) {
                User user = (User) session.getAttribute("loggedInUser");
                result.put("loggedIn", true);
                result.put("username", user.getUsername());
                result.put("fullName", user.getFullName());
                result.put("role", user.getRole());
                result.put("userId", user.getId());
            } else {
                result.put("loggedIn", false);
            }
            resp.getWriter().write(gson.toJson(result));
            return;
        }

        if (session == null || session.getAttribute("loggedInUser") == null) {
            resp.setStatus(401);
            result.put("success", false);
            result.put("message", "Not authenticated.");
            resp.getWriter().write(gson.toJson(result));
            return;
        }

        if ("/stats".equals(pathInfo)) {
            result.put("success", true);
            result.put("totalReservations", reservationService.getTotalReservations());
            result.put("confirmedReservations", reservationService.getReservationCountByStatus("CONFIRMED"));
            result.put("checkedIn", reservationService.getReservationCountByStatus("CHECKED_IN"));
            result.put("cancelled", reservationService.getReservationCountByStatus("CANCELLED"));
            result.put("totalRevenue", reservationService.getTotalRevenue());
            result.put("totalRooms", roomDAO.countTotal());
            result.put("availableRooms", roomDAO.countAvailable());
            result.put("totalUsers", userService.countByRole("USER"));
            result.put("totalStaff", userService.countByRole("STAFF"));
        }

        resp.getWriter().write(gson.toJson(result));
    }
}
