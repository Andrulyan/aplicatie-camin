package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketCommentCreateDto {

    @NotBlank(message = "Comment message is required")
    @Size(max = 2000, message = "Comment must not exceed 2000 characters")
    private String message;
}
