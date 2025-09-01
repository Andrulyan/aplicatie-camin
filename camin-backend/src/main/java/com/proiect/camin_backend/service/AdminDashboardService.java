package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.AdminDashboardDto;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AdminDashboardService {
    
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final HousingRequestRepository housingRequestRepository;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;
    private final EventRepository eventRepository;
    private final AssignmentBatchRepository assignmentBatchRepository;
    private final EventSignupRepository eventSignupRepository;
    private final ContractRepository contractRepository;
    
    @Cacheable("dashboard")
    public AdminDashboardDto getDashboard() {
        log.debug("Computing admin dashboard statistics");
        
        // Execute all queries efficiently
        AdminDashboardDto.StudentsStats students = getStudentsStats();
        AdminDashboardDto.RoomsStats rooms = getRoomsStats();
        AdminDashboardDto.RequestsStats requests = getRequestsStats();
        AdminDashboardDto.TicketsStats tickets = getTicketsStats();
        AdminDashboardDto.PaymentsStats payments = getPaymentsStats();
        AdminDashboardDto.EventsStats events = getEventsStats();
        AdminDashboardDto.AiStats ai = getAiStats();
        AdminDashboardDto.LatestItems latest = getLatestItems();
        
        return AdminDashboardDto.builder()
                .students(students)
                .rooms(rooms)
                .requests(requests)
                .tickets(tickets)
                .payments(payments)
                .events(events)
                .ai(ai)
                .latest(latest)
                .build();
    }
    
    private AdminDashboardDto.StudentsStats getStudentsStats() {
        long totalStudents = userRepository.countByRole(Role.STUDENT);
        // Active students = students with valid assignments or recent activity
        long activeStudents = userRepository.countByRoleAndActive(Role.STUDENT, true);
        
        return AdminDashboardDto.StudentsStats.builder()
                .total(totalStudents)
                .active(activeStudents)
                .build();
    }
    
    private AdminDashboardDto.RoomsStats getRoomsStats() {
        long totalRooms = roomRepository.count();
        long totalBeds = roomRepository.sumTotalCapacity();
        long occupiedBeds = roomRepository.sumOccupiedBeds();
        
        double occupancyPct = totalBeds > 0 ? (double) occupiedBeds / totalBeds * 100 : 0.0;
        
        return AdminDashboardDto.RoomsStats.builder()
                .total(totalRooms)
                .occupied(occupiedBeds)
                .occupancyPct(Math.round(occupancyPct * 100.0) / 100.0) // Round to 2 decimals
                .build();
    }
    
    private AdminDashboardDto.RequestsStats getRequestsStats() {
        long submitted = housingRequestRepository.countByStatus(HousingRequestStatus.SUBMITTED);
        long inReview = housingRequestRepository.countByStatus(HousingRequestStatus.PROPOSED);
        long approved = housingRequestRepository.countByStatus(HousingRequestStatus.ASSIGNED);
        long rejected = housingRequestRepository.countByStatus(HousingRequestStatus.REJECTED);
        
        return AdminDashboardDto.RequestsStats.builder()
                .submitted(submitted)
                .inReview(inReview)
                .approved(approved)
                .rejected(rejected)
                .build();
    }
    
    private AdminDashboardDto.TicketsStats getTicketsStats() {
        long open = ticketRepository.countByStatus(TicketStatus.OPEN);
        long inProgress = ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        
        return AdminDashboardDto.TicketsStats.builder()
                .open(open)
                .inProgress(inProgress)
                .build();
    }
    
    private AdminDashboardDto.PaymentsStats getPaymentsStats() {
        LocalDate today = LocalDate.now();
        List<Payment> overduePayments = paymentRepository.findByStatusAndDueDateBefore(PaymentStatus.PENDING, today);
        
        long overdueCount = overduePayments.size();
        BigDecimal overdueAmount = overduePayments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return AdminDashboardDto.PaymentsStats.builder()
                .overdueCount(overdueCount)
                .overdueAmount(overdueAmount)
                .build();
    }
    
    private AdminDashboardDto.EventsStats getEventsStats() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in7Days = now.plusDays(7);
        
        List<Event> upcomingEvents = eventRepository.findUpcomingEventsInRange(now, in7Days);
        
        return AdminDashboardDto.EventsStats.builder()
                .upcoming7d((long) upcomingEvents.size())
                .build();
    }
    
    private AdminDashboardDto.AiStats getAiStats() {
        long pendingBatches = assignmentBatchRepository.countByStatus(AssignmentBatchStatus.PENDING);
        
        return AdminDashboardDto.AiStats.builder()
                .pendingBatches(pendingBatches)
                .build();
    }
    
    private AdminDashboardDto.LatestItems getLatestItems() {
        Pageable top5 = PageRequest.of(0, 5);
        
        // Latest housing requests
        List<AdminDashboardDto.LatestRequestItem> latestRequests = housingRequestRepository
                .findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(hr -> AdminDashboardDto.LatestRequestItem.builder()
                        .id(hr.getId())
                        .studentName(hr.getStudent().getFullName())
                        .studentEmail(hr.getStudent().getEmail())
                        .dormPref1(hr.getDormPref1())
                        .status(hr.getStatus().name())
                        .createdAt(hr.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
        
        // Latest tickets
        List<AdminDashboardDto.LatestTicketItem> latestTickets = ticketRepository
                .findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(t -> AdminDashboardDto.LatestTicketItem.builder()
                        .id(t.getId())
                        .title(t.getTitle())
                        .studentName(t.getStudent().getFullName())
                        .category(t.getCategory())
                        .status(t.getStatus().name())
                        .createdAt(t.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
        
        // Latest overdue payments
        List<AdminDashboardDto.LatestPaymentItem> latestOverduePayments = paymentRepository
                .findTop5OverduePayments()
                .stream()
                .map(p -> AdminDashboardDto.LatestPaymentItem.builder()
                        .id(p.getId())
                        .studentName(p.getContract().getStudent().getFullName())
                        .amount(p.getAmount())
                        .status(p.getStatus().name())
                        .dueDate(p.getDueDate().atStartOfDay()) // Convert LocalDate to LocalDateTime
                        .build())
                .collect(Collectors.toList());
        
        // Latest upcoming events
        LocalDateTime now = LocalDateTime.now();
        List<AdminDashboardDto.LatestEventItem> latestEvents = eventRepository
                .findUpcomingEventsInRange(now, now.plusDays(30))
                .stream()
                .limit(5)
                .map(e -> {
                    long signupsCount = eventSignupRepository.countByEventId(e.getId());
                    return AdminDashboardDto.LatestEventItem.builder()
                            .id(e.getId())
                            .title(e.getTitle())
                            .location(e.getLocation())
                            .startAt(e.getStartAt())
                            .capacity(e.getCapacity())
                            .signupsCount(signupsCount)
                            .build();
                })
                .collect(Collectors.toList());
        
        return AdminDashboardDto.LatestItems.builder()
                .requests(latestRequests)
                .tickets(latestTickets)
                .overduePayments(latestOverduePayments)
                .upcomingEvents(latestEvents)
                .build();
    }
}
