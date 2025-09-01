package com.proiect.camin_backend.dto;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RecommendationDto {
    private Long itemId;
    private String title;
    private Double score;
    private Map<String, Object> reasons;
}
