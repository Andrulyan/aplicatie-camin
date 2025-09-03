package com.proiect.camin.services;

import android.content.Context;
import android.util.Log;
import com.proiect.camin.model.Student;
import com.proiect.camin.model.Room;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.AdminApi;
import com.proiect.camin.services.ConnectivityService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class AdminService {
    private static final String TAG = "AdminService";
    private final AdminApi adminApi;
    private final ConnectivityService connectivityService;
    
    public AdminService(Context context) {
        this.adminApi = RetrofitProvider.getAdminApi(context);
        this.connectivityService = new ConnectivityService(context);
    }
    
    // Student Management
    public void getStudents(AdminCallback<List<Student>> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getStudents(0, 100).enqueue(new Callback<PageResponse<Student>>() {
            @Override
            public void onResponse(Call<PageResponse<Student>> call, Response<PageResponse<Student>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Extract the content from PageResponse
                    List<Student> students = response.body().getContent();
                    callback.onSuccess(students);
                } else {
                    callback.onError("Failed to get students: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<PageResponse<Student>> call, Throwable t) {
                Log.e(TAG, "Error getting students", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void createStudent(Student student, AdminCallback<Student> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.createStudent(student).enqueue(new Callback<Student>() {
            @Override
            public void onResponse(Call<Student> call, Response<Student> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create student: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<Student> call, Throwable t) {
                Log.e(TAG, "Error creating student", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void updateStudent(Long id, Student student, AdminCallback<Student> callback) {
        Log.d(TAG, "Starting updateStudent for ID: " + id);
        Log.d(TAG, "Student data: " + student.toString());
        Log.d(TAG, "Student year being sent: " + student.getYear());
        Log.d(TAG, "Student field being sent: " + student.getField());
        Log.d(TAG, "Student studyLevel being sent: " + student.getStudyLevel());
        
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            Log.w(TAG, "No internet connection");
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            Log.w(TAG, "Backend not available");
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        Log.d(TAG, "Making API call to update student");
        Log.d(TAG, "Request body JSON: " + new com.google.gson.Gson().toJson(student));
        adminApi.updateStudent(id, student).enqueue(new Callback<Student>() {
                            @Override
                public void onResponse(Call<Student> call, Response<Student> response) {
                    Log.d(TAG, "Update student response received. Code: " + response.code());
                    if (response.isSuccessful() && response.body() != null) {
                        Student responseStudent = response.body();
                        Log.d(TAG, "Student updated successfully: " + responseStudent.toString());
                        Log.d(TAG, "Response student year: " + responseStudent.getYear());
                        Log.d(TAG, "Response student field: " + responseStudent.getField());
                        Log.d(TAG, "Response student studyLevel: " + responseStudent.getStudyLevel());
                        callback.onSuccess(responseStudent);
                    } else {
                        Log.e(TAG, "Update student failed with code: " + response.code());
                        callback.onError("Failed to update student: " + response.code());
                    }
                }
            
            @Override
            public void onFailure(Call<Student> call, Throwable t) {
                Log.e(TAG, "Error updating student", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    Log.w(TAG, "No internet connection during update");
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    Log.w(TAG, "Backend not available during update");
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    Log.e(TAG, "Network error during update: " + t.getMessage());
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void deleteStudent(Long id, AdminCallback<Void> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.deleteStudent(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Failed to delete student: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Error deleting student", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    // Room Management
    public void getRooms(AdminCallback<List<Room>> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getRooms(0, 100).enqueue(new Callback<PageResponse<Room>>() {
            @Override
            public void onResponse(Call<PageResponse<Room>> call, Response<PageResponse<Room>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Extract the content from PageResponse
                    List<Room> rooms = response.body().getContent();
                    callback.onSuccess(rooms);
                } else {
                    callback.onError("Failed to get rooms: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<PageResponse<Room>> call, Throwable t) {
                Log.e(TAG, "Error getting rooms", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void createRoom(Room room, AdminCallback<Room> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.createRoom(room).enqueue(new Callback<Room>() {
            @Override
            public void onResponse(Call<Room> call, Response<Room> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create room: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<Room> call, Throwable t) {
                Log.e(TAG, "Error creating room", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void updateRoom(Long id, Room room, AdminCallback<Room> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.updateRoom(id, room).enqueue(new Callback<Room>() {
            @Override
            public void onResponse(Call<Room> call, Response<Room> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to update room: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<Room> call, Throwable t) {
                Log.e(TAG, "Error updating room", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void deleteRoom(Long id, AdminCallback<Void> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.deleteRoom(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Failed to delete room: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Error deleting room", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    // Dorm Management
    public void getDorms(AdminCallback<List<Dorm>> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getDorms(0, 100).enqueue(new Callback<PageResponse<Dorm>>() {
            @Override
            public void onResponse(Call<PageResponse<Dorm>> call, Response<PageResponse<Dorm>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Extract the content from PageResponse
                    List<Dorm> dorms = response.body().getContent();
                    callback.onSuccess(dorms);
                } else {
                    callback.onError("Failed to get dorms: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<PageResponse<Dorm>> call, Throwable t) {
                Log.e(TAG, "Error getting dorms", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void createDorm(Dorm dorm, AdminCallback<Dorm> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.createDorm(dorm).enqueue(new Callback<Dorm>() {
            @Override
            public void onResponse(Call<Dorm> call, Response<Dorm> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to create dorm: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<Dorm> call, Throwable t) {
                Log.e(TAG, "Error creating dorm", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void updateDorm(Long id, Dorm dorm, AdminCallback<Dorm> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.updateDorm(id, dorm).enqueue(new Callback<Dorm>() {
            @Override
            public void onResponse(Call<Dorm> call, Response<Dorm> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to update dorm: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<Dorm> call, Throwable t) {
                Log.e(TAG, "Error updating dorm", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public void deleteDorm(Long id, AdminCallback<Void> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.deleteDorm(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Failed to delete dorm: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Error deleting dorm", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public boolean isConnected() {
        return connectivityService.isConnected();
    }
    
    public boolean isBackendAvailable() {
        return connectivityService.isBackendAvailable();
    }
    
    // Dashboard
    public void getDashboard(AdminCallback<AdminDashboardDto> callback) {
        // Check connectivity first
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        // Check if backend is available
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getDashboard().enqueue(new Callback<AdminDashboardDto>() {
            @Override
            public void onResponse(Call<AdminDashboardDto> call, Response<AdminDashboardDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to get dashboard data: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<AdminDashboardDto> call, Throwable t) {
                Log.e(TAG, "Error getting dashboard data", t);
                
                // Check if it's a connectivity issue
                if (!connectivityService.isConnected()) {
                    callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
                } else if (!connectivityService.isBackendAvailable()) {
                    callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
                } else {
                    callback.onError("Eroare de rețea: " + t.getMessage());
                }
            }
        });
    }
    
    public interface AdminCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}
