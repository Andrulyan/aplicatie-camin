package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ImportSummary;
import com.proiect.camin_backend.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdminImportRoomsService {
    
    private final DormService dormService;
    private final RoomService roomService;
    
    public ImportSummary importRoomsFromCsv(InputStream inputStream) throws IOException {
        CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .build()
                .parse(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        
        int createdRooms = 0;
        int updatedRooms = 0;
        int createdDorms = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();
        Set<Long> affectedDormIds = new HashSet<>();
        
        for (CSVRecord record : parser) {
            try {
                RoomImportRow row = parseRow(record);
                
                // Get or create dorm
                Dorm dorm = getOrCreateDorm(row);
                if (dorm.getId() == null) {
                    // New dorm was created
                    dorm = dormService.save(dorm);
                    createdDorms++;
                    log.info("Created new dorm: {}", dorm.getName());
                }
                
                // Validate gender policy consistency
                if (row.dormGenderPolicy != null && dorm.getGenderPolicy() != null 
                    && !row.dormGenderPolicy.equals(dorm.getGenderPolicy())) {
                    throw new IllegalArgumentException("Dorm '" + dorm.getName() + 
                        "' has gender policy " + dorm.getGenderPolicy() + 
                        " but row specifies " + row.dormGenderPolicy);
                }
                
                // Check if room exists for update or create
                boolean roomExists = roomService.existsByDormIdAndNumber(dorm.getId(), row.roomNumber);
                
                if (roomExists) {
                    // Update existing room
                    Room existingRoom = roomService.findEntityByDormIdAndNumber(dorm.getId(), row.roomNumber)
                        .orElseThrow();
                    
                    updateExistingRoom(existingRoom, row);
                    updatedRooms++;
                    log.debug("Updated room: {} in dorm {}", row.roomNumber, dorm.getName());
                } else {
                    // Create new room
                    createNewRoom(dorm, row);
                    createdRooms++;
                    log.debug("Created room: {} in dorm {}", row.roomNumber, dorm.getName());
                }
                
                affectedDormIds.add(dorm.getId());
                
            } catch (Exception e) {
                errors.add("Row " + record.getRecordNumber() + ": " + e.getMessage());
                skipped++;
                log.warn("Error processing row {}: {}", record.getRecordNumber(), e.getMessage());
            }
        }
        
        // Recalculate aggregates for all affected dorms
        for (Long dormId : affectedDormIds) {
            dormService.recalcAggregates(dormId);
        }
        
        log.info("Import completed: {} rooms created, {} rooms updated, {} dorms created, {} skipped",
                createdRooms, updatedRooms, createdDorms, skipped);
        
        return ImportSummary.builder()
                .createdRooms(createdRooms)
                .updatedRooms(updatedRooms)
                .createdDorms(createdDorms)
                .skipped(skipped)
                .errors(errors)
                .build();
    }
    
    private RoomImportRow parseRow(CSVRecord record) {
        RoomImportRow row = new RoomImportRow();
        
        // Required fields
        row.dormName = getRequired(record, "dormName");
        row.roomNumber = getRequired(record, "roomNumber");
        row.type = parseRoomType(getRequired(record, "type"));
        row.capacity = parseInteger(getRequired(record, "capacity"), "capacity");
        row.roomGenderPolicy = parseGenderPolicy(getRequired(record, "roomGenderPolicy"), "roomGenderPolicy");
        row.monthlyRent = parseBigDecimal(getRequired(record, "monthlyRent"), "monthlyRent");
        
        // Optional fields
        row.address = getOptional(record, "address");
        row.dormGenderPolicy = parseOptionalGenderPolicy(getOptional(record, "dormGenderPolicy"));
        row.floor = parseOptionalInteger(getOptional(record, "floor"));
        row.active = parseOptionalBoolean(getOptional(record, "active"), true);
        row.hasBathroom = parseOptionalBoolean(getOptional(record, "hasBathroom"), false);
        row.hasKitchen = parseOptionalBoolean(getOptional(record, "hasKitchen"), false);
        
        // Validations
        if (row.capacity < 0) {
            throw new IllegalArgumentException("Capacity must be >= 0");
        }
        if (row.monthlyRent.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Monthly rent must be >= 0.00");
        }
        
        return row;
    }
    
    private Dorm getOrCreateDorm(RoomImportRow row) {
        Dorm existingDorm = dormService.findEntityByName(row.dormName);
        
        if (existingDorm != null) {
            return existingDorm;
        }
        
        // Create new dorm
        GenderPolicy genderPolicy = row.dormGenderPolicy != null ? row.dormGenderPolicy : row.roomGenderPolicy;
        
        return Dorm.builder()
                .name(row.dormName)
                .address(row.address)
                .genderPolicy(genderPolicy)
                .hasSharedKitchen(false)
                .active(true)
                .totalRooms(0)
                .totalBeds(0)
                .bedsOccupied(0)
                .build();
    }
    
    private void updateExistingRoom(Room room, RoomImportRow row) {
        room.setFloor(row.floor);
        room.setType(row.type);
        room.setCapacity(row.capacity);
        room.setGenderPolicy(row.roomGenderPolicy);
        room.setActive(row.active);
        room.setMonthlyRent(row.monthlyRent);
        room.setHasBathroom(row.hasBathroom);
        room.setHasKitchen(row.hasKitchen);
        
        // Adjust beds occupied if capacity decreased
        if (room.getBedsOccupied() > row.capacity) {
            room.setBedsOccupied(row.capacity);
        }
        
        roomService.save(room);
    }
    
    private void createNewRoom(Dorm dorm, RoomImportRow row) {
        Room room = Room.builder()
                .dorm(dorm)
                .number(row.roomNumber)
                .floor(row.floor)
                .type(row.type)
                .capacity(row.capacity)
                .bedsOccupied(0)
                .genderPolicy(row.roomGenderPolicy)
                .active(row.active)
                .monthlyRent(row.monthlyRent)
                .hasBathroom(row.hasBathroom)
                .hasKitchen(row.hasKitchen)
                .build();
        
        roomService.save(room);
    }
    
    // Parsing helper methods
    private String getRequired(CSVRecord record, String column) {
        if (!record.isMapped(column)) {
            throw new IllegalArgumentException("Missing required column: " + column);
        }
        String value = record.get(column);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Required field '" + column + "' is empty");
        }
        return value.trim();
    }
    
    private String getOptional(CSVRecord record, String column) {
        if (!record.isMapped(column)) {
            return null;
        }
        String value = record.get(column);
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
    
    private RoomType parseRoomType(String value) {
        try {
            return RoomType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid room type: " + value + 
                ". Must be one of: " + Arrays.toString(RoomType.values()));
        }
    }
    
    private GenderPolicy parseGenderPolicy(String value, String fieldName) {
        try {
            return GenderPolicy.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid " + fieldName + ": " + value + 
                ". Must be one of: " + Arrays.toString(GenderPolicy.values()));
        }
    }
    
    private GenderPolicy parseOptionalGenderPolicy(String value) {
        if (value == null) return null;
        try {
            return GenderPolicy.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid gender policy: " + value + 
                ". Must be one of: " + Arrays.toString(GenderPolicy.values()));
        }
    }
    
    private Integer parseInteger(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + fieldName + ": " + value);
        }
    }
    
    private Integer parseOptionalInteger(String value) {
        if (value == null) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number: " + value);
        }
    }
    
    private BigDecimal parseBigDecimal(String value, String fieldName) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + fieldName + ": " + value);
        }
    }
    
    private Boolean parseOptionalBoolean(String value, Boolean defaultValue) {
        if (value == null) return defaultValue;
        
        String normalized = value.toLowerCase().trim();
        switch (normalized) {
            case "true":
            case "1":
            case "yes":
            case "y":
                return true;
            case "false":
            case "0":
            case "no":
            case "n":
                return false;
            default:
                throw new IllegalArgumentException("Invalid boolean value: " + value);
        }
    }
    
    // Helper class for row data
    private static class RoomImportRow {
        String dormName;
        String address;
        GenderPolicy dormGenderPolicy;
        String roomNumber;
        Integer floor;
        RoomType type;
        Integer capacity;
        GenderPolicy roomGenderPolicy;
        Boolean active;
        BigDecimal monthlyRent;
        Boolean hasBathroom;
        Boolean hasKitchen;
    }
}
