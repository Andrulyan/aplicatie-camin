package com.proiect.camin.services;

import android.content.Context;
import android.util.Log;
import com.proiect.camin.model.Student;
import com.proiect.camin.model.Room;
import com.proiect.camin.model.Dorm;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class FallbackAdminService {
    private static final String TAG = "FallbackAdminService";
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    
    // Mock data for fallback
    private final List<Student> mockStudents = new ArrayList<>();
    private final List<Room> mockRooms = new ArrayList<>();
    private final List<Dorm> mockDorms = new ArrayList<>();
    
    public FallbackAdminService() {
        initializeMockData();
    }
    
    private void initializeMockData() {
        // Initialize mock students
        mockStudents.add(new Student(1L, "ion.popescu@stud.acs.upb.ro", "Ion Popescu", "IS", "L", 2, "buget", "STUDENT", null));
        mockStudents.add(new Student(2L, "maria.ionescu@stud.acs.upb.ro", "Maria Ionescu", "IS", "L", 1, "buget", "STUDENT", null));
        mockStudents.add(new Student(3L, "alex.dumitrescu@stud.acs.upb.ro", "Alexandru Dumitrescu", "IS", "L", 3, "taxa", "STUDENT", null));
        mockStudents.add(new Student(4L, "elena.stoica@stud.acs.upb.ro", "Elena Stoica", "IS", "M", 1, "buget", "STUDENT", null));
        mockStudents.add(new Student(5L, "mihai.constantin@stud.acs.upb.ro", "Mihai Constantin", "IS", "L", 2, "buget", "STUDENT", null));
        
        // Initialize mock rooms
        mockRooms.add(new Room(1L, 1L, "P3-101", 2, false));
        mockRooms.add(new Room(2L, 1L, "P3-102", 2, true));
        mockRooms.add(new Room(3L, 1L, "P3-103", 3, false));
        mockRooms.add(new Room(4L, 1L, "P3-201", 2, true));
        mockRooms.add(new Room(5L, 1L, "P3-202", 2, false));
        mockRooms.add(new Room(6L, 2L, "P5-101", 2, false));
        mockRooms.add(new Room(7L, 2L, "P5-102", 3, true));
        mockRooms.add(new Room(8L, 2L, "P5-103", 2, false));
        mockRooms.add(new Room(9L, 2L, "P5-201", 2, true));
        mockRooms.add(new Room(10L, 3L, "P6-101", 2, false));
        mockRooms.add(new Room(11L, 3L, "P6-102", 2, true));
        mockRooms.add(new Room(12L, 3L, "P6-201", 3, false));
        
        // Initialize mock dorms
        mockDorms.add(new Dorm(1L, "P3"));
        mockDorms.add(new Dorm(2L, "P5"));
        mockDorms.add(new Dorm(3L, "P6"));
        mockDorms.add(new Dorm(4L, "P22"));
        mockDorms.add(new Dorm(5L, "P16"));
    }
    
    // Student Management
    public void getStudents(AdminCallback<List<Student>> callback) {
        // Simulate network delay
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Getting students");
            callback.onSuccess(new ArrayList<>(mockStudents));
        }, 500, TimeUnit.MILLISECONDS);
    }
    
    public void createStudent(Student student, AdminCallback<Student> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Creating student");
            // Generate new ID
            Long newId = mockStudents.stream()
                .mapToLong(Student::getId)
                .max()
                .orElse(0) + 1;
            
            Student newStudent = new Student(newId, student.getEmail(), student.getFullName(), 
                student.getField(), student.getStudyLevel(), student.getYear(), student.getFundingType(), "STUDENT", null);
            mockStudents.add(newStudent);
            callback.onSuccess(newStudent);
        }, 800, TimeUnit.MILLISECONDS);
    }
    
    public void updateStudent(Long id, Student student, AdminCallback<Student> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Updating student");
            for (int i = 0; i < mockStudents.size(); i++) {
                if (mockStudents.get(i).getId().equals(id)) {
                    Student updatedStudent = new Student(id, student.getEmail(), student.getFullName(),
                        student.getField(), student.getStudyLevel(), student.getYear(), student.getFundingType(), "STUDENT", null);
                    mockStudents.set(i, updatedStudent);
                    callback.onSuccess(updatedStudent);
                    return;
                }
            }
            callback.onError("Student not found");
        }, 600, TimeUnit.MILLISECONDS);
    }
    
    public void deleteStudent(Long id, AdminCallback<Void> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Deleting student");
            mockStudents.removeIf(student -> student.getId().equals(id));
            callback.onSuccess(null);
        }, 400, TimeUnit.MILLISECONDS);
    }
    
    // Room Management
    public void getRooms(AdminCallback<List<Room>> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Getting rooms");
            callback.onSuccess(new ArrayList<>(mockRooms));
        }, 500, TimeUnit.MILLISECONDS);
    }
    
    public void createRoom(Room room, AdminCallback<Room> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Creating room");
            Long newId = mockRooms.stream()
                .mapToLong(Room::getId)
                .max()
                .orElse(0) + 1;
            
            Room newRoom = new Room(newId, room.getDormId(), room.getName(), room.getCapacity(), room.isOccupied());
            mockRooms.add(newRoom);
            callback.onSuccess(newRoom);
        }, 800, TimeUnit.MILLISECONDS);
    }
    
    public void updateRoom(Long id, Room room, AdminCallback<Room> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Updating room");
            for (int i = 0; i < mockRooms.size(); i++) {
                if (mockRooms.get(i).getId().equals(id)) {
                    Room updatedRoom = new Room(id, room.getDormId(), room.getName(), room.getCapacity(), room.isOccupied());
                    mockRooms.set(i, updatedRoom);
                    callback.onSuccess(updatedRoom);
                    return;
                }
            }
            callback.onError("Room not found");
        }, 600, TimeUnit.MILLISECONDS);
    }
    
    public void deleteRoom(Long id, AdminCallback<Void> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Deleting room");
            mockRooms.removeIf(room -> room.getId().equals(id));
            callback.onSuccess(null);
        }, 400, TimeUnit.MILLISECONDS);
    }
    
    // Dorm Management
    public void getDorms(AdminCallback<List<Dorm>> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Getting dorms");
            callback.onSuccess(new ArrayList<>(mockDorms));
        }, 500, TimeUnit.MILLISECONDS);
    }
    
    public void createDorm(Dorm dorm, AdminCallback<Dorm> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Creating dorm");
            Long newId = mockDorms.stream()
                .mapToLong(Dorm::getId)
                .max()
                .orElse(0) + 1;
            
            Dorm newDorm = new Dorm(newId, dorm.getName());
            mockDorms.add(newDorm);
            callback.onSuccess(newDorm);
        }, 800, TimeUnit.MILLISECONDS);
    }
    
    public void updateDorm(Long id, Dorm dorm, AdminCallback<Dorm> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Updating dorm");
            for (int i = 0; i < mockDorms.size(); i++) {
                if (mockDorms.get(i).getId().equals(id)) {
                    Dorm updatedDorm = new Dorm(id, dorm.getName());
                    mockDorms.set(i, updatedDorm);
                    callback.onSuccess(updatedDorm);
                    return;
                }
            }
            callback.onError("Dorm not found");
        }, 600, TimeUnit.MILLISECONDS);
    }
    
    public void deleteDorm(Long id, AdminCallback<Void> callback) {
        executor.schedule(() -> {
            Log.d(TAG, "Fallback: Deleting dorm");
            mockDorms.removeIf(dorm -> dorm.getId().equals(id));
            callback.onSuccess(null);
        }, 400, TimeUnit.MILLISECONDS);
    }
    
    public interface AdminCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
    
    public void shutdown() {
        executor.shutdown();
    }
}
