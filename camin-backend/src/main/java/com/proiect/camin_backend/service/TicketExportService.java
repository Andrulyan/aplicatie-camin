package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.TicketDto;
import com.proiect.camin_backend.model.TicketStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketExportService {

    private final TicketService ticketService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Export tickets to CSV format for admin
     */
    public String exportTicketsToCSV(TicketStatus status, Long adminId) {
        List<TicketDto> tickets = ticketService.getTicketsForExport(status, adminId);
        
        StringWriter writer = new StringWriter();
        
        // Write CSV header
        writer.append("ID,Title,Description,Category,Status,Priority,Student Email,Student Name,")
              .append("Dorm Name,Room Number,Comments Count,Attachments Count,")
              .append("Created At,Updated At,Closed At\n");
        
        // Write ticket data
        for (TicketDto ticket : tickets) {
            writer.append(csvEscape(ticket.getId().toString())).append(",")
                  .append(csvEscape(ticket.getTitle())).append(",")
                  .append(csvEscape(truncateDescription(ticket.getDescription()))).append(",")
                  .append(csvEscape(ticket.getCategory())).append(",")
                  .append(csvEscape(ticket.getStatus().toString())).append(",")
                  .append(csvEscape(ticket.getPriority().toString())).append(",")
                  .append(csvEscape(ticket.getStudentEmail())).append(",")
                  .append(csvEscape(ticket.getStudentName())).append(",")
                  .append(csvEscape(ticket.getDormName() != null ? ticket.getDormName() : "")).append(",")
                  .append(csvEscape(ticket.getRoomNumber() != null ? ticket.getRoomNumber() : "")).append(",")
                  .append(csvEscape(String.valueOf(ticket.getCommentsCount()))).append(",")
                  .append(csvEscape(String.valueOf(ticket.getAttachmentsCount()))).append(",")
                  .append(csvEscape(ticket.getCreatedAt().format(DATE_FORMATTER))).append(",")
                  .append(csvEscape(ticket.getUpdatedAt() != null ? ticket.getUpdatedAt().format(DATE_FORMATTER) : "")).append(",")
                  .append(csvEscape(ticket.getClosedAt() != null ? ticket.getClosedAt().format(DATE_FORMATTER) : "")).append("\n");
        }
        
        log.info("Exported {} tickets to CSV for admin {}", tickets.size(), adminId);
        return writer.toString();
    }

    /**
     * Get appropriate filename for CSV export
     */
    public String getCsvFilename(TicketStatus status) {
        String timestamp = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String statusFilter = status != null ? "_" + status.toString().toLowerCase() : "_all";
        return "tickets_export" + statusFilter + "_" + timestamp + ".csv";
    }

    /**
     * Get content type for CSV download
     */
    public String getCsvContentType() {
        return "text/csv; charset=UTF-8";
    }

    /**
     * Escape CSV field content and handle quotes
     */
    private String csvEscape(String field) {
        if (field == null) {
            return "";
        }
        
        // If field contains comma, quote, or newline - wrap in quotes and escape internal quotes
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        
        return field;
    }

    /**
     * Truncate description for CSV export to keep file readable
     */
    private String truncateDescription(String description) {
        if (description == null) {
            return "";
        }
        
        // Truncate to 200 characters and add ellipsis if needed
        if (description.length() > 200) {
            return description.substring(0, 197) + "...";
        }
        
        // Replace newlines with spaces for better CSV formatting
        return description.replace("\n", " ").replace("\r", " ");
    }
}
