package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    /**
     * Find messages between two users in a specific room
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE m.room.id = :roomId 
        AND ((m.sender.id = :userId1 AND m.receiver.id = :userId2) 
             OR (m.sender.id = :userId2 AND m.receiver.id = :userId1))
        ORDER BY m.sentAt ASC
        """)
    List<Message> findConversationBetweenUsers(@Param("userId1") Long userId1, 
                                              @Param("userId2") Long userId2,
                                              @Param("roomId") Long roomId);

    /**
     * Find paginated messages between two users in a specific room
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE m.room.id = :roomId 
        AND ((m.sender.id = :userId1 AND m.receiver.id = :userId2) 
             OR (m.sender.id = :userId2 AND m.receiver.id = :userId1))
        ORDER BY m.sentAt DESC
        """)
    Page<Message> findConversationBetweenUsers(@Param("userId1") Long userId1, 
                                              @Param("userId2") Long userId2,
                                              @Param("roomId") Long roomId,
                                              Pageable pageable);

    /**
     * Find all messages in a room (group chat)
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE m.room.id = :roomId 
        ORDER BY m.sentAt ASC
        """)
    List<Message> findAllByRoomId(@Param("roomId") Long roomId);

    /**
     * Find paginated messages in a room
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE m.room.id = :roomId 
        ORDER BY m.sentAt DESC
        """)
    Page<Message> findAllByRoomId(@Param("roomId") Long roomId, Pageable pageable);

    /**
     * Find unread messages for a user in a specific room
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE m.room.id = :roomId 
        AND m.receiver.id = :userId 
        AND m.isRead = false
        ORDER BY m.sentAt ASC
        """)
    List<Message> findUnreadMessagesForUser(@Param("userId") Long userId, @Param("roomId") Long roomId);

    /**
     * Count unread messages for a user in a specific room
     */
    @Query("""
        SELECT COUNT(m) FROM Message m 
        WHERE m.room.id = :roomId 
        AND m.receiver.id = :userId 
        AND m.isRead = false
        """)
    Long countUnreadMessagesForUser(@Param("userId") Long userId, @Param("roomId") Long roomId);

    /**
     * Find recent messages for a user in all their rooms
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE m.room.id IN (
            SELECT ra.room.id FROM RoomAssignment ra 
            WHERE ra.student.id = :userId 
            AND ra.toDate IS NULL
        )
        AND m.sentAt >= :since
        ORDER BY m.sentAt DESC
        """)
    List<Message> findRecentMessagesForUser(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    /**
     * Mark messages as read
     */
    @Query("""
        UPDATE Message m 
        SET m.isRead = true 
        WHERE m.receiver.id = :userId 
        AND m.room.id = :roomId 
        AND m.isRead = false
        """)
    void markMessagesAsRead(@Param("userId") Long userId, @Param("roomId") Long roomId);

    /**
     * Find latest message between two users
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE m.room.id = :roomId 
        AND ((m.sender.id = :userId1 AND m.receiver.id = :userId2) 
             OR (m.sender.id = :userId2 AND m.receiver.id = :userId1))
        ORDER BY m.sentAt DESC
        LIMIT 1
        """)
    Message findLatestMessageBetweenUsers(@Param("userId1") Long userId1, 
                                         @Param("userId2") Long userId2,
                                         @Param("roomId") Long roomId);

    /**
     * Find direct messages between two users (no room context - for directory chats)
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE ((m.sender.id = :userId1 AND m.receiver.id = :userId2) 
               OR (m.sender.id = :userId2 AND m.receiver.id = :userId1))
        AND m.room IS NULL
        ORDER BY m.sentAt ASC
        """)
    List<Message> findDirectConversationBetweenUsers(@Param("userId1") Long userId1, 
                                                    @Param("userId2") Long userId2);

    /**
     * Find paginated direct messages between two users (no room context)
     */
    @Query("""
        SELECT m FROM Message m 
        WHERE ((m.sender.id = :userId1 AND m.receiver.id = :userId2) 
               OR (m.sender.id = :userId2 AND m.receiver.id = :userId1))
        AND m.room IS NULL
        ORDER BY m.sentAt DESC
        """)
    Page<Message> findDirectConversationBetweenUsers(@Param("userId1") Long userId1, 
                                                    @Param("userId2") Long userId2,
                                                    Pageable pageable);
}
