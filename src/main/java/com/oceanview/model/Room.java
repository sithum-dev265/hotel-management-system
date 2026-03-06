package com.oceanview.model;

public class Room {
    private int id;
    private String roomNumber;
    private String roomType; // STANDARD, DELUXE, SUITE, OCEAN_VIEW
    private double pricePerNight;
    private String status; // AVAILABLE, OCCUPIED, MAINTENANCE
    private int capacity;
    private String amenities;
    private String imageUrl;

    public Room() {}

    public Room(String type, double price) {
        this.roomType = type;
        this.pricePerNight = price;
        this.status = "AVAILABLE";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    @Override
    public String toString() {
        return roomNumber + " - " + roomType + " (LKR " + pricePerNight + "/night)";
    }
}
