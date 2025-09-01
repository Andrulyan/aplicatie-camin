package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.TicketAttachment;
import com.proiect.camin_backend.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketAttachmentRepository extends JpaRepository<TicketAttachment, Long> {

    // Find attachments for a specific ticket
    List<TicketAttachment> findByTicketOrderByUploadedAtAsc(Ticket ticket);
    
    // Count attachments for a ticket
    long countByTicket(Ticket ticket);
    
    // Find attachment by storage key (for file serving)
    TicketAttachment findByStorageKey(String storageKey);
}
