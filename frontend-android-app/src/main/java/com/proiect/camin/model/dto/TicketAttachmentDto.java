package com.proiect.camin.model.dto;

public class TicketAttachmentDto {
    private Long id;
    private Long ticketId;
    private String filename;
    private String contentType;
    private Long size;
    private String uploadedAt;
    
    // Download URL or storage key (for authorized access)
    private String downloadUrl;

    // Constructors
    public TicketAttachmentDto() {}

    public TicketAttachmentDto(Long id, Long ticketId, String filename, String contentType, 
                              Long size, String uploadedAt, String downloadUrl) {
        this.id = id;
        this.ticketId = ticketId;
        this.filename = filename;
        this.contentType = contentType;
        this.size = size;
        this.uploadedAt = uploadedAt;
        this.downloadUrl = downloadUrl;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }

    public String getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(String uploadedAt) { this.uploadedAt = uploadedAt; }

    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }

    // Helper methods
    public String getFormattedSize() {
        if (size == null) return "0 B";
        
        String[] units = {"B", "KB", "MB", "GB"};
        long bytes = size;
        int unitIndex = 0;
        
        while (bytes >= 1024 && unitIndex < units.length - 1) {
            bytes /= 1024;
            unitIndex++;
        }
        
        return bytes + " " + units[unitIndex];
    }

    public boolean isImage() {
        return contentType != null && contentType.startsWith("image/");
    }
}
