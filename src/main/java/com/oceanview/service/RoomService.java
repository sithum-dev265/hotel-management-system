package com.oceanview.service;

import com.oceanview.dao.RoomDAO;
import com.oceanview.model.Room;
import com.oceanview.pattern.RoomFactory;

import java.sql.SQLException;
import java.util.List;

public class RoomService {

    private RoomDAO roomDAO = new RoomDAO();

    public List<Room> getAllRooms() throws SQLException {
        return roomDAO.getAllRooms();
    }

    public List<Room> getAvailableRooms(String checkIn, String checkOut) throws SQLException {
        return roomDAO.getAvailableRooms(checkIn, checkOut);
    }

    public Room getRoomById(int id) throws SQLException {
        return roomDAO.getRoomById(id);
    }

    public String addRoom(String type, String number) throws SQLException {
        if (number == null || number.trim().isEmpty()) return "ERROR: Room number required.";
        Room room = RoomFactory.createRoom(type, number.trim().toUpperCase());
        int id = roomDAO.createRoom(room);
        return id > 0 ? "SUCCESS" : "ERROR: Could not create room.";
    }

    public boolean updateRoomStatus(int id, String status) throws SQLException {
        return roomDAO.updateRoomStatus(id, status);
    }

    public boolean updateRoom(Room room) throws SQLException {
        return roomDAO.updateRoom(room);
    }
}
