package com.oceanview.service;

import com.oceanview.dao.*;
import com.oceanview.model.*;
import com.oceanview.pattern.*;

import java.sql.SQLException;
import java.util.List;

public class ReservationService {

    private ReservationDAO reservationDAO = new ReservationDAO();
    private GuestDAO guestDAO = new GuestDAO();
    private RoomDAO roomDAO = new RoomDAO();
    private ReservationNotificationObserver notificationObserver = ReservationNotificationObserver.getInstance();

    public String createReservation(String guestName, String address, String contact, String email,
                                     String nic, int roomId, String checkIn, String checkOut,
                                     String specialRequests, int userId) throws SQLException {
        // Validation
        if (guestName == null || guestName.trim().isEmpty()) return "ERROR: Guest name is required.";
        if (contact == null || !contact.matches("\\d{10}")) return "ERROR: Invalid contact number (10 digits required).";
        if (email != null && !email.isEmpty() && !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) return "ERROR: Invalid email.";
        if (checkIn == null || checkOut == null || checkIn.isEmpty() || checkOut.isEmpty()) return "ERROR: Check-in and check-out dates required.";
        if (checkIn.compareTo(checkOut) >= 0) return "ERROR: Check-out must be after check-in.";
        if (checkIn.compareTo(java.time.LocalDate.now().toString()) < 0) return "ERROR: Check-in cannot be in the past.";

        // Get room
        Room room = roomDAO.getRoomById(roomId);
        if (room == null) return "ERROR: Room not found.";

        // Check availability
        List<Room> available = roomDAO.getAvailableRooms(checkIn, checkOut);
        boolean isAvailable = available.stream().anyMatch(r -> r.getId() == roomId);
        if (!isAvailable) return "ERROR: Room is not available for the selected dates.";

        // Create guest
        Guest guest = new Guest(guestName.trim(), address, contact, email, nic);
        int guestId = guestDAO.createGuest(guest);
        if (guestId == -1) return "ERROR: Failed to save guest information.";
        guest.setId(guestId);

        // Determine billing strategy
        java.time.LocalDate in = java.time.LocalDate.parse(checkIn);
        java.time.LocalDate out = java.time.LocalDate.parse(checkOut);
        int nights = (int) java.time.temporal.ChronoUnit.DAYS.between(in, out);
        BillingStrategy strategy = nights >= 14 ? new LongStayDiscountStrategy() :
                                   nights >= 7  ? new WeeklyDiscountStrategy() :
                                                  new StandardBillingStrategy();
        BillingContext billing = new BillingContext(strategy);

        // Build reservation using Builder pattern
        String resNo = reservationDAO.generateReservationNumber();
        Reservation reservation = new ReservationBuilder()
                .withReservationNumber(resNo)
                .withGuest(guest)
                .withRoom(room)
                .withCheckIn(checkIn)
                .withCheckOut(checkOut)
                .withSpecialRequests(specialRequests)
                .withUserId(userId)
                .withStatus("CONFIRMED")
                .build();

        // Override billing with strategy
        double base = room.getPricePerNight() * reservation.getNumberOfNights();
        reservation.setDiscountAmount(billing.getDiscount(room.getPricePerNight(), nights));
        reservation.setTaxAmount(base * 0.10);
        reservation.setTotalBill(billing.calculateTotal(room.getPricePerNight(), nights));

        int id = reservationDAO.createReservation(reservation);
        if (id == -1) return "ERROR: Failed to save reservation.";

        reservation.setId(id);
        notificationObserver.notifyCreated(reservation);
        return "SUCCESS:" + resNo;
    }

    public Reservation getReservation(String resNo) throws SQLException {
        return reservationDAO.getReservationByNumber(resNo);
    }

    public List<Reservation> getAllReservations() throws SQLException {
        return reservationDAO.getAllReservations();
    }

    public List<Reservation> getMyReservations(int userId) throws SQLException {
        return reservationDAO.getReservationsByUser(userId);
    }

    public boolean cancelReservation(int id) throws SQLException {
        Reservation res = reservationDAO.getReservationById(id);
        if (res == null) return false;
        boolean result = reservationDAO.updateReservationStatus(id, "CANCELLED");
        if (result) notificationObserver.notifyCancelled(res);
        return result;
    }

    public boolean checkIn(int id) throws SQLException {
        return reservationDAO.updateReservationStatus(id, "CHECKED_IN");
    }

    public boolean checkOut(int id) throws SQLException {
        Reservation res = reservationDAO.getReservationById(id);
        boolean result = reservationDAO.updateReservationStatus(id, "CHECKED_OUT");
        if (result && res != null) {
            roomDAO.updateRoomStatus(res.getRoom().getId(), "AVAILABLE");
        }
        return result;
    }

    public int getTotalCount() throws SQLException {
        return reservationDAO.getTotalReservationsCount();
    }

    public double getTotalRevenue() throws SQLException {
        return reservationDAO.getTotalRevenue();
    }
}
