package com.proiect.camin.model.dto;

import java.util.List;

public class RoomSearchResultDto {
    private String type; // STUDENT_WITH_ROOM, STUDENT_NO_ROOM, ROOM_DETAILS
    
    // Student fields
    private Long studentId;
    private String studentName;
    private String studentEmail;
    
    // Room fields
    private Long roomId;
    private String roomNumber;
    private String dormName;
    private Integer capacity;
    private Integer bedsOccupied;
    private String genderPolicy;
    private String status; // VACANT, PARTIAL, OCCUPIED
    
    // Related data
    private List<String> roommates; // For student searches
    private List<String> occupantNames; // For room searches
    
    // Display info
    private String message;

    // Default constructor for Gson
    public RoomSearchResultDto() {}

    // Getters and setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    
    public String getDormName() { return dormName; }
    public void setDormName(String dormName) { this.dormName = dormName; }
    
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    
    public Integer getBedsOccupied() { return bedsOccupied; }
    public void setBedsOccupied(Integer bedsOccupied) { this.bedsOccupied = bedsOccupied; }
    
    public String getGenderPolicy() { return genderPolicy; }
    public void setGenderPolicy(String genderPolicy) { this.genderPolicy = genderPolicy; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public List<String> getRoommates() { return roommates; }
    public void setRoommates(List<String> roommates) { this.roommates = roommates; }
    
    public List<String> getOccupantNames() { return occupantNames; }
    public void setOccupantNames(List<String> occupantNames) { this.occupantNames = occupantNames; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
