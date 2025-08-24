package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.RoomCreateRequest;
import com.proiect.camin_backend.dto.RoomDto;
import com.proiect.camin_backend.dto.RoomUpdateRequest;
import com.proiect.camin_backend.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/admin/rooms")
@RequiredArgsConstructor
@Tag(name = "admin-room-controller", description = "Admin room management operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminRoomController {
    
    private final RoomService roomService;
    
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
}

