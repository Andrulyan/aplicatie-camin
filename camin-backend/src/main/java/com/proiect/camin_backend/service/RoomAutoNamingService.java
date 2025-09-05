package com.proiect.camin_backend.service;

import com.proiect.camin_backend.model.Room;
import com.proiect.camin_backend.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomAutoNamingService {

    private final RoomRepository roomRepository;

    /**
     * Preview what rooms would be auto-named
     * @param limit Maximum number of rooms to preview (default: all)
     * @return Preview information
     */
    public Map<String, Object> previewAutoNaming(Integer limit) {
        List<Room> unnamedRooms = findUnnamedRooms();
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalUnnamed", unnamedRooms.size());
        
        if (unnamedRooms.isEmpty()) {
            result.put("message", "Toate camerele au deja nume setate.");
            result.put("preview", Collections.emptyList());
            return result;
        }
        
        // Apply limit if specified
        List<Room> roomsToProcess = limit != null && limit < unnamedRooms.size() 
            ? unnamedRooms.subList(0, limit) 
            : unnamedRooms;
        
        List<Map<String, Object>> preview = roomsToProcess.stream()
            .map(this::generateRoomNamePreview)
            .collect(Collectors.toList());
        
        result.put("toProcess", roomsToProcess.size());
        result.put("preview", preview);
        result.put("namingPattern", "Pattern: {DormCode}-{Floor}-{Number} (ex: P3-2-205)");
        
        return result;
    }

    /**
     * Apply auto-naming to unnamed rooms
     * @param limit Maximum number of rooms to process (default: all)
     * @return Results of the operation
     */
    @Transactional
    public Map<String, Object> applyAutoNaming(Integer limit) {
        List<Room> unnamedRooms = findUnnamedRooms();
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalUnnamed", unnamedRooms.size());
        
        if (unnamedRooms.isEmpty()) {
            result.put("updated", 0);
            result.put("message", "Nu există camere fără nume de procesat.");
            result.put("success", true);
            return result;
        }
        
        // Apply limit if specified
        List<Room> roomsToProcess = limit != null && limit < unnamedRooms.size() 
            ? unnamedRooms.subList(0, limit) 
            : unnamedRooms;
        
        List<String> updatedRooms = new ArrayList<>();
        int successCount = 0;
        
        for (Room room : roomsToProcess) {
            try {
                String newName = generateRoomName(room);
                String oldIdentifier = formatRoomIdentifier(room);
                
                room.setName(newName);
                roomRepository.save(room);
                
                updatedRooms.add(String.format("%s → %s", oldIdentifier, newName));
                successCount++;
                
                log.info("Auto-named room: {} → {}", oldIdentifier, newName);
                
            } catch (Exception e) {
                log.error("Failed to auto-name room ID {}: {}", room.getId(), e.getMessage());
            }
        }
        
        result.put("updated", successCount);
        result.put("failed", roomsToProcess.size() - successCount);
        result.put("updatedRooms", updatedRooms);
        result.put("success", successCount > 0);
        result.put("message", String.format("Successfully auto-named %d rooms out of %d processed.", 
                                           successCount, roomsToProcess.size()));
        
        return result;
    }

    /**
     * Get statistics about room naming status
     */
    public Map<String, Object> getNamingStatistics() {
        long totalRooms = roomRepository.count();
        List<Room> unnamedRooms = findUnnamedRooms();
        long namedRooms = totalRooms - unnamedRooms.size();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRooms", totalRooms);
        stats.put("namedRooms", namedRooms);
        stats.put("unnamedRooms", unnamedRooms.size());
        stats.put("namingCompletionPercentage", totalRooms > 0 ? (namedRooms * 100.0 / totalRooms) : 100.0);
        
        // Group unnamed rooms by dorm
        Map<String, Long> unnamedByDorm = unnamedRooms.stream()
            .collect(Collectors.groupingBy(
                room -> room.getDorm().getDormCode().name(),
                Collectors.counting()
            ));
        stats.put("unnamedByDorm", unnamedByDorm);
        
        return stats;
    }

    private List<Room> findUnnamedRooms() {
        return roomRepository.findAll().stream()
            .filter(room -> room.getName() == null || room.getName().trim().isEmpty())
            .sorted((r1, r2) -> {
                // Sort by dorm, then floor, then number
                int dormCompare = r1.getDorm().getDormCode().compareTo(r2.getDorm().getDormCode());
                if (dormCompare != 0) return dormCompare;
                
                int floorCompare = Integer.compare(
                    r1.getFloor() != null ? r1.getFloor() : 0,
                    r2.getFloor() != null ? r2.getFloor() : 0
                );
                if (floorCompare != 0) return floorCompare;
                
                return r1.getNumber().compareTo(r2.getNumber());
            })
            .collect(Collectors.toList());
    }

    private String generateRoomName(Room room) {
        String dormCode = room.getDorm().getDormCode().name();
        String floor = room.getFloor() != null ? room.getFloor().toString() : "0";
        String number = room.getNumber();
        
        return String.format("%s-%s-%s", dormCode, floor, number);
    }

    private Map<String, Object> generateRoomNamePreview(Room room) {
        Map<String, Object> preview = new HashMap<>();
        preview.put("roomId", room.getId());
        preview.put("currentIdentifier", formatRoomIdentifier(room));
        preview.put("proposedName", generateRoomName(room));
        preview.put("dorm", room.getDorm().getDormCode().name());
        preview.put("floor", room.getFloor());
        preview.put("number", room.getNumber());
        preview.put("capacity", room.getCapacity());
        
        return preview;
    }

    private String formatRoomIdentifier(Room room) {
        return String.format("Room ID %d (%s, Floor %s, Number %s)", 
                           room.getId(),
                           room.getDorm().getDormCode().name(),
                           room.getFloor() != null ? room.getFloor() : "?",
                           room.getNumber());
    }
}
