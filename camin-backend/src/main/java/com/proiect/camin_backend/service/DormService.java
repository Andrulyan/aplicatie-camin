package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.*;
import com.proiect.camin_backend.exception.ResourceConflictException;
import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.Dorm;
import com.proiect.camin_backend.model.DormCode;
import com.proiect.camin_backend.repository.DormRepository;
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
public class DormService {
    
    private final DormRepository dormRepository;
    
    // READ operations
    @Transactional(readOnly = true)
    public List<DormDto> findAll() {
        return dormRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<DormDto> findAll(Pageable pageable) {
        return dormRepository.findAll(pageable)
                .map(this::mapToDto);
    }
    
    @Transactional(readOnly = true)
    public List<DormDto> findByFilters(Boolean active) {
        List<Dorm> dorms;
        
        if (active != null) {
            dorms = dormRepository.findByActive(active);
        } else {
            dorms = dormRepository.findAll();
        }
        
        return dorms.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<DormDto> findByFilters(Boolean active, Pageable pageable) {
        Page<Dorm> dorms;
        
        if (active != null) {
            dorms = dormRepository.findByActive(active, pageable);
        } else {
            dorms = dormRepository.findAll(pageable);
        }
        
        return dorms.map(this::mapToDto);
    }
    
    @Transactional(readOnly = true)
    public DormDto findById(Long id) {
        Dorm dorm = dormRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dorm", id));
        return mapToDto(dorm);
    }
    
    // CREATE operation
    public DormDto create(DormCreateRequest request) {
        // Check if name already exists
        if (dormRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ResourceConflictException("Dorm with name '" + request.getName() + "' already exists");
        }
        
        // Check if dorm code already exists
        try {
            DormCode dormCode = DormCode.valueOf(request.getDormCode().toUpperCase());
            if (dormRepository.findByDormCode(dormCode).isPresent()) {
                throw new ResourceConflictException("Dorm with code '" + request.getDormCode() + "' already exists");
            }
        } catch (IllegalArgumentException e) {
            throw new ResourceConflictException("Invalid dorm code: " + request.getDormCode());
        }
        
        Dorm dorm = Dorm.builder()
                .name(request.getName())
                .dormCode(DormCode.valueOf(request.getDormCode().toUpperCase()))
                .address(request.getAddress() != null ? request.getAddress() : "Splaiul Independentei 290, Regie, Sector 6, Bucuresti")
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .roomsCount(request.getRoomsCount())
                .planLink(request.getPlanLink())
                .hasSharedKitchen(request.getHasSharedKitchen() != null ? request.getHasSharedKitchen() : false)
                .active(request.getActive() != null ? request.getActive() : true)
                .totalRooms(0)
                .totalBeds(0)
                .bedsOccupied(0)
                .build();
        
        dorm = dormRepository.save(dorm);
        log.info("Created new dorm: {}", dorm.getName());
        
        return mapToDto(dorm);
    }
    
    // UPDATE operation
    public DormDto update(Long id, DormUpdateRequest request) {
        Dorm dorm = dormRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dorm", id));
        
        // Check name uniqueness if changing name
        if (request.getName() != null && !request.getName().equalsIgnoreCase(dorm.getName())) {
            if (dormRepository.existsByNameIgnoreCase(request.getName())) {
                throw new ResourceConflictException("Dorm with name '" + request.getName() + "' already exists");
            }
            dorm.setName(request.getName());
        }
        
        if (request.getDormCode() != null) {
            try {
                DormCode dormCode = DormCode.valueOf(request.getDormCode().toUpperCase());
                Optional<Dorm> existingDorm = dormRepository.findByDormCode(dormCode);
                if (existingDorm.isPresent() && !existingDorm.get().getId().equals(id)) {
                    throw new ResourceConflictException("Dorm with code '" + request.getDormCode() + "' already exists");
                }
                dorm.setDormCode(dormCode);
            } catch (IllegalArgumentException e) {
                throw new ResourceConflictException("Invalid dorm code: " + request.getDormCode());
            }
        }
        
        if (request.getAddress() != null) {
            dorm.setAddress(request.getAddress());
        }
        if (request.getLatitude() != null) {
            dorm.setLatitude(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            dorm.setLongitude(request.getLongitude());
        }
        if (request.getRoomsCount() != null) {
            dorm.setRoomsCount(request.getRoomsCount());
        }
        if (request.getPlanLink() != null) {
            dorm.setPlanLink(request.getPlanLink());
        }
        if (request.getHasSharedKitchen() != null) {
            dorm.setHasSharedKitchen(request.getHasSharedKitchen());
        }
        if (request.getActive() != null) {
            dorm.setActive(request.getActive());
            // If deactivating, recalculate aggregates
            if (!request.getActive()) {
                recalcAggregates(id);
            }
        }
        
        dorm = dormRepository.save(dorm);
        log.info("Updated dorm: {}", dorm.getName());
        
        return mapToDto(dorm);
    }
    
    // DELETE operation
    public void delete(Long id) {
        Dorm dorm = dormRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dorm", id));
        
        // Check if dorm has active room assignments (students)
        Long activeAssignments = dormRepository.countActiveAssignments(id);
        if (activeAssignments > 0) {
            throw new ResourceConflictException("Caminul are ocupanti; eliberati camerele inainte de stergere.");
        }
        
        // Check if dorm has active rooms
        Long activeRoomsCount = dormRepository.countActiveRooms(id);
        if (activeRoomsCount > 0) {
            throw new ResourceConflictException("Cannot delete dorm with active rooms. Found " + activeRoomsCount + " active rooms.");
        }
        
        dormRepository.delete(dorm);
        log.info("Deleted dorm: {}", dorm.getName());
    }
    
    // AGGREGATE RECALCULATION
    public void recalcAggregates(Long dormId) {
        Dorm dorm = dormRepository.findById(dormId)
                .orElseThrow(() -> new RuntimeException("Dorm not found with id: " + dormId));
        
        Long totalRooms = dormRepository.countActiveRooms(dormId);
        Long totalBeds = dormRepository.sumActiveBeds(dormId);
        Long bedsOccupied = dormRepository.sumActiveBedsOccupied(dormId);
        
        dorm.setTotalRooms(totalRooms.intValue());
        dorm.setTotalBeds(totalBeds.intValue());
        dorm.setBedsOccupied(bedsOccupied.intValue());
        
        dormRepository.save(dorm);
        log.debug("Recalculated aggregates for dorm {}: rooms={}, beds={}, occupied={}", 
                dorm.getName(), totalRooms, totalBeds, bedsOccupied);
    }
    
    // UTILITY METHODS
    @Transactional(readOnly = true)
    public Dorm findEntityById(Long id) {
        return dormRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dorm", id));
    }
    
    @Transactional(readOnly = true)
    public Dorm findEntityByName(String name) {
        return dormRepository.findByNameIgnoreCase(name)
                .orElse(null);
    }
    
    @Transactional(readOnly = true)
    public Dorm findEntityByCode(String code) {
        DormCode dormCode = DormCode.valueOf(code.toUpperCase());
        return dormRepository.findByDormCode(dormCode)
                .orElseThrow(() -> new ResourceNotFoundException("Dorm with code: " + code));
    }
    
    public Dorm save(Dorm dorm) {
        return dormRepository.save(dorm);
    }
    
    // MAPPING
    private DormDto mapToDto(Dorm dorm) {
        return DormDto.builder()
                .id(dorm.getId())
                .name(dorm.getName())
                .dormCode(dorm.getDormCode() != null ? dorm.getDormCode().name() : null)
                .address(dorm.getAddress())
                .latitude(dorm.getLatitude())
                .longitude(dorm.getLongitude())
                .roomsCount(dorm.getRoomsCount() != null ? dorm.getRoomsCount() : dorm.getTotalRooms())
                .planLink(dorm.getPlanLink())
                .hasSharedKitchen(dorm.getHasSharedKitchen())
                .active(dorm.getActive())
                .totalRooms(dorm.getTotalRooms())
                .totalBeds(dorm.getTotalBeds())
                .bedsOccupied(dorm.getBedsOccupied())
                .availableBeds(dorm.getAvailableBeds())
                .createdAt(dorm.getCreatedAt())
                .updatedAt(dorm.getUpdatedAt())
                .build();
    }
}
