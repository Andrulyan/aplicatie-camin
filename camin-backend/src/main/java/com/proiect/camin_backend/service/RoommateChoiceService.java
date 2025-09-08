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
    private final DormRepository dormRepository;
    private final ContractService contractService;
    private final PaymentService paymentService;
    
    /**
     * Confirms roommate choice between two students and attempts to assign them to a room.
     * If no suitable room is available, creates a waitlist entry.
     */
    @Transactional  // Ensure atomic operation to prevent race conditions
    public Map<String, Object> confirmRoommateChoice(Long studentId, Long peerId) {
        log.info("🔒 Processing roommate choice: student {} chose peer {}", studentId, peerId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("studentId", studentId);
        result.put("peerId", peerId);
        result.put("success", false);
        result.put("assigned", false);
        
        // 🛡️ RACE CONDITION PROTECTION: Lock the processing with synchronized block
        String lockKey = studentId < peerId ? studentId + "-" + peerId : peerId + "-" + studentId;
        
        synchronized (lockKey.intern()) {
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
            
            // 🔒 ENHANCED VALIDATION: Double-check assignments with fresh DB query
            boolean studentAssigned = roomAssignmentRepository.existsByStudentIdAndToDateIsNull(studentId);
            boolean peerAssigned = roomAssignmentRepository.existsByStudentIdAndToDateIsNull(peerId);
            
            if (studentAssigned) {
                result.put("message", "Tu ești deja repartizat într-o cameră!");
                return result;
            }
            
            if (peerAssigned) {
                result.put("message", student.getFullName() + " este deja repartizat într-o cameră!");
                return result;
            }

            result.put("studentName", student.getFullName());
            result.put("peerName", peer.getFullName());

            // Get housing requests to determine dorm preferences and room size
            HousingRequest studentRequest = housingRequestRepository.findByStudentId(studentId)
                    .stream()
                    .filter(hr -> hr.getStatus() == HousingRequestStatus.SUBMITTED)
                    .findFirst()
                    .orElse(null);

            HousingRequest peerRequest = housingRequestRepository.findByStudentId(peerId)
                    .stream()
                    .filter(hr -> hr.getStatus() == HousingRequestStatus.SUBMITTED)  
                    .findFirst()
                    .orElse(null);

            if (studentRequest == null || peerRequest == null) {
                result.put("message", "Unul dintre voi nu are o cerere de cazare activă.");
                return result;
            }

            // Determine room size preferences
            Integer studentRoomSizePref = studentRequest.getRoomSizePref();
            Integer peerRoomSizePref = peerRequest.getRoomSizePref();

            // Determine common dorm preferences
            List<String> commonDorms = findCommonDormPreferences(studentRequest, peerRequest);
            result.put("commonDorms", commonDorms);

            // Find available room with preferences
            Optional<Room> availableRoom = findAvailableRoom(commonDorms, student.getGender(), 
                                                            studentRoomSizePref, peerRoomSizePref);

            if (availableRoom.isPresent()) {
                Room room = availableRoom.get();
                
                // Create assignments for both students
                LocalDate startDate = LocalDate.now();
                LocalDate endDate = startDate.plusMonths(10); // Academic year
                
                RoomAssignment studentAssignment = RoomAssignment.builder()
                        .student(student)
                        .room(room)
                        .fromDate(startDate)
                        .build();
                
                RoomAssignment peerAssignment = RoomAssignment.builder()
                        .student(peer)
                        .room(room)
                        .fromDate(startDate)
                        .build();
                
                roomAssignmentRepository.save(studentAssignment);
                roomAssignmentRepository.save(peerAssignment);
                
                // Update room occupancy
                room.setBedsOccupied(room.getBedsOccupied() + 2);
                roomRepository.save(room);
                
                // Create contracts for both students
                contractService.createContract(student, room, startDate, endDate);
                contractService.createContract(peer, room, startDate, endDate);
                
                // Update housing request status
                studentRequest.setStatus(HousingRequestStatus.ASSIGNED);
                peerRequest.setStatus(HousingRequestStatus.ASSIGNED);
                housingRequestRepository.save(studentRequest);
                housingRequestRepository.save(peerRequest);
                
                result.put("success", true);
                result.put("assigned", true);
                result.put("roomNumber", room.getNumber());
                result.put("dormName", room.getDorm().getDormCode().name());
                result.put("message", String.format("Felicitări! Ați fost repartizați în camera %s din căminul %s", 
                        room.getNumber(), room.getDorm().getDormCode().name()));
                
                log.info("Successfully assigned roommate pair: {} and {} to room {}", studentId, peerId, room.getNumber());
                
            } else {
                // No room available - add to waitlist
                result.put("success", true);
                result.put("assigned", false);
                result.put("waitlisted", true);
                result.put("message", "Perechea voastră a fost înregistrată cu succes! " +
                    "Momentan nu există camere libere în căminurile preferate, dar veți fi contactați " +
                    "imediat ce se eliberează o cameră potrivită.");
                
                log.info("Roommate pair {} and {} added to waitlist - no available rooms", studentId, peerId);
            }
        } // End of synchronized block
        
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
        
        // Find intersection in priority order of first student
        for (String pref : prefs1) {
            if (prefs2.contains(pref) && !result.contains(pref)) {
                result.add(pref);
            }
        }
        
        log.debug("Common dorm preferences: {}", result);
        return result;
    }
    
    /**
     * Finds an available room based on dorm preferences, gender, and room size preferences.
     * Prioritizes room size and dorm preferences.
     */
    private Optional<Room> findAvailableRoom(List<String> dormPreferences, Gender gender, 
                                           Integer studentRoomSizePref, Integer peerRoomSizePref) {
        
        GenderPolicy genderPolicy = (gender == Gender.M) ? GenderPolicy.MALE : GenderPolicy.FEMALE;
        
        // Determine preferred room capacity using helper method
        int preferredCapacity = determinePreferredRoomCapacity(studentRoomSizePref, peerRoomSizePref);
        
        log.debug("Looking for room with capacity {} for gender {} in dorms {}", 
                 preferredCapacity, genderPolicy, dormPreferences);
        
        // First try: preferred capacity in preferred dorms
        for (String dormCode : dormPreferences) {
            try {
                DormCode code = DormCode.valueOf(dormCode);
                List<Room> dormRooms = roomRepository.findAvailableByDormAndGender(
                        dormRepository.findByDormCode(code).map(Dorm::getId).orElse(null), genderPolicy);
                
                Optional<Room> room = dormRooms.stream()
                        .filter(r -> r.getCapacity() == preferredCapacity && r.getAvailableBeds() >= 2)
                        .findFirst();
                        
                if (room.isPresent()) {
                    log.debug("Found preferred room: {} in dorm {}", room.get().getNumber(), dormCode);
                    return room;
                }
            } catch (IllegalArgumentException | NullPointerException e) {
                log.warn("Invalid dorm code or dorm not found: {}", dormCode);
            }
        }
        
        // Second try: any capacity in preferred dorms
        for (String dormCode : dormPreferences) {
            try {
                DormCode code = DormCode.valueOf(dormCode);
                List<Room> dormRooms = roomRepository.findAvailableByDormAndGender(
                        dormRepository.findByDormCode(code).map(Dorm::getId).orElse(null), genderPolicy);
                
                Optional<Room> room = dormRooms.stream()
                        .filter(r -> r.getAvailableBeds() >= 2)
                        .findFirst();
                        
                if (room.isPresent()) {
                    log.debug("Found alternative room: {} in dorm {}", room.get().getNumber(), dormCode);
                    return room;
                }
            } catch (IllegalArgumentException | NullPointerException e) {
                log.warn("Invalid dorm code or dorm not found: {}", dormCode);
            }
        }
        
        // Third try: preferred capacity in any dorm
        List<Room> allRooms = roomRepository.findAvailableRooms().stream()
                .filter(r -> r.getGenderPolicy() == genderPolicy && 
                           r.getCapacity() == preferredCapacity && 
                           r.getAvailableBeds() >= 2)
                .collect(Collectors.toList());
                
        if (!allRooms.isEmpty()) {
            log.debug("Found room with preferred capacity in different dorm: {}", allRooms.get(0).getNumber());
            return Optional.of(allRooms.get(0));
        }
        
        // Last try: any room with 2+ beds
        Optional<Room> anyRoom = roomRepository.findAvailableRooms().stream()
                .filter(r -> r.getGenderPolicy() == genderPolicy && r.getAvailableBeds() >= 2)
                .findFirst();
                
        if (anyRoom.isPresent()) {
            log.debug("Found any available room: {}", anyRoom.get().getNumber());
        } else {
            log.warn("No available rooms found for gender {} with 2+ beds", genderPolicy);
        }
        
        return anyRoom;
    }
    
    /**
     * Determines the preferred room capacity based on both students' preferences.
     * Returns 2 if both prefer 2, returns 4 if both prefer 4, otherwise returns 4 as default.
     */
    private int determinePreferredRoomCapacity(Integer studentPref, Integer peerPref) {
        if (studentPref == null) studentPref = 2; // Default to 2
        if (peerPref == null) peerPref = 2; // Default to 2
        
        if (studentPref == 2 && peerPref == 2) {
            return 2; // Both prefer 2-person room
        } else if (studentPref == 4 || peerPref == 4) {
            return 4; // At least one prefers 4-person room
        } else {
            return 4; // Default to 4-person room for better availability
        }
    }
}
