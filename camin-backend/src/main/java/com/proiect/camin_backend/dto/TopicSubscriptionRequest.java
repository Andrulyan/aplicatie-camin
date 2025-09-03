package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TopicSubscriptionRequest {
    @NotBlank(message = "Topic name is required")
    private String topic;
}
