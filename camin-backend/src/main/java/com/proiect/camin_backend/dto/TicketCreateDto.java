package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketCreateDto {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    @NotBlank(message = "Category is required")
    @Pattern(regexp = "MAINTENANCE|CLEANING|NOISE|SECURITY|OTHER", 
             message = "Category must be one of: MAINTENANCE, CLEANING, NOISE, SECURITY, OTHER")
    private String category;

    // Optional - can be null if not specific to a dorm
    private Long dormId;

    // Optional - can be null if not specific to a room
    private Long roomId;
}
