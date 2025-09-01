package com.proiect.camin.model.dto;

import java.util.List;
import java.util.Map;

public class RecommendationDto {
    private Long itemId;
    private String title;
    private Double score;
    private Map<String, Object> reasons;

    // Constructors
    public RecommendationDto() {}

    public RecommendationDto(Long itemId, String title, Double score, Map<String, Object> reasons) {
        this.itemId = itemId;
        this.title = title;
        this.score = score;
        this.reasons = reasons;
    }

    // Getters and Setters
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public Map<String, Object> getReasons() { return reasons; }
    public void setReasons(Map<String, Object> reasons) { this.reasons = reasons; }
}
