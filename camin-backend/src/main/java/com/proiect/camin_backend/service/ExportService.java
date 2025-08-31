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
        // TODO: Implement PDF export later - for now throw UnsupportedOperationException
        throw new UnsupportedOperationException("PDF export not yet implemented - use CSV format");
    }
    
    public void exportPaymentsPDF(List<PaymentDto> payments, OutputStream out) throws IOException {
        // TODO: Implement PDF export later - for now throw UnsupportedOperationException  
        throw new UnsupportedOperationException("PDF export not yet implemented - use CSV format");
    }
}