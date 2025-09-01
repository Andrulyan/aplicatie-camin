package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.TicketComment;
import com.proiect.camin_backend.model.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

    // Find comments for a specific ticket, ordered by creation time
    Page<TicketComment> findByTicketOrderByCreatedAtAsc(Ticket ticket, Pageable pageable);
    
    // Find all comments for a ticket (for loading with ticket)
    List<TicketComment> findByTicketOrderByCreatedAtAsc(Ticket ticket);
    
    // Count comments for a ticket
    long countByTicket(Ticket ticket);
}
