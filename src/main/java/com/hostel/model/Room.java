package com.hostel.model;

public class Room {
    private int roomId;
    private String roomNumber;
    private String roomType; // SINGLE, DOUBLE, TRIPLE, QUAD
    private int capacity;
    private int currentOccupancy;
    private String status; // AVAILABLE, FULL, MAINTENANCE
    private String floor;
    private String description;

    // Default constructor
    public Room() {
        this.currentOccupancy = 0;
        this.status = "AVAILABLE";
    }

    // Constructor with essential fields
    public Room(String roomNumber, String roomType, int capacity, String floor) {
        this();
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.capacity = capacity;
        this.floor = floor;
    }

    // Getters and Setters
    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getCurrentOccupancy() {
        return currentOccupancy;
    }

    public void setCurrentOccupancy(int currentOccupancy) {
        this.currentOccupancy = currentOccupancy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isAvailable() {
        return "AVAILABLE".equals(status) && currentOccupancy < capacity;
    }

    public int getAvailableSpots() {
        return capacity - currentOccupancy;
    }

    @Override
    public String toString() {
        return "Room{" +
                "roomId=" + roomId +
                ", roomNumber='" + roomNumber + '\'' +
                ", roomType='" + roomType + '\'' +
                ", capacity=" + capacity +
                ", currentOccupancy=" + currentOccupancy +
                ", status='" + status + '\'' +
                ", floor='" + floor + '\'' +
                '}';
    }
}