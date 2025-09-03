package com.proiect.camin.model.dto;

import java.math.BigDecimal;
import java.util.List;

public class AdminDashboardDto {
    private StudentsStats students;
    private RoomsStats rooms;
    private RequestsStats requests;
    private TicketsStats tickets;
    private PaymentsStats payments;
    private EventsStats events;
    private AiStats ai;
    private LatestItems latest;
    
    public StudentsStats getStudents() { return students; }
    public void setStudents(StudentsStats students) { this.students = students; }
    
    public RoomsStats getRooms() { return rooms; }
    public void setRooms(RoomsStats rooms) { this.rooms = rooms; }
    
    public RequestsStats getRequests() { return requests; }
    public void setRequests(RequestsStats requests) { this.requests = requests; }
    
    public TicketsStats getTickets() { return tickets; }
    public void setTickets(TicketsStats tickets) { this.tickets = tickets; }
    
    public PaymentsStats getPayments() { return payments; }
    public void setPayments(PaymentsStats payments) { this.payments = payments; }
    
    public EventsStats getEvents() { return events; }
    public void setEvents(EventsStats events) { this.events = events; }
    
    public AiStats getAi() { return ai; }
    public void setAi(AiStats ai) { this.ai = ai; }
    
    public LatestItems getLatest() { return latest; }
    public void setLatest(LatestItems latest) { this.latest = latest; }
    
    public static class StudentsStats {
        private Long total;
        private Long active;
        
        public Long getTotal() { return total; }
        public void setTotal(Long total) { this.total = total; }
        
        public Long getActive() { return active; }
        public void setActive(Long active) { this.active = active; }
    }
    
    public static class RoomsStats {
        private Long total;
        private Long occupied;
        private Double occupancyPct;
        
        public Long getTotal() { return total; }
        public void setTotal(Long total) { this.total = total; }
        
        public Long getOccupied() { return occupied; }
        public void setOccupied(Long occupied) { this.occupied = occupied; }
        
        public Double getOccupancyPct() { return occupancyPct; }
        public void setOccupancyPct(Double occupancyPct) { this.occupancyPct = occupancyPct; }
    }
    
    public static class RequestsStats {
        private Long submitted;
        private Long inReview;
        private Long approved;
        private Long rejected;
        
        public Long getSubmitted() { return submitted; }
        public void setSubmitted(Long submitted) { this.submitted = submitted; }
        
        public Long getInReview() { return inReview; }
        public void setInReview(Long inReview) { this.inReview = inReview; }
        
        public Long getApproved() { return approved; }
        public void setApproved(Long approved) { this.approved = approved; }
        
        public Long getRejected() { return rejected; }
        public void setRejected(Long rejected) { this.rejected = rejected; }
    }
    
    public static class TicketsStats {
        private Long open;
        private Long inProgress;
        
        public Long getOpen() { return open; }
        public void setOpen(Long open) { this.open = open; }
        
        public Long getInProgress() { return inProgress; }
        public void setInProgress(Long inProgress) { this.inProgress = inProgress; }
    }
    
    public static class PaymentsStats {
        private Long overdueCount;
        private BigDecimal overdueAmount;
        
        public Long getOverdueCount() { return overdueCount; }
        public void setOverdueCount(Long overdueCount) { this.overdueCount = overdueCount; }
        
        public BigDecimal getOverdueAmount() { return overdueAmount; }
        public void setOverdueAmount(BigDecimal overdueAmount) { this.overdueAmount = overdueAmount; }
    }
    
    public static class EventsStats {
        private Long upcoming7d;
        
        public Long getUpcoming7d() { return upcoming7d; }
        public void setUpcoming7d(Long upcoming7d) { this.upcoming7d = upcoming7d; }
    }
    
    public static class AiStats {
        private Long pendingBatches;
        
        public Long getPendingBatches() { return pendingBatches; }
        public void setPendingBatches(Long pendingBatches) { this.pendingBatches = pendingBatches; }
    }
    
    public static class LatestItems {
        private List<LatestRequestItem> requests;
        private List<LatestTicketItem> tickets;
        private List<LatestPaymentItem> overduePayments;
        private List<LatestEventItem> upcomingEvents;
        
        public List<LatestRequestItem> getRequests() { return requests; }
        public void setRequests(List<LatestRequestItem> requests) { this.requests = requests; }
        
        public List<LatestTicketItem> getTickets() { return tickets; }
        public void setTickets(List<LatestTicketItem> tickets) { this.tickets = tickets; }
        
        public List<LatestPaymentItem> getOverduePayments() { return overduePayments; }
        public void setOverduePayments(List<LatestPaymentItem> overduePayments) { this.overduePayments = overduePayments; }
        
        public List<LatestEventItem> getUpcomingEvents() { return upcomingEvents; }
        public void setUpcomingEvents(List<LatestEventItem> upcomingEvents) { this.upcomingEvents = upcomingEvents; }
    }
    
    public static class LatestRequestItem {
        private Long id;
        private String studentEmail;
        private String status;
        private String createdAt;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getStudentEmail() { return studentEmail; }
        public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }
    
    public static class LatestTicketItem {
        private Long id;
        private String title;
        private String status;
        private String category;
        private String createdAt;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }
    
    public static class LatestPaymentItem {
        private Long id;
        private String studentEmail;
        private BigDecimal amount;
        private String dueDate;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getStudentEmail() { return studentEmail; }
        public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
        
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        
        public String getDueDate() { return dueDate; }
        public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    }
    
    public static class LatestEventItem {
        private Long id;
        private String title;
        private String startAt;
        private String location;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getStartAt() { return startAt; }
        public void setStartAt(String startAt) { this.startAt = startAt; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
    }
}
