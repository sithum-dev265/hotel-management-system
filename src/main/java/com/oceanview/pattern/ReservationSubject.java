package com.oceanview.pattern;

import com.oceanview.model.Reservation;

import java.util.ArrayList;
import java.util.List;

/**
 * OBSERVER PATTERN - Subject (Observable)
 * 
 * This is the subject that maintains a list of observers and notifies them
 * of reservation changes. The HotelManagementSystem registers observers here.
 */
public class ReservationSubject {

    private final List<ReservationObserver> observers = new ArrayList<>();

    public void addObserver(ReservationObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(ReservationObserver observer) {
        observers.remove(observer);
    }

    public void notifyCreated(Reservation reservation) {
        for (ReservationObserver observer : observers) {
            observer.onReservationCreated(reservation);
        }
    }

    public void notifyUpdated(Reservation reservation) {
        for (ReservationObserver observer : observers) {
            observer.onReservationUpdated(reservation);
        }
    }

    public void notifyCancelled(Reservation reservation) {
        for (ReservationObserver observer : observers) {
            observer.onReservationCancelled(reservation);
        }
    }
}
