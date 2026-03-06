package com.oceanview.dao;

import com.oceanview.model.Reservation;
import com.oceanview.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ReservationDAO - Data Access Object for Reservation entities
 */
public class ReservationDAO {

    private final DatabaseConnection db = DatabaseConnection.getInstance();

    // -------------------------------
    // SAVE RESERVATION
    // -------------------------------
    public boolean save(Reservation reservation) {
        String sql = "INSERT INTO reservations " +
                "(guest_name, address, contact_number, room_type, check_in_date, check_out_date, status) " +
                "VALUES (?,?,?,?,?,?,?)";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, reservation.getGuestName());
            ps.setString(2, reservation.getAddress());
            ps.setString(3, reservation.getContactNumber());
            ps.setString(4, reservation.getRoomType());
            ps.setDate(5, Date.valueOf(reservation.getCheckInDate()));
            ps.setDate(6, Date.valueOf(reservation.getCheckOutDate()));
            ps.setString(7, reservation.getStatus());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    reservation.setId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("ReservationDAO.save error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------
    // FIND RESERVATION BY ID  ✅ FIX
    // -------------------------------
    public Reservation findById(int id) {
        String sql = "SELECT * FROM reservations WHERE id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapReservation(rs);
            }
        } catch (SQLException e) {
            System.err.println("ReservationDAO.findById error: " + e.getMessage());
        }
        return null;
    }

    // -------------------------------
    // FIND ALL RESERVATIONS
    // -------------------------------
    public List<Reservation> findAll() {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY id DESC";

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapReservation(rs));
            }
        } catch (SQLException e) {
            System.err.println("ReservationDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    // -------------------------------
    // UPDATE STATUS
    // -------------------------------
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE reservations SET status=? WHERE id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ReservationDAO.updateStatus error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------
    // DELETE RESERVATION
    // -------------------------------
    public boolean delete(int id) {
        String sql = "DELETE FROM reservations WHERE id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ReservationDAO.delete error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------
    // MAP RESULTSET → RESERVATION
    // -------------------------------
    private Reservation mapReservation(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setGuestName(rs.getString("guest_name"));
        r.setAddress(rs.getString("address"));
        r.setContactNumber(rs.getString("contact_number"));
        r.setRoomType(rs.getString("room_type"));
        r.setCheckInDate(rs.getDate("check_in_date").toLocalDate());
        r.setCheckOutDate(rs.getDate("check_out_date").toLocalDate());
        r.setStatus(rs.getString("status"));
        return r;
    }
}