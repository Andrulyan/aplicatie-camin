package com.proiect.camin.models;

public class Room {
    private Long id;
    private String roomNumber;
    private String building;
    private Integer floor;
    private Integer capacity;
    private Integer occupiedSlots;
    private Double monthlyRent; // Changed from BigDecimal to Double for compatibility
    private String roomType; // SINGLE, DOUBLE, TRIPLE, QUAD
    private Boolean hasBathroom;
    private Boolean hasKitchen;
    private Boolean isAvailable;
    private String description;

    // Constructors
    public Room() {}

    public Room(String roomNumber, String building, Integer capacity) {
        this.roomNumber = roomNumber;
        this.building = building;
        this.capacity = capacity;
        this.occupiedSlots = 0;
        this.isAvailable = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getOccupiedSlots() {
        return occupiedSlots;
    }

    public void setOccupiedSlots(Integer occupiedSlots) {
        this.occupiedSlots = occupiedSlots;
    }

    public Double getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(Double monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public Boolean getHasBathroom() {
        return hasBathroom;
    }

    public void setHasBathroom(Boolean hasBathroom) {
        this.hasBathroom = hasBathroom;
    }

    public Boolean getHasKitchen() {
        return hasKitchen;
    }

    public void setHasKitchen(Boolean hasKitchen) {
        this.hasKitchen = hasKitchen;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Business methods
    public Boolean hasAvailableSlots() {
        return occupiedSlots < capacity;
    }

    public Integer getAvailableSlots() {
        return capacity - occupiedSlots;
    }

    public String getFormattedRent() {
        if (monthlyRent != null) {
            return monthlyRent.toString() + " RON/lună";
        }
        return "Preț negociabil";
    }

    public String getFormattedCapacity() {
        return capacity + " locuri";
    }
}
