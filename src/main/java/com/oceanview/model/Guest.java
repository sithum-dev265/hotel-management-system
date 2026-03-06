package com.oceanview.model;

public class Guest {
    private int id;
    private String name;
    private String address;
    private String contactNumber;
    private String email;
    private String nicNumber;
    private String createdAt;

    public Guest() {}

    public Guest(String name, String address, String contact, String email, String nic) {
        this.name = name;
        this.address = address;
        this.contactNumber = contact;
        this.email = email;
        this.nicNumber = nic;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNicNumber() { return nicNumber; }
    public void setNicNumber(String nicNumber) { this.nicNumber = nicNumber; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String displayGuestInfo() {
        return "Guest{name='" + name + "', contact='" + contactNumber + "', email='" + email + "'}";
    }
}
