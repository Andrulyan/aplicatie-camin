package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Room;
import com.proiect.camin_backend.model.RoomType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    boolean existsByDormIdAndNumberIgnoreCase(Long dormId, String number);
    
    // Basic filtering
    List<Room> findByDormId(Long dormId);
    
    List<Room> findByDormIdAndType(Long dormId, RoomType type);
    
    List<Room> findByDormIdAndFloor(Long dormId, Integer floor);
    
    List<Room> findByFloor(Integer floor);
    
    List<Room> findByType(RoomType type);
    
    List<Room> findByActive(Boolean active);
    
    // Paginated versions
    Page<Room> findByDormId(Long dormId, Pageable pageable);
    
    Page<Room> findByDormIdAndType(Long dormId, RoomType type, Pageable pageable);
    
    Page<Room> findByDormIdAndFloor(Long dormId, Integer floor, Pageable pageable);
    
    Page<Room> findByFloor(Integer floor, Pageable pageable);
    
    Page<Room> findByType(RoomType type, Pageable pageable);
    
    Page<Room> findByActive(Boolean active, Pageable pageable);
    
    // Available rooms filtering
    @Query("SELECT r FROM Room r WHERE r.bedsOccupied < r.capacity AND r.active = true")
    List<Room> findAvailableRooms();
    
    @Query("SELECT r FROM Room r WHERE r.bedsOccupied < r.capacity AND r.active = true")
    Page<Room> findAvailableRooms(Pageable pageable);
    
    // Complex filtering with multiple conditions
    @Query("SELECT r FROM Room r WHERE " +
           "(:dormId IS NULL OR r.dorm.id = :dormId) AND " +
           "(:type IS NULL OR r.type = :type) AND " +
           "(:floor IS NULL OR r.floor = :floor) AND " +
           "r.active = true AND " +
           "(:availableOnly = false OR r.bedsOccupied < r.capacity) AND " +
           "(:hasBathroom IS NULL OR r.hasBathroom = :hasBathroom) AND " +
           "(:hasKitchen IS NULL OR r.hasKitchen = :hasKitchen) AND " +
           "(:maxRent IS NULL OR r.monthlyRent <= :maxRent)")
    Page<Room> findByFilters(@Param("dormId") Long dormId,
                           @Param("type") RoomType type,
                           @Param("floor") Integer floor,
                           @Param("availableOnly") Boolean availableOnly,
                           @Param("hasBathroom") Boolean hasBathroom,
                           @Param("hasKitchen") Boolean hasKitchen,
                           @Param("maxRent") BigDecimal maxRent,
                           Pageable pageable);
    
    @Query("SELECT r FROM Room r WHERE " +
           "(:dormId IS NULL OR r.dorm.id = :dormId) AND " +
           "(:type IS NULL OR r.type = :type) AND " +
           "(:floor IS NULL OR r.floor = :floor) AND " +
           "r.active = true AND " +
           "(:availableOnly = false OR r.bedsOccupied < r.capacity) AND " +
           "(:hasBathroom IS NULL OR r.hasBathroom = :hasBathroom) AND " +
           "(:hasKitchen IS NULL OR r.hasKitchen = :hasKitchen) AND " +
           "(:maxRent IS NULL OR r.monthlyRent <= :maxRent)")
    List<Room> findByFilters(@Param("dormId") Long dormId,
                           @Param("type") RoomType type,
                           @Param("floor") Integer floor,
                           @Param("availableOnly") Boolean availableOnly,
                           @Param("hasBathroom") Boolean hasBathroom,
                           @Param("hasKitchen") Boolean hasKitchen,
                           @Param("maxRent") BigDecimal maxRent);
    
    // Pessimistic locking for occupancy changes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> lockById(@Param("id") Long id);
    
    // Price range queries
    @Query("SELECT r FROM Room r WHERE r.monthlyRent BETWEEN :minPrice AND :maxPrice")
    List<Room> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    @Query("SELECT r FROM Room r WHERE r.monthlyRent <= :maxPrice")
    List<Room> findByMaxPrice(@Param("maxPrice") BigDecimal maxPrice);
}
