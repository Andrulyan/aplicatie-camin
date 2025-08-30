package com.proiect.camin.model;

public class Room {
    private Long id;
    private Long dormId;
    private String name;
    private int capacity;
    private boolean isOccupied;
    
    public Room(Long id, Long dormId, String name, int capacity, boolean isOccupied) {
        this.id = id;
        this.dormId = dormId;
        this.name = name;
        this.capacity = capacity;
        this.isOccupied = isOccupied;
    }
    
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    public boolean isOccupied() {
        return isOccupied;
    }
    
    public void setOccupied(boolean occupied) {
        isOccupied = occupied;
    }
    
    @Override
    public String toString() {
        return name;
    }
}
