package com.proiect.camin_backend.controller;

import com.proiect.camin_backend.dto.RoomDto;
import com.proiect.camin_backend.dto.RoomFilter;
import com.proiect.camin_backend.model.RoomType;
import com.proiect.camin_backend.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
@Tag(name = "room-controller", description = "Public room operations")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class RoomController {
    
    private final RoomService roomService;
    
    @GetMapping
    @Operation(summary = "Get all rooms with optional filters")
    public ResponseEntity<List<RoomDto>> getAllRooms(
            @RequestParam(required = false) Long dormId,
            @RequestParam(required = false) RoomType type,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) Boolean availableOnly,
            @RequestParam(required = false) Boolean hasBathroom,
            @RequestParam(required = false) Boolean hasKitchen,
            @RequestParam(required = false) BigDecimal maxRent) {
        
        RoomFilter filter = RoomFilter.builder()
                .dormId(dormId)
                .type(type)
                .floor(floor)
                .availableOnly(availableOnly)
                .hasBathroom(hasBathroom)
                .hasKitchen(hasKitchen)
                .maxRent(maxRent)
                .build();
        
        List<RoomDto> rooms = roomService.findByFilters(filter);
        return ResponseEntity.ok(rooms);
    }
    
    @GetMapping("/paged")
    @Operation(summary = "Get all rooms with pagination and optional filters")
    public ResponseEntity<Page<RoomDto>> getAllRoomsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "number") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Long dormId,
            @RequestParam(required = false) RoomType type,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) Boolean availableOnly,
            @RequestParam(required = false) Boolean hasBathroom,
            @RequestParam(required = false) Boolean hasKitchen,
            @RequestParam(required = false) BigDecimal maxRent) {
        
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        RoomFilter filter = RoomFilter.builder()
                .dormId(dormId)
                .type(type)
                .floor(floor)
                .availableOnly(availableOnly)
                .hasBathroom(hasBathroom)
                .hasKitchen(hasKitchen)
                .maxRent(maxRent)
                .build();
        
        Page<RoomDto> rooms = roomService.findByFilters(filter, pageable);
        return ResponseEntity.ok(rooms);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get room by ID")
    public ResponseEntity<RoomDto> getRoomById(@PathVariable Long id) {
        RoomDto room = roomService.findById(id);
        return ResponseEntity.ok(room);
    }
}
