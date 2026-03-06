package com.oceanview.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private int id;
    private String reservationNumber;
    private String checkInDate;
    private String checkOutDate;
    private int numberOfNights;
    private double totalBill;
    private String status; // PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED
    private Guest guest;
    private Room room;
    private int userId;
    private String specialRequests;
    private String createdAt;
    private double taxAmount;
    private double discountAmount;

    public Reservation() {}

    public Reservation(String resNo, Guest guest, Room room, String checkIn, String checkOut) {
        this.reservationNumber = resNo;
        this.guest = guest;
        this.room = room;
        this.checkInDate = checkIn;
        this.checkOutDate = checkOut;
        this.status = "CONFIRMED";
        calculateBill();
    }

    public void calculateBill() {
        if (checkInDate != null && checkOutDate != null && room != null) {
            LocalDate in = LocalDate.parse(checkInDate);
            LocalDate out = LocalDate.parse(checkOutDate);
            this.numberOfNights = (int) ChronoUnit.DAYS.between(in, out);
            if (this.numberOfNights < 0) this.numberOfNights = 0;
            double base = this.numberOfNights * room.getPricePerNight();
            this.taxAmount = base * 0.10; // 10% tax
            this.discountAmount = numberOfNights >= 7 ? base * 0.05 : 0; // 5% discount for 7+ nights
            this.totalBill = base + taxAmount - discountAmount;
        }
    }

    public String displayReservationDetails() {
        return "Reservation[" + reservationNumber + "] - Guest: " +
               (guest != null ? guest.getName() : "N/A") +
               ", Room: " + (room != null ? room.getRoomNumber() : "N/A") +
               ", CheckIn: " + checkInDate + ", CheckOut: " + checkOutDate +
               ", Total: LKR " + String.format("%.2f", totalBill);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getReservationNumber() { return reservationNumber; }
    public void setReservationNumber(String reservationNumber) { this.reservationNumber = reservationNumber; }
    public String getCheckInDate() { return checkInDate; }
    public void setCheckInDate(String checkInDate) { this.checkInDate = checkInDate; }
    public String getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(String checkOutDate) { this.checkOutDate = checkOutDate; }
    public int getNumberOfNights() { return numberOfNights; }
    public void setNumberOfNights(int numberOfNights) { this.numberOfNights = numberOfNights; }
    public double getTotalBill() { return totalBill; }
    public void setTotalBill(double totalBill) { this.totalBill = totalBill; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Guest getGuest() { return guest; }
    public void setGuest(Guest guest) { this.guest = guest; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
}
