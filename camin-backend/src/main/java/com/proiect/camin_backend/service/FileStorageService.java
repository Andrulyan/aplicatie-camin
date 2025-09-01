package com.proiect.camin_backend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    private final Path rootLocation;
    private final String uploadDir;

    public FileStorageService(@Value("${app.file.upload-dir:storage}") String uploadDir) {
        this.uploadDir = uploadDir;
        this.rootLocation = Paths.get(uploadDir);
        try {
            Files.createDirectories(this.rootLocation);
            log.info("File storage initialized at: {}", this.rootLocation.toAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    /**
     * Store a file for a specific ticket
     */
    public String storeTicketFile(MultipartFile file, Long ticketId) {
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Failed to store empty file " + filename);
            }
            
            if (filename.contains("..")) {
                throw new RuntimeException("Cannot store file with relative path outside current directory " + filename);
            }

            // Create unique filename with timestamp and UUID
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String uuid = UUID.randomUUID().toString().substring(0, 8);
            String extension = getFileExtension(filename);
            String uniqueFilename = String.format("%s_%s_%s%s", timestamp, uuid, 
                                   sanitizeFilename(getFilenameWithoutExtension(filename)), extension);

            // Create ticket-specific directory
            Path ticketDir = this.rootLocation.resolve("tickets").resolve(ticketId.toString());
            Files.createDirectories(ticketDir);

            // Store the file
            Path targetLocation = ticketDir.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Return the storage key (relative path from root)
            String storageKey = "tickets/" + ticketId + "/" + uniqueFilename;
            log.info("File stored successfully: {}", storageKey);
            return storageKey;

        } catch (IOException ex) {
            throw new RuntimeException("Failed to store file " + filename, ex);
        }
    }

    /**
     * Load a file as Resource by storage key
     */
    public Resource loadFileAsResource(String storageKey) {
        try {
            Path file = this.rootLocation.resolve(storageKey);
            Resource resource = new UrlResource(file.toUri());
            
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read file: " + storageKey);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Could not read file: " + storageKey, ex);
        }
    }

    /**
     * Delete a file by storage key
     */
    public void deleteFile(String storageKey) {
        try {
            Path file = this.rootLocation.resolve(storageKey);
            Files.deleteIfExists(file);
            log.info("File deleted: {}", storageKey);
        } catch (IOException ex) {
            log.warn("Could not delete file: {}", storageKey, ex);
        }
    }

    /**
     * Check if file exists
     */
    public boolean fileExists(String storageKey) {
        Path file = this.rootLocation.resolve(storageKey);
        return Files.exists(file);
    }

    /**
     * Get file size
     */
    public long getFileSize(String storageKey) {
        try {
            Path file = this.rootLocation.resolve(storageKey);
            return Files.size(file);
        } catch (IOException ex) {
            log.warn("Could not get file size: {}", storageKey, ex);
            return 0;
        }
    }

    /**
     * Validate file type for ticket attachments
     */
    public boolean isValidFileType(String contentType, String filename) {
        if (contentType == null) return false;
        
        // Allow images
        if (contentType.startsWith("image/")) {
            return contentType.equals("image/jpeg") || 
                   contentType.equals("image/png") || 
                   contentType.equals("image/gif") ||
                   contentType.equals("image/webp");
        }
        
        // Allow documents
        if (contentType.startsWith("application/")) {
            return contentType.equals("application/pdf") ||
                   contentType.equals("application/msword") ||
                   contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        }
        
        // Allow text files
        if (contentType.startsWith("text/")) {
            return contentType.equals("text/plain");
        }
        
        return false;
    }

    /**
     * Check file size limits
     */
    public boolean isValidFileSize(long fileSize) {
        // Max 10MB per file
        return fileSize <= 10 * 1024 * 1024;
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot) : "";
    }

    private String getFilenameWithoutExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(0, lastDot) : filename;
    }

    private String sanitizeFilename(String filename) {
        // Remove special characters and keep only alphanumeric, dash, underscore
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
