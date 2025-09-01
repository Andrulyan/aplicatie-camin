package com.proiect.camin_backend.dto;

import com.proiect.camin_backend.model.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketStatusUpdateDto {

    @NotNull(message = "Status is required")
    private TicketStatus status;
}
