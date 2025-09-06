package com.proiect.camin.model;

import com.google.gson.annotations.SerializedName;
import java.math.BigDecimal;

public class Room {
    private Long id;
    @SerializedName("dormId")
    private Long dormId; // Backend uses dorm object, but we'll use dormId for simplicity
    @SerializedName("dormName")
    private String dormName; // Read-only field for UI
    @SerializedName("number")
    private String roomNumber; // Maps to backend 'number'
    private String building; // Legacy field, maps to dorm name
    private Integer floor;
    private Integer capacity;
    private Integer occupiedSlots; // Maps to backend 'bedsOccupied'
    @SerializedName("bedsOccupied")
    private Integer bedsOccupied; // New field to match backend
    private Integer availableBeds; // Computed field
    private Double monthlyRent; // Changed from BigDecimal to Double for compatibility
    private String roomType; // SINGLE, DOUBLE, TRIPLE, QUAD
    private Boolean hasBathroom;
    private Boolean hasKitchen;
    private Boolean isAvailable; // Maps to backend 'active'
    private Boolean active; // New field to match backend
    private String genderPolicy; // Maps to backend enum
    private String description;
    private String createdAt; // Changed from LocalDateTime to String for compatibility
    private String updatedAt; // Changed from LocalDateTime to String for compatibility

    // Constructors
    public Room() {}

    public Room(String roomNumber, String building, Integer capacity) {
        this.roomNumber = roomNumber;
        this.building = building;
        this.dormName = building; // Set dormName to building for backward compatibility
        this.capacity = capacity;
        this.occupiedSlots = 0;
        this.bedsOccupied = 0;
        this.availableBeds = capacity;
        this.isAvailable = true;
        this.active = true;
    }

    // Backward compatibility constructor
    public Room(Long id, Long dormId, String name, int capacity, boolean isOccupied) {
        this.id = id;
        this.dormId = dormId;
        this.roomNumber = name;
        this.capacity = capacity;
        this.bedsOccupied = isOccupied ? capacity : 0;
        this.occupiedSlots = this.bedsOccupied;
        this.availableBeds = capacity - this.bedsOccupied;
        this.isAvailable = !isOccupied;
        this.active = !isOccupied;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDormId() {
        return dormId;
    }

    public void setDormId(Long dormId) {
        this.dormId = dormId;
    }

    public String getDormName() {
        return dormName;
    }

    public void setDormName(String dormName) {
        this.dormName = dormName;
        // Update building for backward compatibility
        if (this.building == null) {
            this.building = dormName;
        }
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
        // Update dormName for consistency
        if (this.dormName == null) {
            this.dormName = building;
        }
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
        // Update availableBeds
        if (this.bedsOccupied != null) {
            this.availableBeds = capacity - this.bedsOccupied;
        }
    }

    public Integer getOccupiedSlots() {
        return occupiedSlots;
    }

    public void setOccupiedSlots(Integer occupiedSlots) {
        this.occupiedSlots = occupiedSlots;
        // Update bedsOccupied for consistency
        this.bedsOccupied = occupiedSlots;
        // Update availableBeds
        if (this.capacity != null) {
            this.availableBeds = this.capacity - occupiedSlots;
        }
    }

    public Integer getBedsOccupied() {
        return bedsOccupied != null ? bedsOccupied : occupiedSlots;
    }

    public void setBedsOccupied(Integer bedsOccupied) {
        this.bedsOccupied = bedsOccupied;
        // Update occupiedSlots for backward compatibility
        this.occupiedSlots = bedsOccupied;
        // Update availableBeds
        if (this.capacity != null) {
            this.availableBeds = this.capacity - bedsOccupied;
        }
    }

    public Integer getAvailableBeds() {
        if (availableBeds != null) {
            return availableBeds;
        }
        // Compute if not set
        if (capacity != null && bedsOccupied != null) {
            return capacity - bedsOccupied;
        }
        return null;
    }

    public void setAvailableBeds(Integer availableBeds) {
        this.availableBeds = availableBeds;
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
        return isAvailable != null ? isAvailable : active;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
        // Update active for consistency
        this.active = isAvailable;
    }

    public Boolean getActive() {
        return active != null ? active : isAvailable;
    }

    public void setActive(Boolean active) {
        this.active = active;
        // Update isAvailable for backward compatibility
        this.isAvailable = active;
    }

    public String getGenderPolicy() {
        return genderPolicy;
    }

    public void setGenderPolicy(String genderPolicy) {
        this.genderPolicy = genderPolicy;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Business methods
    public Boolean hasAvailableSlots() {
        return getAvailableBeds() > 0;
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

    // Backward compatibility methods
    public String getName() {
        return roomNumber;
    }

    public void setName(String name) {
        this.roomNumber = name;
    }

    public boolean isOccupied() {
        return bedsOccupied != null && bedsOccupied > 0;
    }

    public void setOccupied(boolean occupied) {
        if (occupied) {
            this.bedsOccupied = this.capacity;
            this.occupiedSlots = this.capacity;
            this.availableBeds = 0;
        } else {
            this.bedsOccupied = 0;
            this.occupiedSlots = 0;
            this.availableBeds = this.capacity;
        }
        this.isAvailable = !occupied;
        this.active = !occupied;
    }
}