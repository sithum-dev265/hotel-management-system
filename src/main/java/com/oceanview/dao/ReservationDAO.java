package com.oceanview.dao;

import com.oceanview.model.*;
import com.oceanview.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    private GuestDAO guestDAO = new GuestDAO();
    private RoomDAO roomDAO = new RoomDAO();

    public int createReservation(Reservation res) throws SQLException {
        String sql = "INSERT INTO reservations (reservation_number, check_in_date, check_out_date, " +
                     "number_of_nights, total_bill, tax_amount, discount_amount, status, guest_id, room_id, user_id, special_requests) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, res.getReservationNumber());
            ps.setString(2, res.getCheckInDate());
            ps.setString(3, res.getCheckOutDate());
            ps.setInt(4, res.getNumberOfNights());
            ps.setDouble(5, res.getTotalBill());
            ps.setDouble(6, res.getTaxAmount());
            ps.setDouble(7, res.getDiscountAmount());
            ps.setString(8, res.getStatus());
            ps.setInt(9, res.getGuest().getId());
            ps.setInt(10, res.getRoom().getId());
            ps.setInt(11, res.getUserId());
            ps.setString(12, res.getSpecialRequests());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
            return -1;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public Reservation getReservationByNumber(String resNo) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE reservation_number = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, resNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
            return null;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public Reservation getReservationById(int id) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
            return null;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public List<Reservation> getAllReservations() throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY created_at DESC";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) list.add(mapResultSet(rs));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    public List<Reservation> getReservationsByUser(int userId) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE user_id = ? ORDER BY created_at DESC";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    public List<Reservation> getReservationsByStatus(String status) throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status = ? ORDER BY check_in_date";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return list;
    }

    public boolean updateReservationStatus(int id, String status) throws SQLException {
        String sql = "UPDATE reservations SET status=? WHERE id=?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public boolean updateReservation(Reservation res) throws SQLException {
        String sql = "UPDATE reservations SET check_in_date=?, check_out_date=?, number_of_nights=?, " +
                     "total_bill=?, tax_amount=?, discount_amount=?, status=?, special_requests=? WHERE id=?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, res.getCheckInDate());
            ps.setString(2, res.getCheckOutDate());
            ps.setInt(3, res.getNumberOfNights());
            ps.setDouble(4, res.getTotalBill());
            ps.setDouble(5, res.getTaxAmount());
            ps.setDouble(6, res.getDiscountAmount());
            ps.setString(7, res.getStatus());
            ps.setString(8, res.getSpecialRequests());
            ps.setInt(9, res.getId());
            return ps.executeUpdate() > 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public int getTotalReservationsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) return rs.getInt(1);
            return 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_bill),0) FROM reservations WHERE status NOT IN ('CANCELLED')";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) return rs.getDouble(1);
            return 0;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    public String generateReservationNumber() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            int count = rs.next() ? rs.getInt(1) : 0;
            return "OVR-" + String.format("%05d", count + 1);
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }

    private Reservation mapResultSet(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setReservationNumber(rs.getString("reservation_number"));
        r.setCheckInDate(rs.getString("check_in_date"));
        r.setCheckOutDate(rs.getString("check_out_date"));
        r.setNumberOfNights(rs.getInt("number_of_nights"));
        r.setTotalBill(rs.getDouble("total_bill"));
        r.setTaxAmount(rs.getDouble("tax_amount"));
        r.setDiscountAmount(rs.getDouble("discount_amount"));
        r.setStatus(rs.getString("status"));
        r.setUserId(rs.getInt("user_id"));
        r.setSpecialRequests(rs.getString("special_requests"));
        r.setCreatedAt(rs.getString("created_at"));

        int guestId = rs.getInt("guest_id");
        int roomId = rs.getInt("room_id");
        try {
            Guest g = guestDAO.getGuestById(guestId);
            Room rm = roomDAO.getRoomById(roomId);
            r.setGuest(g);
            r.setRoom(rm);
        } catch (Exception e) { /* ignore */ }
        return r;
    }
}
