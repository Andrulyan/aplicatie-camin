package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.RoomCreateRequest;
import com.proiect.camin_backend.dto.RoomDto;
import com.proiect.camin_backend.dto.RoomUpdateRequest;
import com.proiect.camin_backend.dto.RoomViewDto;
import com.proiect.camin_backend.service.RoomService;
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
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/rooms")
@RequiredArgsConstructor
@Tag(name = "admin-room-controller", description = "Admin room management operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminRoomController {
    
    private final RoomService roomService;
    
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
}


