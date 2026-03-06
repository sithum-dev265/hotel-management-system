package com.oceanview.model;

import java.sql.Timestamp;

/**
 * Bill Model - Represents billing details for a reservation.
 */
public class Bill {

    private int id;
    private int reservationId;
    private double roomCharges;
    private double taxAmount;
    private double discountAmount;
    private double totalAmount;
    private String paymentStatus; // PENDING, PAID, PARTIAL
    private String paymentMethod; // CASH, CARD, BANK_TRANSFER, ONLINE
    private Timestamp generatedAt;

    // For display purposes - joined data
    private Reservation reservation;

    private static final double TAX_RATE = 0.15; // 15% tax

    public Bill() {}

    public Bill(int reservationId, double roomCharges) {
        this.reservationId = reservationId;
        this.roomCharges = roomCharges;
        this.taxAmount = roomCharges * TAX_RATE;
        this.discountAmount = 0.0;
        this.totalAmount = roomCharges + taxAmount - discountAmount;
        this.paymentStatus = "PENDING";
    }

    public void calculateTotal() {
        this.taxAmount = roomCharges * TAX_RATE;
        this.totalAmount = roomCharges + taxAmount - discountAmount;
    }

    public String generateBillText() {
        String line = "==========================================\n";
        StringBuilder sb = new StringBuilder();
        sb.append(line);
        sb.append("        OCEAN VIEW RESORT - GALLE         \n");
        sb.append("         Beachside Paradise, Sri Lanka     \n");
        sb.append(line);
        if (reservation != null) {
            sb.append(String.format("Reservation No : %s%n", reservation.getReservationNumber()));
            if (reservation.getGuest() != null) {
                sb.append(String.format("Guest Name     : %s%n", reservation.getGuest().getName()));
                sb.append(String.format("Contact        : %s%n", reservation.getGuest().getContactNumber()));
            }
            if (reservation.getRoom() != null) {
                sb.append(String.format("Room Number    : %s%n", reservation.getRoom().getRoomNumber()));
                sb.append(String.format("Room Type      : %s%n", reservation.getRoom().getRoomType()));
                sb.append(String.format("Rate/Night     : Rs. %,.2f%n", reservation.getRoom().getPricePerNight()));
            }
            sb.append(String.format("Check-In       : %s%n", reservation.getCheckInDate()));
            sb.append(String.format("Check-Out      : %s%n", reservation.getCheckOutDate()));
            sb.append(String.format("No. of Nights  : %d%n", reservation.getNumberOfNights()));
        }
        sb.append(line);
        sb.append(String.format("Room Charges   : Rs. %,.2f%n", roomCharges));
        sb.append(String.format("Tax (15%%)      : Rs. %,.2f%n", taxAmount));
        sb.append(String.format("Discount       : Rs. %,.2f%n", discountAmount));
        sb.append(line);
        sb.append(String.format("TOTAL AMOUNT   : Rs. %,.2f%n", totalAmount));
        sb.append(String.format("Payment Status : %s%n", paymentStatus));
        sb.append(line);
        sb.append("  Thank you for staying at Ocean View Resort!\n");
        sb.append("         Visit us again at Galle Beach     \n");
        sb.append(line);
        return sb.toString();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    public double getRoomCharges() { return roomCharges; }
    public void setRoomCharges(double roomCharges) {
        this.roomCharges = roomCharges;
        calculateTotal();
    }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
        calculateTotal();
    }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public Timestamp getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Timestamp generatedAt) { this.generatedAt = generatedAt; }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }

    public static double getTaxRate() { return TAX_RATE; }
}
