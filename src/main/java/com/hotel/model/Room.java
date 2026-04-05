package com.hotel.model;

import java.io.Serializable;

public class Room implements Serializable {
    public enum RoomType { SINGLE, DOUBLE, SUITE, DELUXE }
    public enum RoomStatus { AVAILABLE, OCCUPIED, MAINTENANCE }

    private int roomNumber;
    private RoomType type;
    private double pricePerNight;
    private RoomStatus status;
    private String description;
    private int floor;
    private boolean hasAC;
    private boolean hasWifi;
    private boolean hasTV;

    public Room() {}

    public Room(int roomNumber, RoomType type, double pricePerNight, int floor, String description) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.floor = floor;
        this.description = description;
        this.status = RoomStatus.AVAILABLE;
        this.hasAC = true;
        this.hasWifi = true;
        this.hasTV = true;
    }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }
    public RoomType getType() { return type; }
    public void setType(RoomType type) { this.type = type; }
    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public boolean isHasAC() { return hasAC; }
    public void setHasAC(boolean hasAC) { this.hasAC = hasAC; }
    public boolean isHasWifi() { return hasWifi; }
    public void setHasWifi(boolean hasWifi) { this.hasWifi = hasWifi; }
    public boolean isHasTV() { return hasTV; }
    public void setHasTV(boolean hasTV) { this.hasTV = hasTV; }

    public String getAmenities() {
        StringBuilder sb = new StringBuilder();
        if (hasAC) sb.append("AC ");
        if (hasWifi) sb.append("WiFi ");
        if (hasTV) sb.append("TV");
        return sb.toString().trim();
    }

    @Override
    public String toString() {
        return String.format("Room %d | %s | Floor %d | Rs.%.0f/night | %s",
                roomNumber, type, floor, pricePerNight, status);
    }
}
