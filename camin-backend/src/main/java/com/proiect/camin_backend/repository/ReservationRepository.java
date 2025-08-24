package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Reservation;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByUser(User user);
    
    List<Reservation> findByRoom(Room room);
    
    List<Reservation> findByStatus(String status);
    
    List<Reservation> findByUserAndStatus(User user, String status);
    
    @Query("SELECT r FROM Reservation r WHERE r.room.id = :roomId AND r.status = 'APPROVED' AND " +
           "((r.startDate <= :endDate AND r.endDate >= :startDate) OR " +
           "(r.startDate <= :startDate AND r.endDate >= :startDate) OR " +
           "(r.startDate <= :endDate AND r.endDate >= :endDate))")
    List<Reservation> findConflictingReservations(@Param("roomId") Long roomId, 
                                                  @Param("startDate") LocalDate startDate, 
                                                  @Param("endDate") LocalDate endDate);
    
    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId AND r.status = 'APPROVED' AND " +
           "r.startDate <= CURRENT_DATE AND (r.endDate IS NULL OR r.endDate >= CURRENT_DATE)")
    Optional<Reservation> findCurrentActiveReservation(@Param("userId") Long userId);
    
    List<Reservation> findByStartDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.room.id = :roomId AND r.status = 'APPROVED'")
    Long countActiveReservationsByRoom(@Param("roomId") Long roomId);
}
