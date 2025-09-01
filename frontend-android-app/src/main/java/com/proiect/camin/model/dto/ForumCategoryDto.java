package com.proiect.camin.model.dto;

public class ForumCategoryDto {
    private Long id;
    private String name;
    private String description;
    private Boolean isLocked;

    // Constructors
    public ForumCategoryDto() {}

    public ForumCategoryDto(Long id, String name, String description, Boolean isLocked) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isLocked = isLocked;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getIsLocked() { return isLocked; }
    public void setIsLocked(Boolean isLocked) { this.isLocked = isLocked; }
}
