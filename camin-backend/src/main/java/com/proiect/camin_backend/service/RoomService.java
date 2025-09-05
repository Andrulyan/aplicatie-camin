package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.exception.ResourceConflictException;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.Dorm;
import com.proiect.camin_backend.model.DormCode;
import com.proiect.camin_backend.model.Room;
import com.proiect.camin_backend.model.RoomType;
import com.proiect.camin_backend.model.GenderPolicy;
import com.proiect.camin_backend.repository.RoomRepository;
import com.proiect.camin_backend.repository.DormRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoomService {
    
    private final RoomRepository roomRepository;
    private final DormRepository dormRepository;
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
                filter.getGenderPolicy(),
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
                filter.getGenderPolicy(),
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
    
    @Transactional(readOnly = true)
    public RoomViewDto findByDormCodeAndNumber(String dormCode, String number) {
        DormCode dormCodeEnum = DormCode.valueOf(dormCode.toUpperCase());
        Room room = roomRepository.findByDorm_DormCodeAndNumber(dormCodeEnum, number)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with dorm code: " + dormCode + " and number: " + number));
        return mapToViewDto(room);
    }
    
    @Transactional(readOnly = true)
    public Page<RoomViewDto> findByDormCode(String dormCode, Pageable pageable) {
        DormCode dormCodeEnum = DormCode.valueOf(dormCode.toUpperCase());
        return roomRepository.findByDorm_DormCode(dormCodeEnum, pageable)
                .map(this::mapToViewDto);
    }
    
    // CREATE operation
    public RoomDto create(RoomCreateRequest request) {
        // Get dorm and validate
        Dorm dorm = resolveDorm(request.getDormId(), request.getDormCode());
        
        // Check uniqueness of (dormId, number)
        if (roomRepository.existsByDormIdAndNumberIgnoreCase(dorm.getId(), request.getNumber())) {
            throw new ResourceConflictException("Room number '" + request.getNumber() + "' already exists in this dorm");
        }
        

        
        Room room = Room.builder()
                .dorm(dorm)
                .number(request.getNumber())
                .floor(request.getFloor())
                .type(request.getType())
                .capacity(request.getCapacity())
                .bedsOccupied(0) // Always start with 0 occupied beds
                .genderPolicy(request.getGenderPolicy())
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
        
        // Update dorm if provided
        if (request.getDormId() != null || request.getDormCode() != null) {
            Dorm newDorm = resolveDorm(request.getDormId(), request.getDormCode());
            
            // Check uniqueness if changing dorm or number
            if (!newDorm.getId().equals(room.getDorm().getId()) || 
                (request.getNumber() != null && !request.getNumber().equalsIgnoreCase(room.getNumber()))) {
                String numberToCheck = request.getNumber() != null ? request.getNumber() : room.getNumber();
                if (roomRepository.existsByDormIdAndNumberIgnoreCase(newDorm.getId(), numberToCheck)) {
                    throw new ResourceConflictException("Room number '" + numberToCheck + "' already exists in this dorm");
                }
            }
            
            room.setDorm(newDorm);
            needsAggregateRecalc = true;
        }
        
        // Update fields
        if (request.getNumber() != null) {
            // Check uniqueness if changing number (and not already checked above)
            if (request.getDormId() == null && request.getDormCode() == null &&
                !request.getNumber().equalsIgnoreCase(room.getNumber()) &&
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

    private RoomViewDto mapToViewDto(Room room) {
        return RoomViewDto.builder()
                .dormId(room.getDorm().getId())
                .dormCode(room.getDorm().getDormCode())
                .dormName(room.getDorm().getName())
                .dormAddress(room.getDorm().getAddress())
                .roomId(room.getId())
                .number(room.getNumber())
                .floor(room.getFloor())
                .type(room.getType())
                .capacity(room.getCapacity())
                .bedsOccupied(room.getBedsOccupied())
                .active(room.getActive())
                .hasBathroom(room.getHasBathroom())
                .hasKitchen(room.getHasKitchen())
                .monthlyRent(room.getMonthlyRent())
                .genderPolicy(room.getGenderPolicy())
                .createdAt(room.getCreatedAt())
                .updatedAt(room.getUpdatedAt())
                .build();
    }

    private Dorm resolveDorm(Long dormId, DormCode dormCode) {
        Dorm dorm;
        if (dormId != null) {
            dorm = dormService.findEntityById(dormId);
        } else if (dormCode != null) {
            dorm = dormService.findEntityByCode(dormCode.name());
        } else {
            throw new IllegalArgumentException("Either dormId or dormCode must be provided");
        }
        return dorm;
    }
    
    // BY-CODE operations
    public void occupyByCode(String dormCode, String number, Integer count) {
        DormCode dormCodeEnum = DormCode.valueOf(dormCode.toUpperCase());
        Room room = roomRepository.findByDorm_DormCodeAndNumber(dormCodeEnum, number)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with dorm code: " + dormCode + " and number: " + number));
        changeOccupancy(room.getId(), count);
    }
    
    public void freeByCode(String dormCode, String number, Integer count) {
        DormCode dormCodeEnum = DormCode.valueOf(dormCode.toUpperCase());
        Room room = roomRepository.findByDorm_DormCodeAndNumber(dormCodeEnum, number)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with dorm code: " + dormCode + " and number: " + number));
        changeOccupancy(room.getId(), -count);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> generateRoomsAudit() {
        Map<String, Object> audit = new HashMap<>();
        
        // Get all rooms and dorms for analysis
        List<Room> allRooms = roomRepository.findAll();
        List<Dorm> allDorms = dormRepository.findAll();
        
        // Total rooms count
        audit.put("totalRooms", allRooms.size());
        
        // Distribution by dorm
        Map<String, Object> dormDistribution = new HashMap<>();
        for (Dorm dorm : allDorms) {
            long roomCount = allRooms.stream().filter(r -> r.getDorm().getId().equals(dorm.getId())).count();
            dormDistribution.put(dorm.getDormCode().name(), roomCount);
        }
        audit.put("dormDistribution", dormDistribution);
        
        // Capacity distribution (2 vs 4)
        Map<String, Object> capacityDistribution = new HashMap<>();
        long capacity2Rooms = allRooms.stream().filter(r -> r.getCapacity() == 2).count();
        long capacity4Rooms = allRooms.stream().filter(r -> r.getCapacity() == 4).count();
        long otherCapacityRooms = allRooms.stream().filter(r -> r.getCapacity() != 2 && r.getCapacity() != 4).count();
        capacityDistribution.put("capacity2", capacity2Rooms);
        capacityDistribution.put("capacity4", capacity4Rooms);
        capacityDistribution.put("other", otherCapacityRooms);
        audit.put("capacityDistribution", capacityDistribution);
        
        // Rooms without names (name is null or blank) - using number field since no name field exists
        long unnamedRooms = allRooms.stream()
                .filter(r -> r.getNumber() == null || r.getNumber().trim().isEmpty())
                .count();
        audit.put("unnamedRooms", unnamedRooms);
        
        // Invalid gender policy count (not M/F)
        long invalidGenderPolicy = allRooms.stream()
                .filter(r -> r.getGenderPolicy() == null || 
                           (r.getGenderPolicy() != GenderPolicy.MALE && r.getGenderPolicy() != GenderPolicy.FEMALE))
                .count();
        audit.put("invalidGenderPolicy", invalidGenderPolicy);
        
        // Occupancy inconsistencies
        Map<String, Object> occupancyIssues = new HashMap<>();
        
        // Rooms marked occupied but no actual room assignments
        List<Room> occupiedWithoutAssignments = allRooms.stream()
                .filter(r -> r.getBedsOccupied() > 0)
                .filter(r -> {
                    // Check if room has active assignments - simplified check for now
                    return false; // TODO: implement proper room assignment check
                })
                .toList();
        occupancyIssues.put("occupiedWithoutAssignments", occupiedWithoutAssignments.size());
        
        // Rooms with assignments but marked as vacant
        List<Room> assignedButVacant = allRooms.stream()
                .filter(r -> r.getBedsOccupied() == 0)
                .filter(r -> {
                    // Check if room has active assignments - simplified check for now
                    return false; // TODO: implement proper room assignment check
                })
                .toList();
        occupancyIssues.put("assignedButVacant", assignedButVacant.size());
        
        audit.put("occupancyInconsistencies", occupancyIssues);
        
        // Index suggestions
        List<String> indexSuggestions = new ArrayList<>();
        indexSuggestions.add("idx(dorm_id, capacity) - for room filtering by dorm and size");
        indexSuggestions.add("idx(gender_policy) - for gender-based room searches");  
        indexSuggestions.add("idx(beds_occupied, capacity) - for availability queries");
        audit.put("recommendedIndexes", indexSuggestions);
        
        // Auto-naming preview (first 10 rooms without names) - using number since no name field
        List<Map<String, Object>> autoNamingPreview = allRooms.stream()
                .filter(r -> r.getNumber() == null || r.getNumber().trim().isEmpty())
                .limit(10)
                .map(r -> {
                    Map<String, Object> preview = new HashMap<>();
                    preview.put("roomId", r.getId());
                    preview.put("currentNumber", r.getNumber());
                    preview.put("suggestedName", generateRoomName(r));
                    return preview;
                })
                .toList();
        audit.put("autoNamingPreview", autoNamingPreview);
        
        return audit;
    }
    
    private String generateRoomName(Room room) {
        // Generate room name using pattern: {DormCode}-{Floor}-{Number}
        String dormCode = room.getDorm().getDormCode().name();
        Integer floor = room.getFloor() != null ? room.getFloor() : 0;
        String number = room.getNumber();
        return dormCode + "-" + floor + "-" + number;
    }
}
