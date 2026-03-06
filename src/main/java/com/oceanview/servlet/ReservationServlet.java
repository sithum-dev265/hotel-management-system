package com.oceanview.servlet;

import com.google.gson.Gson;
import com.oceanview.model.Reservation;
import com.oceanview.model.User;
import com.oceanview.service.ReservationService;
import com.oceanview.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.*;

@WebServlet("/api/reservations/*")
public class ReservationServlet extends HttpServlet {

    private ReservationService reservationService = new ReservationService();
    private Gson gson = new Gson();

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null && s.getAttribute("loggedInUser") != null;
    }

    private boolean isAdminOrStaff(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return false;
        String role = (String) s.getAttribute("userRole");
        return "ADMIN".equals(role) || "STAFF".equals(role);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAuthenticated(request)) { ResponseUtil.sendError(response, "Unauthorized"); return; }
        String path = request.getPathInfo();
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("loggedInUser");

        try {
            if (path == null || "/".equals(path)) {
                List<Reservation> list;
                if (isAdminOrStaff(request)) {
                    String status = request.getParameter("status");
                    if (status != null && !status.isEmpty()) {
                        list = reservationService.getAllReservations().stream()
                               .filter(r -> r.getStatus().equals(status))
                               .collect(java.util.stream.Collectors.toList());
                    } else {
                        list = reservationService.getAllReservations();
                    }
                } else {
                    list = reservationService.getMyReservations(user.getId());
                }
                ResponseUtil.sendSuccess(response, "OK", list);
            } else if (path.startsWith("/search")) {
                String resNo = request.getParameter("resNo");
                if (resNo == null || resNo.trim().isEmpty()) {
                    ResponseUtil.sendError(response, "Reservation number required."); return;
                }
                Reservation res = reservationService.getReservation(resNo.trim().toUpperCase());
                if (res == null) ResponseUtil.sendError(response, "Reservation not found.");
                else ResponseUtil.sendSuccess(response, "Found", res);
            } else if (path.startsWith("/stats") && isAdminOrStaff(request)) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("total", reservationService.getTotalCount());
                stats.put("revenue", reservationService.getTotalRevenue());
                ResponseUtil.sendJson(response, stats);
            } else {
                response.sendError(404);
            }
        } catch (Exception e) {
            ResponseUtil.sendError(response, "Error: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAuthenticated(request)) { ResponseUtil.sendError(response, "Unauthorized"); return; }
        request.setCharacterEncoding("UTF-8");
        String path = request.getPathInfo();
        HttpSession session = request.getSession(false);
        int userId = (int) session.getAttribute("userId");

        try {
            if (path == null || "/".equals(path) || "/create".equals(path)) {
                String guestName = request.getParameter("guestName");
                String address = request.getParameter("address");
                String contact = request.getParameter("contact");
                String email = request.getParameter("email");
                String nic = request.getParameter("nic");
                String roomIdStr = request.getParameter("roomId");
                String checkIn = request.getParameter("checkIn");
                String checkOut = request.getParameter("checkOut");
                String specialRequests = request.getParameter("specialRequests");

                if (roomIdStr == null || roomIdStr.isEmpty()) {
                    ResponseUtil.sendError(response, "ERROR: Room must be selected."); return;
                }
                int roomId = Integer.parseInt(roomIdStr);
                String result = reservationService.createReservation(guestName, address, contact, email, nic,
                        roomId, checkIn, checkOut, specialRequests, userId);
                if (result.startsWith("SUCCESS:")) {
                    String resNo = result.substring(8);
                    Reservation created = reservationService.getReservation(resNo);
                    ResponseUtil.sendSuccess(response, "Reservation created! Number: " + resNo, created);
                } else {
                    ResponseUtil.sendError(response, result.replace("ERROR: ", ""));
                }
            } else if (path.startsWith("/cancel/")) {
                int resId = Integer.parseInt(path.substring(8));
                boolean cancelled = reservationService.cancelReservation(resId);
                if (cancelled) ResponseUtil.sendSuccess(response, "Reservation cancelled.");
                else ResponseUtil.sendError(response, "Could not cancel reservation.");
            } else if (path.startsWith("/checkin/") && isAdminOrStaff(request)) {
                int resId = Integer.parseInt(path.substring(9));
                boolean done = reservationService.checkIn(resId);
                if (done) ResponseUtil.sendSuccess(response, "Checked in successfully.");
                else ResponseUtil.sendError(response, "Check-in failed.");
            } else if (path.startsWith("/checkout/") && isAdminOrStaff(request)) {
                int resId = Integer.parseInt(path.substring(10));
                boolean done = reservationService.checkOut(resId);
                if (done) ResponseUtil.sendSuccess(response, "Checked out successfully.");
                else ResponseUtil.sendError(response, "Check-out failed.");
            } else {
                response.sendError(404);
            }
        } catch (Exception e) {
            ResponseUtil.sendError(response, "Server error: " + e.getMessage());
        }
    }
}
