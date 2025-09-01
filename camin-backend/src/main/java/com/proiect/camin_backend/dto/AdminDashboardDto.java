package com.proiect.camin_backend.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdminDashboardDto {
    
    private StudentsStats students;
    private RoomsStats rooms;
    private RequestsStats requests;
    private TicketsStats tickets;
    private PaymentsStats payments;
    private EventsStats events;
    private AiStats ai;
    private LatestItems latest;
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StudentsStats {
        private Long total;
        private Long active;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RoomsStats {
        private Long total;
        private Long occupied;
        private Double occupancyPct;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RequestsStats {
        private Long submitted;
        private Long inReview;
        private Long approved;
        private Long rejected;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TicketsStats {
        private Long open;
        private Long inProgress;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentsStats {
        private Long overdueCount;
        private BigDecimal overdueAmount;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class EventsStats {
        private Long upcoming7d;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AiStats {
        private Long pendingBatches;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LatestItems {
        private List<LatestRequestItem> requests;
        private List<LatestTicketItem> tickets;
        private List<LatestPaymentItem> overduePayments;
        private List<LatestEventItem> upcomingEvents;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LatestRequestItem {
        private Long id;
        private String studentName;
        private String studentEmail;
        private String dormPref1;
        private String status;
        private LocalDateTime createdAt;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LatestTicketItem {
        private Long id;
        private String title;
        private String studentName;
        private String category;
        private String status;
        private LocalDateTime createdAt;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LatestPaymentItem {
        private Long id;
        private String studentName;
        private BigDecimal amount;
        private String status;
        private LocalDateTime dueDate;
    }
    
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LatestEventItem {
        private Long id;
        private String title;
        private String location;
        private LocalDateTime startAt;
        private Integer capacity;
        private Long signupsCount;
    }
}
