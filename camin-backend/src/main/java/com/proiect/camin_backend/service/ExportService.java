package com.proiect.camin_backend.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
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
    
    public void exportContractsPDF(List<ContractDto> contracts, OutputStream out) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate()); // Landscape for better table fit
        PdfWriter.getInstance(document, out);
        
        document.open();
        
        // Add title
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Student Contracts Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);
        
        // Add generation date
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10);
        Paragraph date = new Paragraph("Generated on: " + java.time.LocalDateTime.now().format(DATETIME_FORMAT), normalFont);
        date.setAlignment(Element.ALIGN_RIGHT);
        date.setSpacingAfter(20);
        document.add(date);
        
        // Create table
        PdfPTable table = new PdfPTable(8); // 8 columns
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        
        // Set column widths
        float[] columnWidths = {1f, 2.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1f};
        table.setWidths(columnWidths);
        
        // Add headers
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        String[] headers = {"ID", "Student", "Room", "Dorm", "Start Date", "Base Price", "Total Due", "Status"};
        
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setPadding(5);
            table.addCell(cell);
        }
        
        // Add data rows
        Font dataFont = new Font(Font.FontFamily.HELVETICA, 9);
        for (ContractDto contract : contracts) {
            table.addCell(new PdfPCell(new Phrase(contract.getId().toString(), dataFont)));
            table.addCell(new PdfPCell(new Phrase(contract.getStudentName() != null ? contract.getStudentName() : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(contract.getRoomNumber() != null ? contract.getRoomNumber() : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(contract.getDormName() != null ? contract.getDormName() : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(contract.getStartDate() != null ? contract.getStartDate().format(DATE_FORMAT) : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(contract.getBasePrice() != null ? contract.getBasePrice().toString() + " RON" : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(contract.getTotalDue() != null ? contract.getTotalDue().toString() + " RON" : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(contract.getStatus() != null ? contract.getStatus().toString() : "", dataFont)));
        }
        
        document.add(table);
        
        // Add footer
        Paragraph footer = new Paragraph("UPB - ACS - Student Housing System", normalFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(20);
        document.add(footer);
        
        document.close();
        log.info("Exported {} contracts to PDF", contracts.size());
    }
    
    public void exportPaymentsPDF(List<PaymentDto> payments, OutputStream out) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4.rotate()); // Landscape for better table fit
        PdfWriter.getInstance(document, out);
        
        document.open();
        
        // Add title
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Student Payments Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);
        
        // Add generation date
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10);
        Paragraph date = new Paragraph("Generated on: " + java.time.LocalDateTime.now().format(DATETIME_FORMAT), normalFont);
        date.setAlignment(Element.ALIGN_RIGHT);
        date.setSpacingAfter(20);
        document.add(date);
        
        // Create table
        PdfPTable table = new PdfPTable(8); // 8 columns
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        
        // Set column widths
        float[] columnWidths = {1f, 2.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1f};
        table.setWidths(columnWidths);
        
        // Add headers
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        String[] headers = {"ID", "Student", "Month", "Amount", "Due Date", "Status", "Paid At", "Room"};
        
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setPadding(5);
            table.addCell(cell);
        }
        
        // Add data rows
        Font dataFont = new Font(Font.FontFamily.HELVETICA, 9);
        for (PaymentDto payment : payments) {
            table.addCell(new PdfPCell(new Phrase(payment.getId().toString(), dataFont)));
            table.addCell(new PdfPCell(new Phrase(payment.getStudentName() != null ? payment.getStudentName() : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(payment.getMonthName() != null ? payment.getMonthName() : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(payment.getAmount() != null ? payment.getAmount().toString() + " RON" : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(payment.getDueDate() != null ? payment.getDueDate().format(DATE_FORMAT) : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(payment.getStatus() != null ? payment.getStatus().toString() : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(payment.getPaidAt() != null ? payment.getPaidAt().format(DATETIME_FORMAT) : "", dataFont)));
            table.addCell(new PdfPCell(new Phrase(payment.getRoomNumber() != null ? payment.getRoomNumber() + " (" + payment.getDormName() + ")" : "", dataFont)));
        }
        
        document.add(table);
        
        // Add footer
        Paragraph footer = new Paragraph("UPB - ACS - Student Housing System", normalFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(20);
        document.add(footer);
        
        document.close();
        log.info("Exported {} payments to PDF", payments.size());
    }
}
