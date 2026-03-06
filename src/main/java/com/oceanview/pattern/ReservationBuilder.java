package com.oceanview.pattern;

import com.oceanview.model.Guest;
import com.oceanview.model.Reservation;
import com.oceanview.model.Room;

public class ReservationBuilder {

    private Reservation reservation;

    public ReservationBuilder() {
        this.reservation = new Reservation();
    }

    public ReservationBuilder withReservationNumber(String resNo) {
        reservation.setReservationNumber(resNo);
        return this;
    }

    public ReservationBuilder withGuest(Guest guest) {
        reservation.setGuest(guest);
        return this;
    }

    public ReservationBuilder withRoom(Room room) {
        reservation.setRoom(room);
        return this;
    }

    public ReservationBuilder withCheckIn(String checkIn) {
        reservation.setCheckInDate(checkIn);
        return this;
    }

    public ReservationBuilder withCheckOut(String checkOut) {
        reservation.setCheckOutDate(checkOut);
        return this;
    }

    public ReservationBuilder withStatus(String status) {
        reservation.setStatus(status);
        return this;
    }

    public ReservationBuilder withSpecialRequests(String requests) {
        reservation.setSpecialRequests(requests);
        return this;
    }

    public ReservationBuilder withUserId(int userId) {
        reservation.setUserId(userId);
        return this;
    }

    public Reservation build() {
        reservation.calculateBill();
        return reservation;
    }
}
