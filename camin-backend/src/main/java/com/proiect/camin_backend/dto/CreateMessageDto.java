package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.Message.MessageType;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMessageDto {
    
    @NotNull(message = "Receiver ID is required")
    private Long receiverId;
    
    @NotBlank(message = "Message content cannot be empty")
    @Size(max = 1000, message = "Message content cannot exceed 1000 characters")
    private String content;
    
    @Builder.Default
    private MessageType type = MessageType.TEXT;
}
