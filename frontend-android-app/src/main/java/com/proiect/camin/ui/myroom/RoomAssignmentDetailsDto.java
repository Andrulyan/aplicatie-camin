package com.proiect.camin.ui.myroom;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class RoomAssignmentDetailsDto {
    
    // Assignment details
    private Long assignmentId;
    private LocalDate fromDate;
    private LocalDate toDate;
    private boolean isActive;
    
    // Room details
    private Long roomId;
    private String roomNumber;
    private Integer floor;
    private String roomType;
    private Integer capacity;
    private Integer bedsOccupied;
    private Boolean hasBathroom;
    private Boolean hasKitchen;
    private String bathroomType; // PRIVATE, SHARED_FLOOR, SHARED_WING, NONE
    private BigDecimal monthlyRent;
    private String genderPolicy;
    
    // Dorm details
    private Long dormId;
    private String dormCode;
    private String dormName;
    private String dormAddress;
    
    // Roommates
    private List<RoommateDto> roommates;
    
    // Timestamps
    private LocalDateTime assignedAt;
    
    public RoomAssignmentDetailsDto() {}
    
    // Getters and Setters
    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
    
    public LocalDate getFromDate() { return fromDate; }
    public void setFromDate(LocalDate fromDate) { this.fromDate = fromDate; }
    
    public LocalDate getToDate() { return toDate; }
    public void setToDate(LocalDate toDate) { this.toDate = toDate; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    
    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }
    
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    
    public Integer getBedsOccupied() { return bedsOccupied; }
    public void setBedsOccupied(Integer bedsOccupied) { this.bedsOccupied = bedsOccupied; }
    
    public Boolean getHasBathroom() { return hasBathroom; }
    public void setHasBathroom(Boolean hasBathroom) { this.hasBathroom = hasBathroom; }
    
    public Boolean getHasKitchen() { return hasKitchen; }
    public void setHasKitchen(Boolean hasKitchen) { this.hasKitchen = hasKitchen; }
    
    public String getBathroomType() { return bathroomType; }
    public void setBathroomType(String bathroomType) { this.bathroomType = bathroomType; }
    
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }
    
    public String getGenderPolicy() { return genderPolicy; }
    public void setGenderPolicy(String genderPolicy) { this.genderPolicy = genderPolicy; }
    
    public Long getDormId() { return dormId; }
    public void setDormId(Long dormId) { this.dormId = dormId; }
    
    public String getDormCode() { return dormCode; }
    public void setDormCode(String dormCode) { this.dormCode = dormCode; }
    
    public String getDormName() { return dormName; }
    public void setDormName(String dormName) { this.dormName = dormName; }
    
    public String getDormAddress() { return dormAddress; }
    public void setDormAddress(String dormAddress) { this.dormAddress = dormAddress; }
    
    public List<RoommateDto> getRoommates() { return roommates; }
    public void setRoommates(List<RoommateDto> roommates) { this.roommates = roommates; }
    
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }
    
    public static class RoommateDto {
        private Long studentId;
        private String studentName;
        private String studentEmail;
        private String faculty;
        private String studyLevel; // L/M/D
        private Integer year;      // year of study
        private LocalDate assignedFrom;
        private boolean isCurrentUser;
        
        public RoommateDto() {}
        
        // Getters and Setters
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        
        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }
        
        public String getStudentEmail() { return studentEmail; }
        public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
        
        public String getFaculty() { return faculty; }
        public void setFaculty(String faculty) { this.faculty = faculty; }
        
        public String getStudyLevel() { return studyLevel; }
        public void setStudyLevel(String studyLevel) { this.studyLevel = studyLevel; }
        
        public Integer getYear() { return year; }
        public void setYear(Integer year) { this.year = year; }
        
        public LocalDate getAssignedFrom() { return assignedFrom; }
        public void setAssignedFrom(LocalDate assignedFrom) { this.assignedFrom = assignedFrom; }
        
        public boolean isCurrentUser() { return isCurrentUser; }
        public void setCurrentUser(boolean currentUser) { isCurrentUser = currentUser; }
    }
}
