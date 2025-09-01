package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.RoomAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomAssignmentRepository extends JpaRepository<RoomAssignment, Long> {
    
    List<RoomAssignment> findByStudentId(Long studentId);
    
    List<RoomAssignment> findByRoomId(Long roomId);
    
    @Query("SELECT ra FROM RoomAssignment ra WHERE ra.student.id = :studentId AND (ra.toDate IS NULL OR ra.toDate > :currentDate)")
    List<RoomAssignment> findActiveByStudentId(@Param("studentId") Long studentId, @Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT ra FROM RoomAssignment ra WHERE ra.room.id = :roomId AND (ra.toDate IS NULL OR ra.toDate > :currentDate)")
    List<RoomAssignment> findActiveByRoomId(@Param("roomId") Long roomId, @Param("currentDate") LocalDate currentDate);
    
    @Lock(LockModeType.OPTIMISTIC)
    Optional<RoomAssignment> findWithLockById(Long id);
    
    @Query("SELECT COUNT(ra) FROM RoomAssignment ra WHERE ra.room.id = :roomId AND (ra.toDate IS NULL OR ra.toDate > :currentDate)")
    long countActiveByRoomId(@Param("roomId") Long roomId, @Param("currentDate") LocalDate currentDate);
    
    boolean existsByStudentIdAndFromDate(Long studentId, LocalDate fromDate);
    
    boolean existsByStudentIdAndToDateIsNull(Long studentId);
}
