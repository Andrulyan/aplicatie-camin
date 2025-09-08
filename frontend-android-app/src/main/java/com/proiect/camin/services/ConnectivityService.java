package com.proiect.camin.services;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.util.Log;
import com.proiect.camin.model.Student;
import com.proiect.camin.model.Room;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.utils.Constants;
import java.util.List;

public class ConnectivityService {
    private static final String TAG = "ConnectivityService";
    private final Context context;
    private final ConnectivityManager connectivityManager;
    private boolean isConnected = false;
    
    public ConnectivityService(Context context) {
        this.context = context;
        this.connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        checkConnectivity();
        setupNetworkCallback();
    }
    
    private void checkConnectivity() {
        if (connectivityManager != null) {
            Network network = connectivityManager.getActiveNetwork();
            if (network != null) {
                NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
                isConnected = capabilities != null && 
                    (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                     capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
            } else {
                isConnected = false;
            }
        }
        Log.d(TAG, "Network connectivity: " + isConnected);
    }
    
    private void setupNetworkCallback() {
        if (connectivityManager != null) {
            NetworkRequest networkRequest = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();
            
            ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    Log.d(TAG, "Network available");
                    isConnected = true;
                }
                
                @Override
                public void onLost(Network network) {
                    Log.d(TAG, "Network lost");
                    isConnected = false;
                }
                
                @Override
                public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
                    boolean hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                    Log.d(TAG, "Network capabilities changed, has internet: " + hasInternet);
                    isConnected = hasInternet;
                }
            };
            
            connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
        }
    }
    
    public boolean isConnected() {
        return isConnected;
    }
    
    private boolean backendAvailable = false;
    private long lastBackendCheck = 0;
    private static final long BACKEND_CHECK_INTERVAL = 30000; // 30 seconds
    
    public boolean isBackendAvailable() {
        if (!isConnected) {
            return false;
        }
        
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastBackendCheck > BACKEND_CHECK_INTERVAL) {
            // Don't block UI, just return cached value and schedule check
            checkBackendAvailabilityAsync();
        }
        
        // TEMPORARY FIX: Always return true if we have internet connection
        // This restores the original behavior where API calls are attempted
        // Backend availability check is now informational only
        return true;
    }
    
    private void checkBackendAvailabilityAsync() {
        lastBackendCheck = System.currentTimeMillis();
        
        // Use a simple ping to test endpoint
        new Thread(() -> {
            try {
                // Use the actual base URL from Constants instead of localhost
                String testUrl = Constants.getBaseUrl() + "api/test";
                Log.d(TAG, "Testing backend availability at: " + testUrl);
                java.net.URL url = new java.net.URL(testUrl);
                java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000); // 5 second timeout
                connection.setReadTimeout(5000);
                
                int responseCode = connection.getResponseCode();
                backendAvailable = (responseCode == 200 || responseCode == 404); // 404 is also OK, means server is up
                
                Log.d(TAG, "Backend availability check: " + backendAvailable + " (response: " + responseCode + ")");
                connection.disconnect();
            } catch (Exception e) {
                backendAvailable = false;
                Log.w(TAG, "Backend availability check failed: " + e.getMessage());
            }
        }).start();
    }
    
    public AdminService getAdminService() {
        if (isBackendAvailable()) {
            Log.d(TAG, "Using real AdminService");
            return new AdminService(context);
        } else {
            Log.d(TAG, "Using FallbackAdminService");
            return new FallbackAdminServiceWrapper();
        }
    }
    
    // Wrapper class to make FallbackAdminService compatible with AdminService interface
    private static class FallbackAdminServiceWrapper extends AdminService {
        private final FallbackAdminService fallbackService;
        
        public FallbackAdminServiceWrapper() {
            super(null); // We don't need context for fallback
            this.fallbackService = new FallbackAdminService();
        }
        
        @Override
        public void getStudents(AdminService.AdminCallback<List<Student>> callback) {
            // Convert AdminService.AdminCallback to FallbackAdminService.AdminCallback
            fallbackService.getStudents(new FallbackAdminService.AdminCallback<List<Student>>() {
                @Override
                public void onSuccess(List<Student> result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void createStudent(Student student, AdminService.AdminCallback<Student> callback) {
            fallbackService.createStudent(student, new FallbackAdminService.AdminCallback<Student>() {
                @Override
                public void onSuccess(Student result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void updateStudent(Long id, Student student, AdminService.AdminCallback<Student> callback) {
            fallbackService.updateStudent(id, student, new FallbackAdminService.AdminCallback<Student>() {
                @Override
                public void onSuccess(Student result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void deleteStudent(Long id, AdminService.AdminCallback<Void> callback) {
            fallbackService.deleteStudent(id, new FallbackAdminService.AdminCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void getRooms(AdminService.AdminCallback<List<Room>> callback) {
            fallbackService.getRooms(new FallbackAdminService.AdminCallback<List<Room>>() {
                @Override
                public void onSuccess(List<Room> result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void createRoom(Room room, AdminService.AdminCallback<Room> callback) {
            fallbackService.createRoom(room, new FallbackAdminService.AdminCallback<Room>() {
                @Override
                public void onSuccess(Room result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void updateRoom(Long id, Room room, AdminService.AdminCallback<Room> callback) {
            fallbackService.updateRoom(id, room, new FallbackAdminService.AdminCallback<Room>() {
                @Override
                public void onSuccess(Room result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void deleteRoom(Long id, AdminService.AdminCallback<Void> callback) {
            fallbackService.deleteRoom(id, new FallbackAdminService.AdminCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void getDorms(AdminService.AdminCallback<List<Dorm>> callback) {
            fallbackService.getDorms(new FallbackAdminService.AdminCallback<List<Dorm>>() {
                @Override
                public void onSuccess(List<Dorm> result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void createDorm(Dorm dorm, AdminService.AdminCallback<Dorm> callback) {
            fallbackService.createDorm(dorm, new FallbackAdminService.AdminCallback<Dorm>() {
                @Override
                public void onSuccess(Dorm result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void updateDorm(Long id, Dorm dorm, AdminService.AdminCallback<Dorm> callback) {
            fallbackService.updateDorm(id, dorm, new FallbackAdminService.AdminCallback<Dorm>() {
                @Override
                public void onSuccess(Dorm result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
        
        @Override
        public void deleteDorm(Long id, AdminService.AdminCallback<Void> callback) {
            fallbackService.deleteDorm(id, new FallbackAdminService.AdminCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    callback.onSuccess(result);
                }
                
                @Override
                public void onError(String error) {
                    callback.onError(error);
                }
            });
        }
    }
}
