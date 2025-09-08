package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.DormCode;
import com.proiect.camin_backend.model.Room;
import com.proiect.camin_backend.model.RoomType;
import com.proiect.camin_backend.model.GenderPolicy;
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
    
    // Noi metode pentru gender_policy
    List<Room> findByGenderPolicy(GenderPolicy genderPolicy);
    
    List<Room> findByDormIdAndGenderPolicy(Long dormId, GenderPolicy genderPolicy);
    
    // Paginated versions
    Page<Room> findByDormId(Long dormId, Pageable pageable);
    
    Page<Room> findByDormIdAndType(Long dormId, RoomType type, Pageable pageable);
    
    Page<Room> findByDormIdAndFloor(Long dormId, Integer floor, Pageable pageable);
    
    Page<Room> findByFloor(Integer floor, Pageable pageable);
    
    Page<Room> findByType(RoomType type, Pageable pageable);
    
    Page<Room> findByActive(Boolean active, Pageable pageable);
    
    Page<Room> findByGenderPolicy(GenderPolicy genderPolicy, Pageable pageable);
    
    Page<Room> findByDormIdAndGenderPolicy(Long dormId, GenderPolicy genderPolicy, Pageable pageable);
    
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
           "(:genderPolicy IS NULL OR r.genderPolicy = :genderPolicy) AND " +
           "r.active = true AND " +
           "(:availableOnly = false OR r.bedsOccupied < r.capacity) AND " +
           "(:hasBathroom IS NULL OR r.hasBathroom = :hasBathroom) AND " +
           "(:hasKitchen IS NULL OR r.hasKitchen = :hasKitchen) AND " +
           "(:maxRent IS NULL OR r.monthlyRent <= :maxRent)")
    Page<Room> findByFilters(@Param("dormId") Long dormId,
                           @Param("type") RoomType type,
                           @Param("floor") Integer floor,
                           @Param("genderPolicy") GenderPolicy genderPolicy,
                           @Param("availableOnly") Boolean availableOnly,
                           @Param("hasBathroom") Boolean hasBathroom,
                           @Param("hasKitchen") Boolean hasKitchen,
                           @Param("maxRent") BigDecimal maxRent,
                           Pageable pageable);
    
    @Query("SELECT r FROM Room r WHERE " +
           "(:dormId IS NULL OR r.dorm.id = :dormId) AND " +
           "(:type IS NULL OR r.type = :type) AND " +
           "(:floor IS NULL OR r.floor = :floor) AND " +
           "(:genderPolicy IS NULL OR r.genderPolicy = :genderPolicy) AND " +
           "r.active = true AND " +
           "(:availableOnly = false OR r.bedsOccupied < r.capacity) AND " +
           "(:hasBathroom IS NULL OR r.hasBathroom = :hasBathroom) AND " +
           "(:hasKitchen IS NULL OR r.hasKitchen = :hasKitchen) AND " +
           "(:maxRent IS NULL OR r.monthlyRent <= :maxRent)")
    List<Room> findByFilters(@Param("dormId") Long dormId,
                           @Param("type") RoomType type,
                           @Param("floor") Integer floor,
                           @Param("genderPolicy") GenderPolicy genderPolicy,
                           @Param("availableOnly") Boolean availableOnly,
                           @Param("hasBathroom") Boolean hasBathroom,
                           @Param("hasKitchen") Boolean hasKitchen,
                           @Param("maxRent") BigDecimal maxRent);
    
    // Pessimistic locking for occupancy changes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> lockById(@Param("id") Long id);
    
    // Find by dorm code and room number
    Optional<Room> findByDorm_DormCodeAndNumber(DormCode dormCode, String number);
    
    // Find rooms by dorm code
    Page<Room> findByDorm_DormCode(DormCode dormCode, Pageable pageable);
    
    List<Room> findByDorm_DormCode(DormCode dormCode);
    
    // Price range queries
    @Query("SELECT r FROM Room r WHERE r.monthlyRent BETWEEN :minPrice AND :maxPrice")
    List<Room> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    @Query("SELECT r FROM Room r WHERE r.monthlyRent <= :maxPrice")
    List<Room> findByMaxPrice(@Param("maxPrice") BigDecimal maxPrice);
    
    // Find available rooms by dorm and gender policy for AI assignment
    @Query("SELECT r FROM Room r WHERE r.dorm.id = :dormId AND " +
           "r.genderPolicy = :genderPolicy AND " +
           "r.active = true AND " +
           "r.bedsOccupied < r.capacity " +
           "ORDER BY r.floor ASC, r.number ASC")
    List<Room> findAvailableByDormAndGender(@Param("dormId") Long dormId, @Param("genderPolicy") GenderPolicy genderPolicy);
    
    // Find all available rooms by gender policy for AI assignment (all dorms)
    @Query("SELECT r FROM Room r WHERE " +
           "r.genderPolicy = :genderPolicy AND " +
           "r.active = true AND " +
           "r.bedsOccupied < r.capacity " +
           "ORDER BY r.dorm.name ASC, r.floor ASC, r.number ASC")
    List<Room> findAllAvailableByGender(@Param("genderPolicy") GenderPolicy genderPolicy);
    
    // Find available rooms by specific dorm (all genders)
    @Query("SELECT r FROM Room r WHERE r.dorm.id = :dormId AND " +
           "r.active = true AND " +
           "r.bedsOccupied < r.capacity " +
           "ORDER BY r.floor ASC, r.number ASC")
    List<Room> findAvailableByDorm(@Param("dormId") Long dormId);
    
    // Find all available rooms from all dorms and all genders
    @Query("SELECT r FROM Room r WHERE " +
           "r.active = true AND " +
           "r.bedsOccupied < r.capacity " +
           "ORDER BY r.dorm.name ASC, r.floor ASC, r.number ASC")
    List<Room> findAllAvailable();
    
    // Find available rooms by dorm code (string) and gender policy  
    @Query("SELECT r FROM Room r WHERE r.dorm.name = :dormCode AND " +
           "r.genderPolicy = :genderPolicy AND " +
           "r.active = true AND " +
           "r.bedsOccupied < r.capacity " +
           "ORDER BY r.floor ASC, r.number ASC")
    List<Room> findAvailableRoomsByDormCodeAndGenderPolicy(@Param("dormCode") String dormCode, 
                                                           @Param("genderPolicy") GenderPolicy genderPolicy);
    
    // Dashboard aggregations
    @Query("SELECT COALESCE(SUM(r.capacity), 0) FROM Room r WHERE r.active = true")
    long sumTotalCapacity();
    
    @Query("SELECT COALESCE(SUM(r.bedsOccupied), 0) FROM Room r WHERE r.active = true")
    long sumOccupiedBeds();
}
