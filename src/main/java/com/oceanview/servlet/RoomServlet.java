package com.oceanview.servlet;

import com.oceanview.model.Room;
import com.oceanview.service.RoomService;
import com.oceanview.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/rooms/*")
public class RoomServlet extends HttpServlet {

    private RoomService roomService = new RoomService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();
        try {
            if (path == null || "/".equals(path)) {
                List<Room> rooms = roomService.getAllRooms();
                ResponseUtil.sendSuccess(response, "OK", rooms);
            } else if ("/available".equals(path)) {
                String checkIn = request.getParameter("checkIn");
                String checkOut = request.getParameter("checkOut");
                if (checkIn == null || checkOut == null) {
                    ResponseUtil.sendError(response, "checkIn and checkOut required."); return;
                }
                List<Room> rooms = roomService.getAvailableRooms(checkIn, checkOut);
                ResponseUtil.sendSuccess(response, "OK", rooms);
            } else if (path.startsWith("/")) {
                try {
                    int id = Integer.parseInt(path.substring(1));
                    Room room = roomService.getRoomById(id);
                    if (room != null) ResponseUtil.sendSuccess(response, "OK", room);
                    else ResponseUtil.sendError(response, "Room not found.");
                } catch (NumberFormatException e) {
                    response.sendError(400);
                }
            }
        } catch (Exception e) {
            ResponseUtil.sendError(response, "Error: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("userRole"))) {
            ResponseUtil.sendError(response, "Admin access required."); return;
        }
        String path = request.getPathInfo();
        try {
            if (path == null || "/".equals(path) || "/create".equals(path)) {
                String type = request.getParameter("type");
                String number = request.getParameter("number");
                String result = roomService.addRoom(type, number);
                if ("SUCCESS".equals(result)) ResponseUtil.sendSuccess(response, "Room added successfully.");
                else ResponseUtil.sendError(response, result.replace("ERROR: ", ""));
            } else if (path.startsWith("/status/")) {
                int id = Integer.parseInt(path.substring(8));
                String status = request.getParameter("status");
                boolean updated = roomService.updateRoomStatus(id, status);
                if (updated) ResponseUtil.sendSuccess(response, "Room status updated.");
                else ResponseUtil.sendError(response, "Update failed.");
            }
        } catch (Exception e) {
            ResponseUtil.sendError(response, "Error: " + e.getMessage());
        }
    }
}
