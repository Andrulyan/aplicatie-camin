package com.proiect.camin_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketStatsDto {
    
    private Long totalTickets;
    private Long openTickets;
    private Long inProgressTickets;
    private Long resolvedTickets;
    private Long rejectedTickets;
    
    // Additional stats
    private Long urgentTickets;
    private Long ticketsThisWeek;
    private Long ticketsThisMonth;
    private Double averageResolutionTimeHours;
}
