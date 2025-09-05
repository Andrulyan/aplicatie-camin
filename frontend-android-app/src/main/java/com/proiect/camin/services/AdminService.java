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

    public interface AdminCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}
