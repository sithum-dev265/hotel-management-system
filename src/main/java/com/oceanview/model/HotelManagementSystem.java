package com.oceanview.model;

import com.oceanview.dao.ReservationDAO;
import com.oceanview.pattern.ReservationNotificationObserver;
import com.oceanview.pattern.ReservationObserver;

import java.util.List;

/**
 * HotelManagementSystem - Main orchestration class as per class diagram.
 * Implements the system as a web application, managing state and services.
 */
public class HotelManagementSystem {

    private static HotelManagementSystem instance;
    private FileManager fileManager;
    private User loggedInUser;
    private List<Reservation> reservations;
    private boolean isRunning;

    private HotelManagementSystem() {
        this.fileManager = FileManager.getInstance();
        this.isRunning = true;
        // Register activity logging observer
        ReservationNotificationObserver.getInstance().addObserver(new ReservationObserver() {
            @Override
            public void onReservationCreated(Reservation reservation) {
                fileManager.saveReservation(reservation);
                System.out.println("[HMS] New reservation: " + reservation.getReservationNumber());
            }
            @Override
            public void onReservationUpdated(Reservation reservation) {
                System.out.println("[HMS] Updated reservation: " + reservation.getReservationNumber());
            }
            @Override
            public void onReservationCancelled(Reservation reservation) {
                System.out.println("[HMS] Cancelled reservation: " + reservation.getReservationNumber());
            }
        });
    }

    public static synchronized HotelManagementSystem getInstance() {
        if (instance == null) {
            instance = new HotelManagementSystem();
        }
        return instance;
    }

    public void start() {
        this.isRunning = true;
        System.out.println("[HMS] Ocean View Resort HMS Started.");
    }

    public boolean login(String username, String password) {
        // Login handled by AuthService in web context
        return loggedInUser != null;
    }

    public void showMainMenu() {
        // Handled by frontend HTML/JS
    }

    public void addNewReservation() {
        // Handled by ReservationServlet
    }

    public void displayReservationDetails() {
        // Handled by ReservationServlet
    }

    public void calculateAndPrintBill() {
        // Handled by BillServlet
    }

    public void showHelp() {
        // Handled by frontend help section
    }

    public void exitSystem() {
        this.isRunning = false;
        System.out.println("[HMS] System shutting down.");
    }

    public User getLoggedInUser() { return loggedInUser; }
    public void setLoggedInUser(User user) { this.loggedInUser = user; }
    public boolean isRunning() { return isRunning; }
    public FileManager getFileManager() { return fileManager; }

    public List<Reservation> getAllReservations() {
        try {
            ReservationDAO dao = new ReservationDAO();
            return dao.getAllReservations();
        } catch (Exception e) {
            return new java.util.ArrayList<>();
        }
    }
}
