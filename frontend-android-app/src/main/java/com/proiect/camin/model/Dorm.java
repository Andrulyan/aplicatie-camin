package com.proiect.camin.model;

public class Dorm {
    private Long id;
    private String name; // P3, P5, P6, P22, P16
    private String dormCode;
    private String address;
    private Double latitude;
    private Double longitude;
    private Integer roomsCount;
    private String planLink;
    private Boolean hasSharedKitchen;
    private Boolean active;
    private Integer totalRooms;
    private Integer totalBeds;
    private Integer bedsOccupied;
    private Integer availableBeds;
    private String createdAt;
    private String updatedAt;
    
    // Default constructor
    public Dorm() {}
    
    // Simple constructor for backward compatibility
    public Dorm(Long id, String name) {
        this.id = id;
        this.name = name;
        this.active = true;
    }
    
    // Full constructor
    public Dorm(Long id, String name, String dormCode, String address,
                Double latitude, Double longitude, Integer roomsCount, String planLink,
                Boolean hasSharedKitchen, Boolean active, Integer totalRooms,
                Integer totalBeds, Integer bedsOccupied, Integer availableBeds) {
        this.id = id;
        this.name = name;
        this.dormCode = dormCode;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.roomsCount = roomsCount;
        this.planLink = planLink;
        this.hasSharedKitchen = hasSharedKitchen;
        this.active = active;
        this.totalRooms = totalRooms;
        this.totalBeds = totalBeds;
        this.bedsOccupied = bedsOccupied;
        this.availableBeds = availableBeds;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public String getDormCode() { return dormCode; }
    public void setDormCode(String dormCode) { this.dormCode = dormCode; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Integer getRoomsCount() { return roomsCount; }
    public void setRoomsCount(Integer roomsCount) { this.roomsCount = roomsCount; }

    public String getPlanLink() { return planLink; }
    public void setPlanLink(String planLink) { this.planLink = planLink; }

    public Boolean getHasSharedKitchen() { return hasSharedKitchen; }
    public void setHasSharedKitchen(Boolean hasSharedKitchen) { this.hasSharedKitchen = hasSharedKitchen; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public Integer getTotalRooms() { return totalRooms; }
    public void setTotalRooms(Integer totalRooms) { this.totalRooms = totalRooms; }

    public Integer getTotalBeds() { return totalBeds; }
    public void setTotalBeds(Integer totalBeds) { this.totalBeds = totalBeds; }

    public Integer getBedsOccupied() { return bedsOccupied; }
    public void setBedsOccupied(Integer bedsOccupied) { this.bedsOccupied = bedsOccupied; }

    public Integer getAvailableBeds() { return availableBeds; }
    public void setAvailableBeds(Integer availableBeds) { this.availableBeds = availableBeds; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    
    @Override
    public String toString() {
        return name;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Dorm dorm = (Dorm) obj;
        return id != null && id.equals(dorm.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
