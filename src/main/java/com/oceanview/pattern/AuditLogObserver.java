package com.oceanview.pattern;

import com.oceanview.model.Reservation;
import com.oceanview.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AuditLogObserver implements ReservationObserver {

    private final DatabaseConnection db = DatabaseConnection.getInstance();

    @Override
    public void onReservationCreated(Reservation reservation) {
        log(0, "RESERVATION_CREATED",
            "New reservation created: " + reservation.getReservationNumber() +
            " | Guest: " + (reservation.getGuest() != null ? reservation.getGuest().getName() : "Unknown") +
            " | Room: " + (reservation.getRoom() != null ? reservation.getRoom().getRoomNumber() : "Unknown"));
    }

    @Override
    public void onReservationUpdated(Reservation reservation) {
        log(0, "RESERVATION_UPDATED",
            "Reservation updated: " + reservation.getReservationNumber() +
            " | Status: " + reservation.getStatus());
    }

    @Override
    public void onReservationCancelled(Reservation reservation) {
        log(0, "RESERVATION_CANCELLED",
            "Reservation cancelled: " + reservation.getReservationNumber() +
            " | Guest: " + (reservation.getGuest() != null ? reservation.getGuest().getName() : "Unknown"));
    }

    private void log(int userId, String action, String details) {
        String sql = "INSERT INTO audit_logs (user_id, action, details) VALUES (?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("AuditLogObserver.log error: " + e.getMessage());
        }
    }
}
