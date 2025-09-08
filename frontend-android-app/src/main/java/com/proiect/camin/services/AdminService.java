package com.proiect.camin.services;

import android.content.Context;
import android.util.Log;
import com.proiect.camin.model.Student;
import com.proiect.camin.model.Room;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.model.dto.ImportSummaryDto;
import com.proiect.camin.model.dto.RoomSearchResultDto;
import com.proiect.camin.model.dto.RoomOccupantDto;
import com.proiect.camin.model.dto.TicketDto;
import com.proiect.camin.model.dto.TicketCommentDto;
import com.proiect.camin.model.dto.EventDto;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import java.io.IOException;
import java.io.InputStream;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.AdminApi;
import com.proiect.camin.services.ConnectivityService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;
import java.util.Map;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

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
        
        // 🔧 FIX: Load ALL students instead of just 100
        adminApi.getStudents(0, 10000).enqueue(new Callback<PageResponse<Student>>() {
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
                    String errorMessage = parseErrorResponse(response, "Failed to create student");
                    callback.onError(errorMessage);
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
                        String errorMessage = parseErrorResponse(response, "Failed to update student");
                        callback.onError(errorMessage);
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
        
        // 🔧 FIX: Load ALL rooms instead of just 100
        adminApi.getRooms(0, 10000).enqueue(new Callback<PageResponse<Room>>() {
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
        
        // 🔧 FIX: Load ALL dorms instead of just 100
        adminApi.getDorms(0, 10000).enqueue(new Callback<PageResponse<Dorm>>() {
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
                } else if (response.code() == 409) {
                    // Handle conflict - dorm has active assignments
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "";
                        if (errorBody.contains("ocupanti")) {
                            callback.onError("Caminul are ocupanți; eliberați camerele înainte de ștergere.");
                        } else {
                            callback.onError("Nu se poate șterge caminul: există date dependente.");
                        }
                    } catch (Exception e) {
                        callback.onError("Nu se poate șterge caminul: există ocupanți activi.");
                    }
                } else {
                    callback.onError(parseErrorResponse(response, "Eroare la ștergerea caminului"));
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
    
    // CSV Import
    public void importCsv(String importType, InputStream inputStream, AdminCallback<ImportSummaryDto> callback) {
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
        
        try {
            // Convert InputStream to byte array (Android API compatible)
            byte[] fileBytes = readInputStreamToBytes(inputStream);
            RequestBody fileBody = RequestBody.create(MediaType.parse("text/csv"), fileBytes);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", "import.csv", fileBody);
            
            Call<ImportSummaryDto> call;
            switch (importType) {
                case "users":
                    call = adminApi.importUsers(filePart);
                    break;
                case "rooms":
                    call = adminApi.importRooms(filePart);
                    break;
                case "preferences":
                    call = adminApi.importPreferences(filePart);
                    break;
                case "requests":
                    call = adminApi.importRequests(filePart);
                    break;
                case "pricing":
                    call = adminApi.importPricing(filePart);
                    break;
                default:
                    callback.onError("Tip de import necunoscut: " + importType);
                    return;
            }
            
            call.enqueue(new Callback<ImportSummaryDto>() {
                @Override
                public void onResponse(Call<ImportSummaryDto> call, Response<ImportSummaryDto> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        callback.onSuccess(response.body());
                    } else {
                        callback.onError("Import failed: " + response.code() + " " + response.message());
                    }
                }
                
                @Override
                public void onFailure(Call<ImportSummaryDto> call, Throwable t) {
                    Log.e(TAG, "Error importing CSV", t);
                    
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
            
        } catch (IOException e) {
            Log.e(TAG, "Error reading input stream", e);
            callback.onError("Eroare la citirea fisierului: " + e.getMessage());
        }
    }
    
    // Helper method for Android API compatibility
    private byte[] readInputStreamToBytes(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[8192];
        int bytesRead;
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
        return output.toByteArray();
    }
    
    private String parseErrorResponse(Response<?> response, String defaultMessage) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                Log.d(TAG, "Error response JSON: " + errorJson);
                
                // Try to parse Spring Boot validation errors
                Gson gson = new Gson();
                Type type = new TypeToken<Map<String, Object>>(){}.getType();
                Map<String, Object> errorMap = gson.fromJson(errorJson, type);
                
                if (errorMap.containsKey("message")) {
                    String message = (String) errorMap.get("message");
                    if (message != null && !message.isEmpty()) {
                        return message;
                    }
                }
                
                // Check for validation errors (Spring Boot format)
                if (errorMap.containsKey("errors")) {
                    Object errors = errorMap.get("errors");
                    if (errors instanceof List) {
                        List<?> errorList = (List<?>) errors;
                        if (!errorList.isEmpty() && errorList.get(0) instanceof Map) {
                            Map<?, ?> firstError = (Map<?, ?>) errorList.get(0);
                            if (firstError.containsKey("defaultMessage")) {
                                return (String) firstError.get("defaultMessage");
                            }
                        }
                    }
                }
                
                // Check for field errors (alternative format)
                if (errorMap.containsKey("fieldErrors")) {
                    Object fieldErrors = errorMap.get("fieldErrors");
                    if (fieldErrors instanceof List) {
                        List<?> errorList = (List<?>) fieldErrors;
                        if (!errorList.isEmpty() && errorList.get(0) instanceof Map) {
                            Map<?, ?> firstError = (Map<?, ?>) errorList.get(0);
                            if (firstError.containsKey("defaultMessage")) {
                                return (String) firstError.get("defaultMessage");
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing error response", e);
        }
        
        return defaultMessage + " (Code: " + response.code() + ")";
    }
    
    // Room Search Methods
    public void searchRoomsByStudent(String nameOrEmail, AdminCallback<List<RoomSearchResultDto>> callback) {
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
        
        adminApi.searchRoomsByStudent(nameOrEmail).enqueue(new Callback<List<RoomSearchResultDto>>() {
            @Override
            public void onResponse(Call<List<RoomSearchResultDto>> call, Response<List<RoomSearchResultDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to search rooms by student: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<RoomSearchResultDto>> call, Throwable t) {
                Log.e(TAG, "Error searching rooms by student", t);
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
    
    public void searchRoomsByRoom(String roomIdOrName, AdminCallback<List<RoomSearchResultDto>> callback) {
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
        
        adminApi.searchRoomsByRoom(roomIdOrName).enqueue(new Callback<List<RoomSearchResultDto>>() {
            @Override
            public void onResponse(Call<List<RoomSearchResultDto>> call, Response<List<RoomSearchResultDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to search rooms by room: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<RoomSearchResultDto>> call, Throwable t) {
                Log.e(TAG, "Error searching rooms by room", t);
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
    
    // Room Filter Methods
    public void getOccupiedRooms(AdminCallback<List<Room>> callback) {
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
        
        adminApi.getOccupiedRooms().enqueue(new Callback<List<Room>>() {
            @Override
            public void onResponse(Call<List<Room>> call, Response<List<Room>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to get occupied rooms: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<Room>> call, Throwable t) {
                Log.e(TAG, "Error getting occupied rooms", t);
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
    
    public void getPartialRooms(AdminCallback<List<Room>> callback) {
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
        
        adminApi.getPartialRooms().enqueue(new Callback<List<Room>>() {
            @Override
            public void onResponse(Call<List<Room>> call, Response<List<Room>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to get partial rooms: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<Room>> call, Throwable t) {
                Log.e(TAG, "Error getting partial rooms", t);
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
    
    public void getVacantRooms(AdminCallback<List<Room>> callback) {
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
        
        adminApi.getVacantRooms().enqueue(new Callback<List<Room>>() {
            @Override
            public void onResponse(Call<List<Room>> call, Response<List<Room>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to get vacant rooms: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<Room>> call, Throwable t) {
                Log.e(TAG, "Error getting vacant rooms", t);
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
    
    // Room Occupants Method
    public void getRoomOccupants(Long roomId, AdminCallback<List<RoomOccupantDto>> callback) {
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
        
        adminApi.getRoomOccupants(roomId).enqueue(new Callback<List<RoomOccupantDto>>() {
            @Override
            public void onResponse(Call<List<RoomOccupantDto>> call, Response<List<RoomOccupantDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to get room occupants: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<RoomOccupantDto>> call, Throwable t) {
                Log.e(TAG, "Error getting room occupants", t);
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
    
    // Housing Deadline Management Methods
    public void getHousingDeadline(AdminCallback<com.proiect.camin.model.dto.HousingDeadlineDto> callback) {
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
        
        adminApi.getHousingDeadline().enqueue(new Callback<com.proiect.camin.model.dto.HousingDeadlineDto>() {
            @Override
            public void onResponse(Call<com.proiect.camin.model.dto.HousingDeadlineDto> call, 
                                 Response<com.proiect.camin.model.dto.HousingDeadlineDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to get housing deadline: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<com.proiect.camin.model.dto.HousingDeadlineDto> call, Throwable t) {
                Log.e(TAG, "Error getting housing deadline", t);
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
    
    public void updateHousingDeadline(com.proiect.camin.model.dto.HousingDeadlineDto deadline, 
                                     AdminCallback<com.proiect.camin.model.dto.HousingDeadlineDto> callback) {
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
        
        adminApi.setHousingDeadline(deadline).enqueue(new Callback<com.proiect.camin.model.dto.HousingDeadlineDto>() {
            @Override
            public void onResponse(Call<com.proiect.camin.model.dto.HousingDeadlineDto> call, 
                                 Response<com.proiect.camin.model.dto.HousingDeadlineDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to update housing deadline: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<com.proiect.camin.model.dto.HousingDeadlineDto> call, Throwable t) {
                Log.e(TAG, "Error updating housing deadline", t);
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

    // Ticket Management
    public void getTicketDetails(Long ticketId, AdminCallback<TicketDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getTicketDetails(ticketId).enqueue(new Callback<TicketDto>() {
            @Override
            public void onResponse(Call<TicketDto> call, Response<TicketDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Eroare la încărcarea ticket-ului: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<TicketDto> call, Throwable t) {
                Log.e(TAG, "Error getting ticket details", t);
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
    
    public void updateTicketStatus(Long ticketId, String newStatus, AdminCallback<TicketDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        // Use proper DTO instead of Map
        com.proiect.camin.model.dto.TicketStatusUpdateDto statusUpdate = new com.proiect.camin.model.dto.TicketStatusUpdateDto(newStatus);
        
        adminApi.updateTicketStatus(ticketId, statusUpdate).enqueue(new Callback<TicketDto>() {
            @Override
            public void onResponse(Call<TicketDto> call, Response<TicketDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Eroare la actualizarea statusului: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<TicketDto> call, Throwable t) {
                Log.e(TAG, "Error updating ticket status", t);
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
    
    public void getTicketComments(Long ticketId, AdminCallback<List<TicketCommentDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getTicketComments(ticketId).enqueue(new Callback<List<TicketCommentDto>>() {
            @Override
            public void onResponse(Call<List<TicketCommentDto>> call, Response<List<TicketCommentDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Eroare la încărcarea comentariilor: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<List<TicketCommentDto>> call, Throwable t) {
                Log.e(TAG, "Error getting ticket comments", t);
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
    
    public void addTicketComment(Long ticketId, String commentText, AdminCallback<TicketCommentDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        // Use proper DTO with correct field name
        com.proiect.camin.model.dto.CreateCommentReq commentRequest = new com.proiect.camin.model.dto.CreateCommentReq(commentText);
        
        adminApi.addTicketComment(ticketId, commentRequest).enqueue(new Callback<TicketCommentDto>() {
            @Override
            public void onResponse(Call<TicketCommentDto> call, Response<TicketCommentDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Eroare la adăugarea comentariului: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<TicketCommentDto> call, Throwable t) {
                Log.e(TAG, "Error adding ticket comment", t);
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
    
    // Event Management
    public void getEventDetails(Long eventId, AdminCallback<EventDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getEventDetails(eventId).enqueue(new Callback<EventDto>() {
            @Override
            public void onResponse(Call<EventDto> call, Response<EventDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Eroare la încărcarea evenimentului: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<EventDto> call, Throwable t) {
                Log.e(TAG, "Error getting event details", t);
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
    
    public void updateEvent(Long eventId, com.proiect.camin.model.dto.EventCreateDto eventCreateDto, AdminCallback<com.proiect.camin.model.dto.EventDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.updateEvent(eventId, eventCreateDto).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.EventDto>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.EventDto> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.EventDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-a putut actualiza evenimentul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.EventDto> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    public void updateEventStatus(Long eventId, String newStatus, AdminCallback<EventDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        Map<String, String> statusUpdate = Map.of("status", newStatus);
        
        adminApi.updateEventStatus(eventId, statusUpdate).enqueue(new Callback<EventDto>() {
            @Override
            public void onResponse(Call<EventDto> call, Response<EventDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Eroare la actualizarea statusului eveniment: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<EventDto> call, Throwable t) {
                Log.e(TAG, "Error updating event status", t);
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
    
    // Housing Requests Management Methods
    public void getAllHousingRequests(int page, int size, AdminCallback<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.HousingRequestDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        // Don't send chooseOwnRoommate parameter at all to avoid null string conversion issues
        adminApi.getAllHousingRequests(page, size).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.HousingRequestDto>>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.HousingRequestDto>> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.HousingRequestDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-au putut încărca cererile de cazare: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.HousingRequestDto>> call, Throwable t) {
                String errorMessage = t.getMessage();
                if (errorMessage != null && errorMessage.length() > 100) {
                    errorMessage = errorMessage.substring(0, 97) + "...";
                }
                callback.onError("Eroare de conexiune: " + errorMessage);
            }
        });
    }

    public void getHousingRequestsForAI(AdminCallback<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getHousingRequestsForAI().enqueue(new retrofit2.Callback<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>> call,
                                   retrofit2.Response<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-au putut încărca cererile de cazare: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }
    
    public void updateHousingRequestStatus(Long requestId, String newStatus, AdminCallback<com.proiect.camin.model.dto.HousingRequestDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        java.util.Map<String, String> statusUpdate = new java.util.HashMap<>();
        statusUpdate.put("status", newStatus);
        
        adminApi.updateHousingRequestStatus(requestId, statusUpdate).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.HousingRequestDto>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.HousingRequestDto> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.HousingRequestDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-a putut actualiza cererea: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.HousingRequestDto> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }
    
    // Payments Management Methods  
    public void getOverduePayments(AdminCallback<java.util.List<com.proiect.camin.model.dto.PaymentDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getOverduePayments().enqueue(new retrofit2.Callback<java.util.List<com.proiect.camin.model.dto.PaymentDto>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<com.proiect.camin.model.dto.PaymentDto>> call, 
                                   retrofit2.Response<java.util.List<com.proiect.camin.model.dto.PaymentDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-au putut încărca plățile restante: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<java.util.List<com.proiect.camin.model.dto.PaymentDto>> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }
    
    public void sendPaymentReminder(Long paymentId, AdminCallback<Void> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.sendPaymentReminder(paymentId).enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.Map<String, String>> call,
                                   retrofit2.Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Nu s-a putut trimite reminder-ul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }
    
    public void markPaymentAsPaid(Long paymentId, AdminCallback<com.proiect.camin.model.dto.PaymentDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        java.util.Map<String, String> paymentDetails = new java.util.HashMap<>();
        paymentDetails.put("method", "ADMIN_MANUAL");
        
        adminApi.markPaymentAsPaid(paymentId, paymentDetails).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.PaymentDto>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.PaymentDto> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.PaymentDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-a putut marca plata: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.PaymentDto> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }
    
    public void extendPaymentDeadline(Long paymentId, String newDeadline, AdminCallback<com.proiect.camin.model.dto.PaymentDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        java.util.Map<String, String> deadlineRequest = new java.util.HashMap<>();
        deadlineRequest.put("newDeadline", newDeadline);
        
        adminApi.extendPaymentDeadline(paymentId, deadlineRequest).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.PaymentDto>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.PaymentDto> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.PaymentDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-a putut extinde termenul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.PaymentDto> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    // Forum Moderation Methods
    public void getAllForumThreads(int page, int size, Long categoryId, String authorEmail, 
                                   AdminCallback<PageResponse<com.proiect.camin.model.dto.ForumThreadDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getAllForumThreads(page, size, categoryId, authorEmail).enqueue(
            new retrofit2.Callback<PageResponse<com.proiect.camin.model.dto.ForumThreadDto>>() {
                @Override
                public void onResponse(retrofit2.Call<PageResponse<com.proiect.camin.model.dto.ForumThreadDto>> call,
                                       retrofit2.Response<PageResponse<com.proiect.camin.model.dto.ForumThreadDto>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        callback.onSuccess(response.body());
                    } else {
                        callback.onError("Nu s-au putut încărca thread-urile: HTTP " + response.code());
                    }
                }
                
                @Override
                public void onFailure(retrofit2.Call<PageResponse<com.proiect.camin.model.dto.ForumThreadDto>> call, Throwable t) {
                    callback.onError("Eroare de conexiune: " + t.getMessage());
                }
            });
    }

    public void getAllForumPosts(int page, int size, Long threadId, String authorEmail,
                                 AdminCallback<PageResponse<com.proiect.camin.model.dto.ForumPostDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getAllForumPosts(page, size, threadId, authorEmail).enqueue(
            new retrofit2.Callback<PageResponse<com.proiect.camin.model.dto.ForumPostDto>>() {
                @Override
                public void onResponse(retrofit2.Call<PageResponse<com.proiect.camin.model.dto.ForumPostDto>> call,
                                       retrofit2.Response<PageResponse<com.proiect.camin.model.dto.ForumPostDto>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        callback.onSuccess(response.body());
                    } else {
                        callback.onError("Nu s-au putut încărca posturile: HTTP " + response.code());
                    }
                }
                
                @Override
                public void onFailure(retrofit2.Call<PageResponse<com.proiect.camin.model.dto.ForumPostDto>> call, Throwable t) {
                    callback.onError("Eroare de conexiune: " + t.getMessage());
                }
            });
    }

    public void deleteForumThread(Long threadId, AdminCallback<Void> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.deleteForumThread(threadId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Nu s-a putut șterge thread-ul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    public void deleteForumPost(Long postId, AdminCallback<Void> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.deleteForumPost(postId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Nu s-a putut șterge postul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    public void banUser(Long userId, String reason, String duration, AdminCallback<String> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        java.util.Map<String, Object> banRequest = new java.util.HashMap<>();
        banRequest.put("reason", reason);
        banRequest.put("duration", duration);
        
        adminApi.banUser(userId, banRequest).enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.Map<String, String>> call,
                                   retrofit2.Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String message = response.body().get("message");
                    callback.onSuccess(message != null ? message : "Utilizator banat cu succes");
                } else {
                    callback.onError("Nu s-a putut bana utilizatorul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    public void unbanUser(Long userId, AdminCallback<String> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.unbanUser(userId).enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.Map<String, String>> call,
                                   retrofit2.Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String message = response.body().get("message");
                    callback.onSuccess(message != null ? message : "Utilizator debanat cu succes");
                } else {
                    callback.onError("Nu s-a putut debana utilizatorul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    // Event Management Methods
    public void getAllEvents(int page, int size, AdminCallback<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getAllEvents(page, size).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventDto>>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventDto>> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-au putut încărca evenimentele: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventDto>> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    public void deleteEvent(Long eventId, AdminCallback<Void> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.deleteEvent(eventId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Nu s-a putut șterge evenimentul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    public void getEventSuggestions(int page, int size, String status, AdminCallback<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventSuggestionDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getEventSuggestions(page, size, status).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventSuggestionDto>>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventSuggestionDto>> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventSuggestionDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-au putut încărca propunerile de evenimente: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.EventSuggestionDto>> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    public void processEventSuggestion(Long suggestionId, String decision, String reason, AdminCallback<com.proiect.camin.model.dto.EventSuggestionDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        java.util.Map<String, String> approvalRequest = new java.util.HashMap<>();
        // Backend expects 'action' field with 'APPROVE'/'REJECT' values
        String action = decision.equals("APPROVED") ? "APPROVE" : 
                       decision.equals("REJECTED") ? "REJECT" : decision;
        approvalRequest.put("action", action);
        approvalRequest.put("adminNotes", reason);
        
        adminApi.processEventSuggestion(suggestionId, approvalRequest).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.EventSuggestionDto>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.EventSuggestionDto> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.EventSuggestionDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-a putut procesa propunerea: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.EventSuggestionDto> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    // ==================== ANNOUNCEMENTS MANAGEMENT ====================
    
    public void getAllAnnouncements(int page, int size, AdminCallback<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.AnnouncementDto>> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.getAllAnnouncements(page, size).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.AnnouncementDto>>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.AnnouncementDto>> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.AnnouncementDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-au putut încărca anunțurile: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.PageResponse<com.proiect.camin.model.dto.AnnouncementDto>> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }
    
    public void createAnnouncement(com.proiect.camin.model.dto.AnnouncementCreateDto announcementCreateDto, AdminCallback<com.proiect.camin.model.dto.AnnouncementDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.createAnnouncement(announcementCreateDto).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.AnnouncementDto>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.AnnouncementDto> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.AnnouncementDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-a putut crea anunțul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.AnnouncementDto> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }
    
    public void updateAnnouncement(Long announcementId, com.proiect.camin.model.dto.AnnouncementCreateDto announcementCreateDto, AdminCallback<com.proiect.camin.model.dto.AnnouncementDto> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.updateAnnouncement(announcementId, announcementCreateDto).enqueue(new retrofit2.Callback<com.proiect.camin.model.dto.AnnouncementDto>() {
            @Override
            public void onResponse(retrofit2.Call<com.proiect.camin.model.dto.AnnouncementDto> call,
                                   retrofit2.Response<com.proiect.camin.model.dto.AnnouncementDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Nu s-a putut actualiza anunțul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<com.proiect.camin.model.dto.AnnouncementDto> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }
    
    public void deleteAnnouncement(Long announcementId, AdminCallback<Void> callback) {
        if (!connectivityService.isConnected()) {
            callback.onError("Nu ai conexiune la internet. Verifică conexiunea și încearcă din nou.");
            return;
        }
        
        if (!connectivityService.isBackendAvailable()) {
            callback.onError("Backend-ul nu este disponibil momentan. Încearcă mai târziu.");
            return;
        }
        
        adminApi.deleteAnnouncement(announcementId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Nu s-a putut șterge anunțul: HTTP " + response.code());
                }
            }
            
            @Override
            public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                callback.onError("Eroare de conexiune: " + t.getMessage());
            }
        });
    }

    public interface AdminCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}
