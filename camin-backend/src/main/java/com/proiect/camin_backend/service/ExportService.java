package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ContractDto;
import com.proiect.camin_backend.dto.PaymentDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExportService {
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public void exportContractsCSV(List<ContractDto> contracts, OutputStream out) throws IOException {
        try (CSVPrinter printer = CSVFormat.DEFAULT.builder()
                .setHeader("ID", "Student Name", "Student Email", "Room Number", "Dorm Name", 
                         "Start Date", "End Date", "Base Price", "Reduction", "Total Due", 
                         "Status", "Created At")
                .build()
                .print(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
            
            for (ContractDto contract : contracts) {
                printer.printRecord(
                    contract.getId(),
                    contract.getStudentName(),
                    contract.getStudentEmail(),
                    contract.getRoomNumber(),
                    contract.getDormName(),
                    contract.getStartDate() != null ? contract.getStartDate().format(DATE_FORMAT) : "",
                    contract.getEndDate() != null ? contract.getEndDate().format(DATE_FORMAT) : "",
                    contract.getBasePrice(),
                    contract.getReduction(),
                    contract.getTotalDue(),
                    contract.getStatus(),
                    contract.getCreatedAt() != null ? contract.getCreatedAt().format(DATETIME_FORMAT) : ""
                );
            }
        }
        log.info("Exported {} contracts to CSV", contracts.size());
    }
    
    public void exportPaymentsCSV(List<PaymentDto> payments, OutputStream out) throws IOException {
        try (CSVPrinter printer = CSVFormat.DEFAULT.builder()
                .setHeader("ID", "Contract ID", "Month", "Month Name", "Amount", "Due Date", 
                         "Status", "Paid At", "Method", "Student Name", "Student Email", 
                         "Room Number", "Dorm Name", "Created At")
                .build()
                .print(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
            
            for (PaymentDto payment : payments) {
                printer.printRecord(
                    payment.getId(),
                    payment.getContractId(),
                    payment.getMonth(),
                    payment.getMonthName(),
                    payment.getAmount(),
                    payment.getDueDate() != null ? payment.getDueDate().format(DATE_FORMAT) : "",
                    payment.getStatus(),
                    payment.getPaidAt() != null ? payment.getPaidAt().format(DATETIME_FORMAT) : "",
                    payment.getMethod(),
                    payment.getStudentName(),
                    payment.getStudentEmail(),
                    payment.getRoomNumber(),
                    payment.getDormName(),
                    payment.getCreatedAt() != null ? payment.getCreatedAt().format(DATETIME_FORMAT) : ""
                );
            }
        }
        log.info("Exported {} payments to CSV", payments.size());
    }
    
    public void exportContractsPDF(List<ContractDto> contracts, OutputStream out) throws IOException {
        // Simple PDF implementation using HTML-like format for now
        log.warn("PDF export requested but not fully implemented - providing simple text format");
        
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        writer.println("CONTRACTE - EXPORT PDF");
        writer.println("======================");
        writer.println();
        
        for (ContractDto contract : contracts) {
            writer.println("Contract #" + contract.getId());
            writer.println("Student: " + contract.getStudentName() + " (" + contract.getStudentEmail() + ")");
            writer.println("Camera: " + contract.getRoomNumber() + " - " + contract.getDormName());
            writer.println("Perioada: " + 
                (contract.getStartDate() != null ? contract.getStartDate().format(DATE_FORMAT) : "N/A") + " - " +
                (contract.getEndDate() != null ? contract.getEndDate().format(DATE_FORMAT) : "N/A"));
            writer.println("Suma: " + contract.getTotalDue() + " RON");
            writer.println("Status: " + contract.getStatus());
            writer.println("--------------------------------------");
            writer.println();
        }
        
        writer.flush();
        log.info("Exported {} contracts to simple PDF format", contracts.size());
    }
    
    public void exportPaymentsPDF(List<PaymentDto> payments, OutputStream out) throws IOException {
        // Simple PDF implementation using HTML-like format for now
        log.warn("PDF export requested but not fully implemented - providing simple text format");
        
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        writer.println("PLATI - EXPORT PDF");
        writer.println("==================");
        writer.println();
        
        for (PaymentDto payment : payments) {
            writer.println("Plata #" + payment.getId());
            writer.println("Student: " + payment.getStudentName() + " (" + payment.getStudentEmail() + ")");
            writer.println("Camera: " + payment.getRoomNumber() + " - " + payment.getDormName());
            writer.println("Luna: " + payment.getMonthName() + " (" + payment.getMonth() + ")");
            writer.println("Suma: " + payment.getAmount() + " RON");
            writer.println("Status: " + payment.getStatus());
            if (payment.getPaidAt() != null) {
                writer.println("Platit la: " + payment.getPaidAt().format(DATETIME_FORMAT));
                writer.println("Metoda: " + payment.getMethod());
            }
            writer.println("Scadenta: " + 
                (payment.getDueDate() != null ? payment.getDueDate().format(DATE_FORMAT) : "N/A"));
            writer.println("--------------------------------------");
            writer.println();
        }
        
        writer.flush();
        log.info("Exported {} payments to simple PDF format", payments.size());
    }
}