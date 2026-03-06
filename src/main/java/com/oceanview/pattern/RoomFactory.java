package com.oceanview.pattern;

import com.oceanview.model.Room;

public class RoomFactory {

    public static Room createRoom(String type, String roomNumber) {
        Room room = new Room();
        room.setRoomNumber(roomNumber);
        room.setRoomType(type);
        room.setStatus("AVAILABLE");

        switch (type.toUpperCase()) {
            case "STANDARD":
                room.setPricePerNight(8500.00);
                room.setCapacity(2);
                room.setAmenities("AC, TV, WiFi, Hot Water");
                break;
            case "DELUXE":
                room.setPricePerNight(15000.00);
                room.setCapacity(2);
                room.setAmenities("AC, Smart TV, WiFi, Minibar, Bathtub");
                break;
            case "SUITE":
                room.setPricePerNight(25000.00);
                room.setCapacity(4);
                room.setAmenities("AC, Smart TV, WiFi, Minibar, Jacuzzi, Living Room, Kitchenette");
                break;
            case "OCEAN_VIEW":
                room.setPricePerNight(20000.00);
                room.setCapacity(2);
                room.setAmenities("AC, Smart TV, WiFi, Minibar, Ocean View Balcony");
                break;
            case "FAMILY":
                room.setPricePerNight(18000.00);
                room.setCapacity(5);
                room.setAmenities("AC, TV, WiFi, Extra Beds, Family Amenities");
                break;
            default:
                room.setPricePerNight(8500.00);
                room.setCapacity(2);
                room.setAmenities("AC, TV, WiFi");
        }
        return room;
    }
}
