package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.exception.ResourceConflictException;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.Dorm;
import com.proiect.camin_backend.model.Room;
import com.proiect.camin_backend.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoomService {
    
    private final RoomRepository roomRepository;
    private final DormService dormService;
    
    // READ operations
    @Transactional(readOnly = true)
    public List<RoomDto> findAll() {
        return roomRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<RoomDto> findAll(Pageable pageable) {
        return roomRepository.findAll(pageable)
                .map(this::mapToDto);
    }
    
    @Transactional(readOnly = true)
    public List<RoomDto> findByFilters(RoomFilter filter) {
        return roomRepository.findByFilters(
                filter.getDormId(),
                filter.getType(),
                filter.getFloor(),
                filter.getAvailableOnly(),
                filter.getHasBathroom(),
                filter.getHasKitchen(),
                filter.getMaxRent()
        ).stream().map(this::mapToDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<RoomDto> findByFilters(RoomFilter filter, Pageable pageable) {
        return roomRepository.findByFilters(
                filter.getDormId(),
                filter.getType(),
                filter.getFloor(),
                filter.getAvailableOnly(),
                filter.getHasBathroom(),
                filter.getHasKitchen(),
                filter.getMaxRent(),
                pageable
        ).map(this::mapToDto);
    }
    
    @Transactional(readOnly = true)
    public RoomDto findById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        return mapToDto(room);
    }
    
    // CREATE operation
    public RoomDto create(RoomCreateRequest request) {
        // Get dorm and validate
        Dorm dorm = dormService.findEntityById(request.getDormId());
        
        // Check uniqueness of (dormId, number)
        if (roomRepository.existsByDormIdAndNumberIgnoreCase(request.getDormId(), request.getNumber())) {
            throw new ResourceConflictException("Room number '" + request.getNumber() + "' already exists in this dorm");
        }
        
        // Validate gender policy matches dorm
        if (request.getGenderPolicy() != null && dorm.getGenderPolicy() != null 
            && !request.getGenderPolicy().equals(dorm.getGenderPolicy())) {
            throw new ResourceConflictException("Room gender policy must match dorm gender policy: " + dorm.getGenderPolicy());
        }
        
        Room room = Room.builder()
                .dorm(dorm)
                .number(request.getNumber())
                .floor(request.getFloor())
                .type(request.getType())
                .capacity(request.getCapacity())
                .bedsOccupied(0) // Always start with 0 occupied beds
                .genderPolicy(request.getGenderPolicy() != null ? request.getGenderPolicy() : dorm.getGenderPolicy())
                .active(request.getActive() != null ? request.getActive() : true)
                .monthlyRent(request.getMonthlyRent())
                .hasBathroom(request.getHasBathroom() != null ? request.getHasBathroom() : false)
                .hasKitchen(request.getHasKitchen() != null ? request.getHasKitchen() : false)
                .build();
        
        room = roomRepository.save(room);
        log.info("Created new room: {} in dorm {}", room.getNumber(), dorm.getName());
        
        // Recalculate dorm aggregates
        dormService.recalcAggregates(dorm.getId());
        
        return mapToDto(room);
    }
    
    // UPDATE operation
    public RoomDto update(Long id, RoomUpdateRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        
        boolean needsAggregateRecalc = false;
        
        // Update fields
        if (request.getNumber() != null) {
            // Check uniqueness if changing number
            if (!request.getNumber().equalsIgnoreCase(room.getNumber()) &&
                roomRepository.existsByDormIdAndNumberIgnoreCase(room.getDorm().getId(), request.getNumber())) {
                throw new ResourceConflictException("Room number '" + request.getNumber() + "' already exists in this dorm");
            }
            room.setNumber(request.getNumber());
        }
        
        if (request.getFloor() != null) {
            room.setFloor(request.getFloor());
        }
        
        if (request.getType() != null) {
            room.setType(request.getType());
        }
        
        if (request.getCapacity() != null) {
            int oldCapacity = room.getCapacity();
            room.setCapacity(request.getCapacity());
            
            // If capacity decreased below current occupied beds, adjust occupied beds
            if (request.getCapacity() < room.getBedsOccupied()) {
                room.setBedsOccupied(request.getCapacity());
                log.info("Adjusted occupied beds from {} to {} due to capacity change in room {}", 
                        room.getBedsOccupied(), request.getCapacity(), room.getNumber());
            }
            
            if (oldCapacity != request.getCapacity()) {
                needsAggregateRecalc = true;
            }
        }
        
        if (request.getGenderPolicy() != null) {
            // Validate against dorm policy
            if (room.getDorm().getGenderPolicy() != null && !request.getGenderPolicy().equals(room.getDorm().getGenderPolicy())) {
                throw new RuntimeException("Room gender policy must match dorm gender policy: " + room.getDorm().getGenderPolicy());
            }
            room.setGenderPolicy(request.getGenderPolicy());
        }
        
        if (request.getActive() != null) {
            boolean wasActive = room.getActive();
            room.setActive(request.getActive());
            if (wasActive != request.getActive()) {
                needsAggregateRecalc = true;
            }
        }
        
        if (request.getMonthlyRent() != null) {
            room.setMonthlyRent(request.getMonthlyRent());
        }
        
        if (request.getHasBathroom() != null) {
            room.setHasBathroom(request.getHasBathroom());
        }
        
        if (request.getHasKitchen() != null) {
            room.setHasKitchen(request.getHasKitchen());
        }
        
        room = roomRepository.save(room);
        log.info("Updated room: {} in dorm {}", room.getNumber(), room.getDorm().getName());
        
        // Recalculate aggregates if needed
        if (needsAggregateRecalc) {
            dormService.recalcAggregates(room.getDorm().getId());
        }
        
        return mapToDto(room);
    }
    
    // DELETE operation
    public void delete(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        
        // Only allow deletion if no beds are occupied
        if (room.getBedsOccupied() > 0) {
            throw new ResourceConflictException("Cannot delete room with occupied beds. Current occupied: " + room.getBedsOccupied());
        }
        
        Long dormId = room.getDorm().getId();
        
        roomRepository.delete(room);
        log.info("Deleted room: {} from dorm {}", room.getNumber(), room.getDorm().getName());
        
        // Recalculate dorm aggregates
        dormService.recalcAggregates(dormId);
    }
    
    // OCCUPANCY OPERATIONS
    public RoomDto occupy(Long id, Integer count) {
        if (count == null || count < 1) {
            count = 1;
        }
        
        return changeOccupancy(id, count);
    }
    
    public RoomDto free(Long id, Integer count) {
        if (count == null || count < 1) {
            count = 1;
        }
        
        return changeOccupancy(id, -count);
    }
    
    public RoomDto changeOccupancy(Long roomId, Integer delta) {
        // Use pessimistic locking
        Room room = roomRepository.lockById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found with id: " + roomId));
        
        int newOccupancy = room.getBedsOccupied() + delta;
        
        // Validate bounds
        if (newOccupancy < 0) {
            newOccupancy = 0;
        }
        if (newOccupancy > room.getCapacity()) {
            newOccupancy = room.getCapacity();
        }
        
        int actualDelta = newOccupancy - room.getBedsOccupied();
        room.setBedsOccupied(newOccupancy);
        
        room = roomRepository.save(room);
        log.info("Changed occupancy by {} in room {} (new occupancy: {}/{})", 
                actualDelta, room.getNumber(), newOccupancy, room.getCapacity());
        
        // Recalculate dorm aggregates in same transaction
        dormService.recalcAggregates(room.getDorm().getId());
        
        return mapToDto(room);
    }
    
    // UTILITY METHODS
    @Transactional(readOnly = true)
    public Room findEntityById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
    }
    
    @Transactional(readOnly = true)
    public Optional<Room> findEntityByDormIdAndNumber(Long dormId, String number) {
        return roomRepository.findAll().stream()
                .filter(r -> r.getDorm().getId().equals(dormId) && r.getNumber().equalsIgnoreCase(number))
                .findFirst();
    }
    
    @Transactional(readOnly = true)
    public boolean existsByDormIdAndNumber(Long dormId, String number) {
        return roomRepository.existsByDormIdAndNumberIgnoreCase(dormId, number);
    }
    
    public Room save(Room room) {
        return roomRepository.save(room);
    }
    
    // MAPPING
    private RoomDto mapToDto(Room room) {
        return RoomDto.builder()
                .id(room.getId())
                .dormId(room.getDorm().getId())
                .dormName(room.getDorm().getName())
                .number(room.getNumber())
                .floor(room.getFloor())
                .type(room.getType())
                .capacity(room.getCapacity())
                .bedsOccupied(room.getBedsOccupied())
                .availableBeds(room.getAvailableBeds())
                .genderPolicy(room.getGenderPolicy())
                .active(room.getActive())
                .monthlyRent(room.getMonthlyRent())
                .hasBathroom(room.getHasBathroom())
                .hasKitchen(room.getHasKitchen())
                .createdAt(room.getCreatedAt())
                .updatedAt(room.getUpdatedAt())
                .build();
    }
}
