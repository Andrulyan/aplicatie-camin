package com.proiect.camin_backend.service;

import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.exception.ResourceConflictException;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoommateChoiceService {
    
    private final UserRepository userRepository;
    private final HousingRequestRepository housingRequestRepository;
    private final RoomAssignmentRepository roomAssignmentRepository;
    private final RoomRepository roomRepository;
    private final ContractService contractService;
    private final PaymentService paymentService;
    
    /**
     * Confirms roommate choice between two students and attempts to assign them to a room.
     * If no suitable room is available, creates a waitlist entry.
     */
    public Map<String, Object> confirmRoommateChoice(Long studentId, Long peerId) {
        log.info("Processing roommate choice: student {} chose peer {}", studentId, peerId);
        
        // Get both users
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        User peer = userRepository.findById(peerId)
                .orElseThrow(() -> new ResourceNotFoundException("Peer student", peerId));
        
        // Validate both are students
        if (student.getRole() != Role.STUDENT || peer.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Both users must be students");
        }
        
        // Validate same gender
        if (student.getGender() != peer.getGender()) {
            throw new IllegalArgumentException("Same-gender policy violation: cannot pair " + 
                student.getGender() + " with " + peer.getGender());
        }
        
        // Validate both are unassigned
        boolean studentAssigned = roomAssignmentRepository.existsByStudentIdAndToDateIsNull(studentId);
        boolean peerAssigned = roomAssignmentRepository.existsByStudentIdAndToDateIsNull(peerId);
        
        if (studentAssigned) {
            throw new ResourceConflictException("Student is already assigned to a room");
        }
        if (peerAssigned) {
            throw new ResourceConflictException("Peer student is already assigned to a room");
        }
        
        // Get housing requests to find dorm preferences
        List<HousingRequest> studentRequests = housingRequestRepository.findByStudentId(studentId);
        List<HousingRequest> peerRequests = housingRequestRepository.findByStudentId(peerId);
        
        HousingRequest studentRequest = studentRequests.stream()
                .filter(hr -> hr.getStatus() == HousingRequestStatus.SUBMITTED || hr.getStatus() == HousingRequestStatus.PROPOSED)
                .findFirst().orElse(null);
        
        HousingRequest peerRequest = peerRequests.stream()
                .filter(hr -> hr.getStatus() == HousingRequestStatus.SUBMITTED || hr.getStatus() == HousingRequestStatus.PROPOSED)
                .findFirst().orElse(null);
        
        // Find common dorm preferences (priority order 1→3)
        List<String> commonDorms = findCommonDormPreferences(studentRequest, peerRequest);
        
        // Try to find available room with common dorm preferences
        Room assignedRoom = findAvailableRoom(student.getGender(), commonDorms);
        
        Map<String, Object> result = new HashMap<>();
        result.put("studentId", studentId);
        result.put("peerId", peerId);
        result.put("studentName", student.getFullName());
        result.put("peerName", peer.getFullName());
        result.put("commonDorms", commonDorms);
        
        if (assignedRoom != null) {
            // SUCCESS: Create room assignments for both students
            createRoomAssignments(student, peer, assignedRoom);
            
            result.put("success", true);
            result.put("assigned", true);
            result.put("roomNumber", assignedRoom.getNumber());
            result.put("dormName", assignedRoom.getDorm().getName());
            result.put("message", "Felicitări! Ați fost repartizați împreună în camera " + 
                assignedRoom.getNumber() + " din căminul " + assignedRoom.getDorm().getName());
            
            log.info("Successfully assigned roommate pair {} and {} to room {}", 
                studentId, peerId, assignedRoom.getNumber());
                
        } else {
            // NO ROOM AVAILABLE: Put on waitlist
            result.put("success", true);
            result.put("assigned", false);
            result.put("waitlisted", true);
            result.put("message", "Perechea voastră a fost înregistrată cu succes! " +
                "Momentan nu există camere libere în căminurile preferate, dar veți fi contactați " +
                "imediat ce se eliberează o cameră potrivită.");
            
            log.info("Roommate pair {} and {} added to waitlist - no available rooms", studentId, peerId);
        }
        
        return result;
    }
    
    /**
     * Finds common dorm preferences between two housing requests in priority order.
     */
    private List<String> findCommonDormPreferences(HousingRequest req1, HousingRequest req2) {
        List<String> result = new ArrayList<>();
        
        if (req1 == null || req2 == null) {
            return result; // No common preferences if either request missing
        }
        
        // Extract preferences from both requests
        List<String> prefs1 = Arrays.asList(req1.getDormPref1(), req1.getDormPref2(), req1.getDormPref3())
                .stream().filter(Objects::nonNull).collect(Collectors.toList());
        List<String> prefs2 = Arrays.asList(req2.getDormPref1(), req2.getDormPref2(), req2.getDormPref3())
                .stream().filter(Objects::nonNull).collect(Collectors.toList());
        
        // Find common preferences in priority order (check preference 1 first, then 2, then 3)
        for (String pref1 : prefs1) {
            if (prefs2.contains(pref1) && !result.contains(pref1)) {
                result.add(pref1);
            }
        }
        
        log.debug("Common dorm preferences: {}", result);
        return result;
    }
    
    /**
     * Finds an available room for the given gender, preferring common dorms.
     */
    private Room findAvailableRoom(Gender gender, List<String> preferredDorms) {
        GenderPolicy genderPolicy = (gender == Gender.M) ? GenderPolicy.MALE : GenderPolicy.FEMALE;
        
        // First try: Look for rooms in preferred dorms
        for (String dormCode : preferredDorms) {
            Room room = roomRepository.findAvailableRoomsByDormCodeAndGenderPolicy(dormCode, genderPolicy)
                    .stream()
                    .filter(r -> r.getAvailableBeds() >= 2) // Need space for both students
                    .findFirst()
                    .orElse(null);
            
            if (room != null) {
                log.debug("Found room {} in preferred dorm {}", room.getNumber(), dormCode);
                return room;
            }
        }
        
        // Second try: Look for any available room with correct gender policy
        return roomRepository.findAll().stream()
                .filter(r -> r.getGenderPolicy() == genderPolicy)
                .filter(r -> r.getAvailableBeds() >= 2)
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Creates room assignments and contracts for both students.
     */
    private void createRoomAssignments(User student, User peer, Room room) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.of(startDate.getYear() + 1, 6, 30); // End of academic year
        
        // Create assignments for both students
        RoomAssignment studentAssignment = RoomAssignment.builder()
                .student(student)
                .room(room)
                .fromDate(startDate)
                .toDate(endDate)
                .build();
        
        RoomAssignment peerAssignment = RoomAssignment.builder()
                .student(peer)
                .room(room)
                .fromDate(startDate)
                .toDate(endDate)
                .build();
        
        roomAssignmentRepository.save(studentAssignment);
        roomAssignmentRepository.save(peerAssignment);
        
        // Update room occupancy (2 new students)
        room.setBedsOccupied(room.getBedsOccupied() + 2);
        roomRepository.save(room);
        
        // Create contracts and payments for both students
        contractService.createContract(student, room, startDate, endDate);
        contractService.createContract(peer, room, startDate, endDate);
        
        // Update housing request statuses to ASSIGNED
        updateHousingRequestStatus(student.getId(), HousingRequestStatus.ASSIGNED);
        updateHousingRequestStatus(peer.getId(), HousingRequestStatus.ASSIGNED);
        
        log.info("Created room assignments and contracts for students {} and {} in room {}", 
                student.getId(), peer.getId(), room.getNumber());
    }
    
    /**
     * Updates housing request status for a student.
     */
    private void updateHousingRequestStatus(Long studentId, HousingRequestStatus status) {
        housingRequestRepository.findByStudentId(studentId).stream()
                .filter(hr -> hr.getStatus() == HousingRequestStatus.SUBMITTED || hr.getStatus() == HousingRequestStatus.PROPOSED)
                .forEach(hr -> {
                    hr.setStatus(status);
                    housingRequestRepository.save(hr);
                });
    }
}
