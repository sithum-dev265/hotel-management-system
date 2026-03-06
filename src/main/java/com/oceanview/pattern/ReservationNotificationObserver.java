package com.oceanview.pattern;

import com.oceanview.model.Reservation;
import java.util.ArrayList;
import java.util.List;

/**
 * OBSERVER PATTERN - Subject (Observable)
 * Manages observers and notifies them of reservation events.
 */
public class ReservationNotificationObserver {

    private static ReservationNotificationObserver instance;
    private List<ReservationObserver> observers = new ArrayList<>();
    private List<String> activityLog = new ArrayList<>();

    private ReservationNotificationObserver() {}

    public static ReservationNotificationObserver getInstance() {
        if (instance == null) {
            instance = new ReservationNotificationObserver();
        }
        return instance;
    }

    public void addObserver(ReservationObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(ReservationObserver observer) {
        observers.remove(observer);
    }

    public void notifyCreated(Reservation reservation) {
        String log = "[" + java.time.LocalDateTime.now() + "] NEW RESERVATION: " + reservation.getReservationNumber();
        activityLog.add(log);
        for (ReservationObserver o : observers) o.onReservationCreated(reservation);
    }

    public void notifyUpdated(Reservation reservation) {
        String log = "[" + java.time.LocalDateTime.now() + "] UPDATED RESERVATION: " + reservation.getReservationNumber();
        activityLog.add(log);
        for (ReservationObserver o : observers) o.onReservationUpdated(reservation);
    }

    public void notifyCancelled(Reservation reservation) {
        String log = "[" + java.time.LocalDateTime.now() + "] CANCELLED RESERVATION: " + reservation.getReservationNumber();
        activityLog.add(log);
        for (ReservationObserver o : observers) o.onReservationCancelled(reservation);
    }

    public List<String> getActivityLog() {
        return activityLog;
    }
}
