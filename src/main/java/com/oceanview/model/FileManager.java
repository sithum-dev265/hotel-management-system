package com.oceanview.model;

import com.oceanview.dao.ReservationDAO;
import java.io.*;
import java.util.List;

/**
 * FileManager - as per class diagram.
 * Handles file-based operations for reservation data (backup/export).
 */
public class FileManager {

    private String fileName;
    private static FileManager instance;

    public FileManager(String filename) {
        this.fileName = filename;
    }

    public static FileManager getInstance() {
        if (instance == null) {
            instance = new FileManager("reservations_backup.txt");
        }
        return instance;
    }

    public void saveReservation(Reservation res) {
        try (FileWriter fw = new FileWriter(fileName, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(res.displayReservationDetails());
            bw.newLine();
        } catch (IOException e) {
            System.err.println("FileManager save error: " + e.getMessage());
        }
    }

    public List<Reservation> loadAllReservations() {
        try {
            ReservationDAO dao = new ReservationDAO();
            return dao.getAllReservations();
        } catch (Exception e) {
            return new java.util.ArrayList<>();
        }
    }

    public Reservation searchReservation(String resNo) {
        try {
            ReservationDAO dao = new ReservationDAO();
            return dao.getReservationByNumber(resNo);
        } catch (Exception e) {
            return null;
        }
    }

    public void saveAllReservations(List<Reservation> reservations) {
        try (FileWriter fw = new FileWriter(fileName, false);
             BufferedWriter bw = new BufferedWriter(fw)) {
            for (Reservation r : reservations) {
                bw.write(r.displayReservationDetails());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("FileManager saveAll error: " + e.getMessage());
        }
    }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
}
