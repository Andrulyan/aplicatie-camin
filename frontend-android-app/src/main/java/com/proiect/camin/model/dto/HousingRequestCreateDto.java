package com.proiect.camin.model.dto;

public class HousingRequestCreateDto {
    private String dormPref1;
    private String dormPref2;
    private String dormPref3;
    private Integer roomSizePref;
    private String medicalNote;
    private Boolean chooseOwnRoommate;

    // Default constructor
    public HousingRequestCreateDto() {}

    // Constructor with all fields
    public HousingRequestCreateDto(String dormPref1, String dormPref2, String dormPref3, 
                                  Integer roomSizePref, String medicalNote, Boolean chooseOwnRoommate) {
        this.dormPref1 = dormPref1;
        this.dormPref2 = dormPref2;
        this.dormPref3 = dormPref3;
        this.roomSizePref = roomSizePref;
        this.medicalNote = medicalNote;
        this.chooseOwnRoommate = chooseOwnRoommate;
    }

    // Getters and Setters
    public String getDormPref1() { return dormPref1; }
    public void setDormPref1(String dormPref1) { this.dormPref1 = dormPref1; }
    
    public String getDormPref2() { return dormPref2; }
    public void setDormPref2(String dormPref2) { this.dormPref2 = dormPref2; }
    
    public String getDormPref3() { return dormPref3; }
    public void setDormPref3(String dormPref3) { this.dormPref3 = dormPref3; }
    
    public Integer getRoomSizePref() { return roomSizePref; }
    public void setRoomSizePref(Integer roomSizePref) { this.roomSizePref = roomSizePref; }
    
    public String getMedicalNote() { return medicalNote; }
    public void setMedicalNote(String medicalNote) { this.medicalNote = medicalNote; }
    
    public Boolean getChooseOwnRoommate() { return chooseOwnRoommate; }
    public void setChooseOwnRoommate(Boolean chooseOwnRoommate) { this.chooseOwnRoommate = chooseOwnRoommate; }

    // Validation helper
    public boolean isValid() {
        return dormPref1 != null && !dormPref1.trim().isEmpty() &&
               roomSizePref != null && roomSizePref >= 1 && roomSizePref <= 4;
    }
}
