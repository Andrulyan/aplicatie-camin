package com.proiect.camin.model;

public class Bed {
    private Long id;
    private Long roomId;
    private int index;
    private boolean occupied;
    
    public Bed(Long id, Long roomId, int index, boolean occupied) {
        this.id = id;
        this.roomId = roomId;
        this.index = index;
        this.occupied = occupied;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getRoomId() {
        return roomId;
    }
    
    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }
    
    public int getIndex() {
        return index;
    }
    
    public void setIndex(int index) {
        this.index = index;
    }
    
    public boolean isOccupied() {
        return occupied;
    }
    
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }
    
    @Override
    public String toString() {
        return "Bed " + index + (occupied ? " (Occupied)" : " (Free)");
    }
}
