package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.service.RoomService;
import com.proiect.camin_backend.service.RoomAutoNamingService;
import com.proiect.camin_backend.service.RoomAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/rooms")
@RequiredArgsConstructor
@Tag(name = "admin-room-controller", description = "Admin room management operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminRoomController {
    
    private final RoomService roomService;
    private final RoomAssignmentService roomAssignmentService;
    private final RoomAutoNamingService roomAutoNamingService;
    
    @GetMapping
    @Operation(summary = "Get all rooms for admin")
    public ResponseEntity<Page<RoomDto>> getAllRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RoomDto> rooms = roomService.findAll(pageable);
        return ResponseEntity.ok(rooms);
    }
    
    @PostMapping
    @Operation(summary = "Create a new room")
    public ResponseEntity<RoomDto> createRoom(@Valid @RequestBody RoomCreateRequest request) {
        RoomDto createdRoom = roomService.create(request);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdRoom.getId())
                .toUri();
        
        return ResponseEntity.created(location).body(createdRoom);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update an existing room")
    public ResponseEntity<RoomDto> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody RoomUpdateRequest request) {
        
        RoomDto updatedRoom = roomService.update(id, request);
        return ResponseEntity.ok(updatedRoom);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a room")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        roomService.delete(id);
        return ResponseEntity.ok().build();
    }
    
    @PatchMapping("/{id}/occupy")
    @Operation(summary = "Occupy beds in a room")
    public ResponseEntity<RoomDto> occupyRoom(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer count) {
        
        RoomDto updatedRoom = roomService.occupy(id, count);
        return ResponseEntity.ok(updatedRoom);
    }
    
    @PatchMapping("/{id}/free")
    @Operation(summary = "Free beds in a room")
    public ResponseEntity<RoomDto> freeRoom(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer count) {
        
        RoomDto updatedRoom = roomService.free(id, count);
        return ResponseEntity.ok(updatedRoom);
    }
    
    // BY-CODE endpoints
    @GetMapping("/by-code")
    @Operation(summary = "Get rooms by dorm code with pagination")
    public ResponseEntity<Page<RoomViewDto>> getRoomsByDormCode(
            @RequestParam String dormCode,
            Pageable pageable) {
        
        Page<RoomViewDto> rooms = roomService.findByDormCode(dormCode, pageable);
        return ResponseEntity.ok(rooms);
    }
    
    @GetMapping("/by-code/{dormCode}/{number}")
    @Operation(summary = "Get room by dorm code and room number")
    public ResponseEntity<RoomViewDto> getRoomByCode(
            @PathVariable String dormCode,
            @PathVariable String number) {
        
        RoomViewDto room = roomService.findByDormCodeAndNumber(dormCode, number);
        return ResponseEntity.ok(room);
    }
    
    @GetMapping("/audit")
    @Operation(summary = "Get comprehensive room audit report", 
               description = "Returns room distribution, naming issues, gender policy problems, and occupancy inconsistencies for admin review")
    public ResponseEntity<Map<String, Object>> getRoomsAudit() {
        Map<String, Object> auditReport = roomService.generateRoomsAudit();
        return ResponseEntity.ok(auditReport);
    }
    
    @PatchMapping("/by-code/{dormCode}/{number}/occupy")
    @Operation(summary = "Occupy beds in a room by dorm code and room number")
    public ResponseEntity<Void> occupyRoomByCode(
            @PathVariable String dormCode,
            @PathVariable String number,
            @RequestParam(defaultValue = "1") Integer count) {
        
        roomService.occupyByCode(dormCode, number, count);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/by-code/{dormCode}/{number}/free")
    @Operation(summary = "Free beds in a room by dorm code and room number")
    public ResponseEntity<Void> freeRoomByCode(
            @PathVariable String dormCode,
            @PathVariable String number,
            @RequestParam(defaultValue = "1") Integer count) {
        
        roomService.freeByCode(dormCode, number, count);
        return ResponseEntity.noContent().build();
    }
    
    // SEARCH ENDPOINTS
    @GetMapping("/search/by-student")
    @Operation(summary = "Search rooms by student name or email")
    public ResponseEntity<List<RoomSearchResultDto>> searchByStudent(
            @RequestParam String nameOrEmail) {
        
        List<RoomSearchResultDto> results = roomAssignmentService.searchByStudent(nameOrEmail);
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/search/by-room")
    @Operation(summary = "Search rooms by room ID or name")
    public ResponseEntity<List<RoomSearchResultDto>> searchByRoom(
            @RequestParam String roomIdOrName) {
        
        List<RoomSearchResultDto> results = roomAssignmentService.searchByRoom(roomIdOrName);
        return ResponseEntity.ok(results);
    }
    
    // FILTER ENDPOINTS
    @GetMapping("/filter/occupied")
    @Operation(summary = "Get fully occupied rooms")
    public ResponseEntity<List<RoomDto>> getOccupiedRooms() {
        List<RoomDto> rooms = roomService.findAll().stream()
                .filter(room -> room.getBedsOccupied().equals(room.getCapacity()))
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(rooms);
    }
    
    @GetMapping("/filter/partial")
    @Operation(summary = "Get partially occupied rooms")
    public ResponseEntity<List<RoomDto>> getPartialRooms() {
        List<RoomDto> rooms = roomService.findAll().stream()
                .filter(room -> room.getBedsOccupied() > 0 && room.getBedsOccupied() < room.getCapacity())
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(rooms);
    }
    
    @GetMapping("/filter/vacant")
    @Operation(summary = "Get vacant rooms")
    public ResponseEntity<List<RoomDto>> getVacantRooms() {
        List<RoomDto> rooms = roomService.findAll().stream()
                .filter(room -> room.getBedsOccupied() == 0)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(rooms);
    }
    
    // OCCUPANTS ENDPOINT
    @GetMapping("/{roomId}/occupants")
    @Operation(summary = "Get current occupants of a room")
    public ResponseEntity<List<RoomOccupantDto>> getRoomOccupants(@PathVariable Long roomId) {
        List<RoomOccupantDto> occupants = roomAssignmentService.getRoomOccupants(roomId);
        return ResponseEntity.ok(occupants);
    }
    
    // ASSIGNMENT ENDPOINT
    @PostMapping("/{roomId}/assign/{studentId}")
    @Operation(summary = "Manually assign student to room with gender policy validation")
    public ResponseEntity<Void> assignStudentToRoom(
            @PathVariable Long roomId,
            @PathVariable Long studentId,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate) {
        
        java.time.LocalDate from = fromDate != null ? java.time.LocalDate.parse(fromDate) : null;
        java.time.LocalDate to = toDate != null ? java.time.LocalDate.parse(toDate) : null;
        
        roomAssignmentService.assignStudentToRoom(studentId, roomId, from, to);
        return ResponseEntity.ok().build();
    }
    
    // ROOM AUTONAMING ENDPOINTS
    
    @GetMapping("/autonaming/stats")
    @Operation(summary = "Get room naming statistics", 
               description = "Returns statistics about named vs unnamed rooms across all dorms")
    public ResponseEntity<Map<String, Object>> getAutoNamingStats() {
        Map<String, Object> stats = roomAutoNamingService.getNamingStatistics();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/autonaming/preview")
    @Operation(summary = "Preview room auto-naming", 
               description = "Shows what rooms would be auto-named without applying changes")
    public ResponseEntity<Map<String, Object>> previewAutoNaming(
            @RequestParam(required = false) Integer limit) {
        Map<String, Object> preview = roomAutoNamingService.previewAutoNaming(limit);
        return ResponseEntity.ok(preview);
    }
    
    @PostMapping("/autonaming/apply")
    @Operation(summary = "Apply room auto-naming", 
               description = "Applies automatic naming to rooms without names using pattern: {DormCode}-{Floor}-{Number}")
    public ResponseEntity<Map<String, Object>> applyAutoNaming(
            @Valid @RequestBody AutonameRequest request) {
        
        if (Boolean.TRUE.equals(request.getDryRun())) {
            // If dryRun is true, return preview instead
            Map<String, Object> preview = roomAutoNamingService.previewAutoNaming(request.getLimit());
            preview.put("dryRun", true);
            return ResponseEntity.ok(preview);
        }
        
        Map<String, Object> result = roomAutoNamingService.applyAutoNaming(request.getLimit());
        return ResponseEntity.ok(result);
    }
}


