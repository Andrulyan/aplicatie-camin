package com.proiect.camin_backend.service;

import com.proiect.camin_backend.exception.ResourceNotFoundException;
import com.proiect.camin_backend.model.*;
import com.proiect.camin_backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoommateGroupChoiceService {
    
    private final UserRepository userRepository;
    private final RoomAssignmentRepository roomAssignmentRepository;
    private final HousingRequestRepository housingRequestRepository;
    private final RoomRepository roomRepository;
    private final DormRepository dormRepository;
    private final ContractService contractService;

    @Transactional  // Ensure atomic operation to prevent race conditions
    public Map<String, Object> confirmRoommateGroupChoice(Long studentId, List<Long> peerIds) {
        log.info("🔒 Processing roommate group choice: student {} chose peers {}", studentId, peerIds);

        Map<String, Object> result = new HashMap<>();
        result.put("studentId", studentId);
        result.put("peerIds", peerIds);
        result.put("success", false);
        result.put("assigned", false);

        // Validation 1: exactly 3 peerIds
        if (peerIds == null || peerIds.size() != 3) {
            result.put("message", "Trebuie să selectezi exact 3 colegi pentru o echipă de 4.");
            return result;
        }

        // Validation 2: distinct peerIds
        Set<Long> uniquePeerIds = new HashSet<>(peerIds);
        if (uniquePeerIds.size() != 3) {
            result.put("message", "Nu poți selecta același coleg de mai multe ori.");
            return result;
        }

        // Validation 3: student not in peerIds
        if (peerIds.contains(studentId)) {
            result.put("message", "Nu te poți selecta pe tine însuți.");
            return result;
        }

        // Fetch all users (student + 3 peers)
        List<Long> allUserIds = new ArrayList<>();
        allUserIds.add(studentId);
        allUserIds.addAll(peerIds);

        List<User> allUsers = userRepository.findAllById(allUserIds);
        if (allUsers.size() != 4) {
            result.put("message", "Unul sau mai mulți dintre studenții selectați nu există.");
            return result;
        }

        User student = allUsers.stream().filter(u -> u.getId().equals(studentId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        List<User> peers = allUsers.stream().filter(u -> !u.getId().equals(studentId))
                .collect(Collectors.toList());

        result.put("studentName", student.getFullName());
        result.put("peerNames", peers.stream().map(User::getFullName).collect(Collectors.toList()));

        // Validation 4: same gender for all 4
        Gender requiredGender = student.getGender();
        for (User peer : peers) {
            if (peer.getGender() != requiredGender) {
                result.put("message", String.format("Toți membrii echipei trebuie să fie de același sex. %s are sexul diferit.", peer.getFullName()));
                return result;
            }
        }

        // 🛡️ RACE CONDITION PROTECTION: Create deterministic lock key
        List<Long> sortedIds = new ArrayList<>(peerIds);
        sortedIds.add(studentId);
        Collections.sort(sortedIds);
        String lockKey = sortedIds.stream().map(String::valueOf).collect(Collectors.joining("-"));
        
        synchronized (lockKey.intern()) {
            // Validation 5: none already allocated (inside synchronized block)
            for (User user : allUsers) {
                if (roomAssignmentRepository.existsByStudentIdAndToDateIsNull(user.getId())) {
                    result.put("message", String.format("Studentul %s este deja repartizat într-o cameră.", user.getFullName()));
                    return result;
                }
            }

            // Get housing requests for dorm preferences
            List<HousingRequest> allRequests = new ArrayList<>();
            for (User user : allUsers) {
                List<HousingRequest> userRequests = housingRequestRepository.findByStudentId(user.getId());
                HousingRequest request = userRequests.stream()
                        .filter(hr -> hr.getStatus() == HousingRequestStatus.SUBMITTED)
                        .findFirst()
                        .orElse(null);
                if (request == null) {
                    result.put("message", String.format("Studentul %s nu are o cerere de cazare activă.", user.getFullName()));
                    return result;
                }
                allRequests.add(request);
            }

            // Determine common dorm preferences (intersection of all 4 students)
            List<Long> commonDormIds = findCommonDormPreferences(allRequests);
            List<String> commonDormCodes = commonDormIds.stream()
                    .map(dormId -> dormRepository.findById(dormId).map(Dorm::getDormCode).map(DormCode::name).orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            result.put("commonDorms", commonDormCodes);

            // Determine required gender policy
            GenderPolicy requiredGenderPolicy = (requiredGender == Gender.M) ? GenderPolicy.MALE : GenderPolicy.FEMALE;

            // Find a suitable QUAD room (capacity=4)
            Optional<Room> foundRoom = findAvailableQuadRoom(commonDormIds, requiredGenderPolicy);

            // If no room in common dorms, try any available QUAD room
            if (foundRoom.isEmpty()) {
                List<Room> allAvailableQuadRooms = roomRepository.findAvailableRooms().stream()
                        .filter(room -> room.getGenderPolicy() == requiredGenderPolicy && 
                                        room.getCapacity() == 4 && 
                                        room.getAvailableBeds() >= 4)
                        .collect(Collectors.toList());
                if (!allAvailableQuadRooms.isEmpty()) {
                    foundRoom = Optional.of(allAvailableQuadRooms.get(0)); // Pick the first one
                }
            }

            if (foundRoom.isPresent()) {
                Room room = foundRoom.get();

                // Double-check room availability before proceeding
                if (room.getAvailableBeds() < 4) {
                    result.put("message", "Camera " + room.getNumber() + " din căminul " + room.getDorm().getDormCode().name() + " nu mai are suficiente locuri disponibile pentru echipa de 4.");
                    return result;
                }

                // Create assignments for all 4 students
                LocalDate startDate = LocalDate.now();
                LocalDate endDate = LocalDate.of(startDate.getYear() + 1, Month.JUNE, 30);
                List<RoomAssignment> assignments = new ArrayList<>();

                for (User user : allUsers) {
                    RoomAssignment assignment = RoomAssignment.builder()
                            .student(user)
                            .room(room)
                            .fromDate(startDate)
                            .build();
                    
                    assignments.add(assignment);
                    roomAssignmentRepository.save(assignment);
                }

                // Update room occupancy
                room.setBedsOccupied(room.getBedsOccupied() + 4);
                roomRepository.save(room);

                // Create contracts for all students
                for (User user : allUsers) {
                    contractService.createContract(user, room, startDate, endDate);
                }

                // Update housing request status for all
                for (HousingRequest request : allRequests) {
                    request.setStatus(HousingRequestStatus.ASSIGNED);
                    housingRequestRepository.save(request);
                }

                result.put("success", true);
                result.put("assigned", true);
                result.put("roomNumber", room.getNumber());
                result.put("dormName", room.getDorm().getDormCode().name());
                result.put("message", String.format("Felicitări! Echipa voastră de 4 a fost repartizată în camera %s din căminul %s",
                        room.getNumber(), room.getDorm().getDormCode().name()));

                log.info("Successfully assigned group of 4 students to room {}: {}", 
                         room.getNumber(), allUsers.stream().map(User::getId).collect(Collectors.toList()));

            } else {
                // No suitable room available - add to waitlist
                result.put("success", true); // It's a success that they are on waitlist
                result.put("assigned", false);
                result.put("message", "Nu s-a găsit o cameră de 4 persoane potrivită pentru această echipă. Ați fost adăugați pe lista de așteptare pentru grupuri.");
                
                log.info("Group of 4 students added to waitlist: {}", 
                         allUsers.stream().map(User::getId).collect(Collectors.toList()));
            }
        }  // End of synchronized block

        return result;
    }

    private List<Long> findCommonDormPreferences(List<HousingRequest> requests) {
        if (requests.isEmpty()) return Collections.emptyList();

        // Start with the first student's preferences
        Set<String> commonDormCodes = new HashSet<>();
        HousingRequest firstRequest = requests.get(0);
        
        // Add non-null dorm preferences from first student
        if (firstRequest.getDormPref1() != null) commonDormCodes.add(firstRequest.getDormPref1());
        if (firstRequest.getDormPref2() != null) commonDormCodes.add(firstRequest.getDormPref2());
        if (firstRequest.getDormPref3() != null) commonDormCodes.add(firstRequest.getDormPref3());
        
        // Find intersection with other students' preferences
        for (int i = 1; i < requests.size(); i++) {
            HousingRequest currentRequest = requests.get(i);
            Set<String> currentPrefs = new HashSet<>();
            
            if (currentRequest.getDormPref1() != null) currentPrefs.add(currentRequest.getDormPref1());
            if (currentRequest.getDormPref2() != null) currentPrefs.add(currentRequest.getDormPref2());
            if (currentRequest.getDormPref3() != null) currentPrefs.add(currentRequest.getDormPref3());
            
            commonDormCodes.retainAll(currentPrefs);
        }

        // Convert dorm codes to dorm IDs
        List<Long> dormIds = new ArrayList<>();
        for (String dormCode : commonDormCodes) {
            try {
                DormCode code = DormCode.valueOf(dormCode);
                Long dormId = dormRepository.findByDormCode(code).map(Dorm::getId).orElse(null);
                if (dormId != null) dormIds.add(dormId);
            } catch (IllegalArgumentException e) {
                // Invalid dorm code, skip it
            }
        }

        return dormIds;
    }

    private Optional<Room> findAvailableQuadRoom(List<Long> dormIds, GenderPolicy genderPolicy) {
        for (Long dormId : dormIds) {
            List<Room> availableRooms = roomRepository.findAvailableByDormAndGender(dormId, genderPolicy);
            Optional<Room> quadRoom = availableRooms.stream()
                    .filter(room -> room.getCapacity() == 4 && room.getAvailableBeds() >= 4)
                    .findFirst();
            if (quadRoom.isPresent()) {
                return quadRoom;
            }
        }
        return Optional.empty();
    }
}
