package com.proiect.camin.ui.dashboard;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.databinding.ActivityDashboardBinding;
import com.proiect.camin.ui.login.LoginActivity;
import com.proiect.camin.ui.profile.ProfileActivity;
import com.proiect.camin.ui.feed.FeedActivity;
import com.proiect.camin.ui.contracts.ContractsActivity;
import com.proiect.camin.ui.payments.PaymentsActivity;
import com.proiect.camin.ui.myroom.MyRoomActivity;
import com.proiect.camin.ui.preferences.PreferencesActivity;
import com.proiect.camin.ui.housingrequest.HousingRequestActivity;
import com.proiect.camin.ui.directory.DirectoryActivity;
import com.proiect.camin.ui.admin.AdminDashboardActivity;
import com.proiect.camin.services.ConnectivityService;
import com.proiect.camin.ui.myroom.MyRoomViewModel;
import com.proiect.camin.ui.myroom.RoomAssignmentDetailsDto;
import com.proiect.camin.network.StudentApi;
import com.proiect.camin.network.RetrofitProvider;
import androidx.lifecycle.ViewModelProvider;

public class DashboardActivity extends AppCompatActivity {
    private static final String TAG = "DashboardActivity";
    private ActivityDashboardBinding binding;
    private TokenStore tokenStore;
    private ConnectivityService connectivityService;
    private MyRoomViewModel roomViewModel;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(this);
        
        tokenStore = TokenStore.getInstance(this);
        roomViewModel = new ViewModelProvider(this).get(MyRoomViewModel.class);
        
        setupViews();
        displayUserInfo();
        setupRoleBasedMenu();
        checkConnectivityStatus();
        checkRoomAllocationStatus();
        
        // Handle deep links if this activity was launched from one
        handleDeepLinks();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔄 Dashboard onResume - rechecking room allocation status");
        // Recheck room allocation when returning to dashboard (e.g., after going to housing request)
        checkRoomAllocationStatus();
    }
    
    private void setupViews() {
        Log.d(TAG, "Setting up views");
        binding.btnLogout.setOnClickListener(v -> logout());
        binding.btnThemeSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.proiect.camin.ui.settings.ThemeSettingsActivity.class);
            startActivity(intent);
        });
        
        // Admin menu buttons
        binding.btnAdminDashboard.setOnClickListener(v -> startAdminDashboard());
        binding.btnManageStudents.setOnClickListener(v -> startStudentManagement());
        binding.btnManageRooms.setOnClickListener(v -> startRoomManagement());
        binding.btnManageDorms.setOnClickListener(v -> startDormManagement());
        
        // Manager menu buttons
        binding.btnViewStudents.setOnClickListener(v -> showFeatureNotImplemented("Vizualizare Studenti"));
        binding.btnViewRooms.setOnClickListener(v -> showFeatureNotImplemented("Vizualizare Camere"));
        
        // Student menu buttons
        binding.btnMyProfile.setOnClickListener(v -> startProfileActivity());
        binding.btnPreferences.setOnClickListener(v -> startPreferencesActivity());
        binding.btnHousingRequest.setOnClickListener(v -> startHousingRequestActivity());
        binding.btnRoommateRecommendations.setOnClickListener(v -> handleRoommateRecommendationsClick());
        binding.btnMyRoom.setOnClickListener(v -> startMyRoomActivity());
        binding.btnContracts.setOnClickListener(v -> startContractsActivity());
        binding.btnPayments.setOnClickListener(v -> startPaymentsActivity());
        binding.btnFeed.setOnClickListener(v -> startFeedActivity());
        binding.btnDirectory.setOnClickListener(v -> startDirectoryActivity());
    }
    
    private void checkConnectivityStatus() {
        // Check and display connectivity status
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "📶 Offline - funcționalități limitate", Toast.LENGTH_SHORT).show();
        } else if (!connectivityService.isBackendAvailable()) {
                  Toast.makeText(this, "⚡ Mod local activ", Toast.LENGTH_SHORT).show();
      }
    }
    
    private void startProfileActivity() {
        Log.d(TAG, "Starting ProfileActivity");
        Intent intent = new Intent(this, ProfileActivity.class);
        startActivity(intent);
    }

    private void startFeedActivity() {
        Log.d(TAG, "Starting FeedActivity");
        Intent intent = new Intent(this, FeedActivity.class);
        startActivity(intent);
    }
    
    private void startDirectoryActivity() {
        Log.d(TAG, "Starting DirectoryActivity");
        Intent intent = new Intent(this, DirectoryActivity.class);
        startActivity(intent);
    }
    
    private void startPreferencesActivity() {
        Log.d(TAG, "Starting PreferencesActivity");
        Intent intent = new Intent(this, PreferencesActivity.class);
        startActivity(intent);
    }
    
    private void startHousingRequestActivity() {
        Log.d(TAG, "Starting HousingRequestActivity");
        Intent intent = new Intent(this, HousingRequestActivity.class);
        startActivity(intent);
    }
    
    /**
     * Handles click on roommate recommendations button
     * Shows banner if student is already allocated, otherwise opens recommendations
     */
    private void handleRoommateRecommendationsClick() {
        // 🔧 REAL-TIME check instead of cached value to avoid race condition
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("Nu ești autentificat");
            return;
        }
        
        // Show loading while checking allocation status
        binding.btnRoommateRecommendations.setEnabled(false);
        binding.btnRoommateRecommendations.setText("🔄 Verificare...");
        
        StudentApi studentApi = RetrofitProvider.getStudentApi(this);
        studentApi.getCurrentRoom(studentId).enqueue(new retrofit2.Callback<RoomAssignmentDetailsDto>() {
            @Override
            public void onResponse(retrofit2.Call<RoomAssignmentDetailsDto> call, 
                                 retrofit2.Response<RoomAssignmentDetailsDto> response) {
                // Restore button state
                binding.btnRoommateRecommendations.setEnabled(true);
                binding.btnRoommateRecommendations.setText("👥 Recomandări colegi");
                
                if (response.isSuccessful() && response.body() != null) {
                    // Student is allocated - show dialog
                    Log.d(TAG, "✅ Real-time check: Student IS allocated to room " + response.body().getRoomNumber());
                    showAlreadyAllocatedDialog();
                } else {
                    // Student not allocated - open recommendations
                    Log.d(TAG, "❌ Real-time check: Student NOT allocated, opening recommendations");
                    startRoommateRecommendationsActivity();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<RoomAssignmentDetailsDto> call, Throwable t) {
                // Restore button state
                binding.btnRoommateRecommendations.setEnabled(true);
                binding.btnRoommateRecommendations.setText("👥 Recomandări colegi");
                
                // Network error - assume not allocated and open recommendations
                Log.d(TAG, "🚫 Real-time check failed: " + t.getMessage() + ", opening recommendations");
                startRoommateRecommendationsActivity();
            }
        });
    }
    
    /**
     * Shows dialog when student is already allocated to a room
     */
    private void showAlreadyAllocatedDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("🏠 Repartizare completă")
                .setMessage("Nu se mai pot face recomandări de colegi deoarece ai fost deja repartizat în cameră.\n\n" +
                           "✅ Statusul tău: ALOCAT\n" +
                           "📍 Poți vedea detaliile camerei tale în secțiunea 'Camera mea'.")
                .setIcon(android.R.drawable.ic_dialog_info)
                .setPositiveButton("📍 Vezi camera mea", (dialog, which) -> startMyRoomActivity())
                .setNegativeButton("OK", null)
                .show();
    }
    
    private void startRoommateRecommendationsActivity() {
        Log.d(TAG, "Starting RoommateRecommendationsActivity");
        Intent intent = new Intent(this, com.proiect.camin.ui.recommendations.RoommateRecommendationsActivity.class);
        startActivity(intent);
    }
    
    /**
     * Checks room allocation status and caches result for dialog display
     */
    private void checkRoomAllocationStatus() {
        Log.d(TAG, "🏠 Checking room allocation status...");
        
        // Always keep button visible - just cache allocation status for dialog
        binding.btnRoommateRecommendations.setVisibility(View.VISIBLE);
        binding.btnRoommateRecommendations.setText("👥 Recomandări colegi");
        
        // Check allocation status for dialog logic
        checkHousingRequestStatus();
        
        // 🔧 SETUP observers FIRST, then load data to avoid race condition
        roomViewModel.getRoomDetails().observe(this, roomDetails -> {
            Log.d(TAG, "🏠 Room details observer triggered, roomDetails: " + (roomDetails != null));
            if (roomDetails != null) {
                Log.d(TAG, "✅ Student is allocated to room: " + roomDetails.getRoomNumber() + " with " + roomDetails.getRoommates().size() + " roommates");
                // Don't hide button, just cache status for dialog
            } else {
                Log.d(TAG, "❌ Student not allocated (null response)");
            }
        });
        
        // Load data AFTER observers are set up
        roomViewModel.loadCurrentRoom();
        
        // 🔧 ALSO observe loading state to debug timing
        roomViewModel.getLoading().observe(this, loading -> {
            Log.d(TAG, "🔄 MyRoomViewModel loading state: " + loading);
        });
        
        // 🔧 ALSO observe errors to debug API issues
        roomViewModel.getError().observe(this, error -> {
            if (error != null) {
                Log.d(TAG, "🚫 MyRoomViewModel error: " + error);
            }
        });
    }
    
    /**
     * Check housing request status as fallback to determine allocation
     */
    private void checkHousingRequestStatus() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) return;
        
        Log.d(TAG, "🏠 Checking housing request status for student: " + studentId);
        
        // Just cache the result for click handler logic - don't modify UI
        try {
            StudentApi studentApi = RetrofitProvider.get(this).create(StudentApi.class);
            studentApi.getHousingRequests(studentId).enqueue(new retrofit2.Callback<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>>() {
                @Override
                public void onResponse(retrofit2.Call<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>> call, 
                                     retrofit2.Response<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>> response) {
                    Log.d(TAG, "🏠 Housing requests API response: " + response.isSuccessful());
                    if (response.isSuccessful() && response.body() != null) {
                        boolean hasAllocatedRequest = response.body().stream()
                                .anyMatch(request -> "ALLOCATED".equals(request.getStatus().toString()));
                        Log.d(TAG, "🏠 Has allocated housing request: " + hasAllocatedRequest);
                        // Just cache result - UI will show dialog on click
                    }
                }
                
                @Override
                public void onFailure(retrofit2.Call<java.util.List<com.proiect.camin.model.dto.HousingRequestDto>> call, Throwable t) {
                    Log.e(TAG, "🏠 Housing requests API error: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error checking housing request status", e);
        }
    }
    
    private void startMyRoomActivity() {
        Log.d(TAG, "Starting MyRoomActivity");
        Intent intent = new Intent(this, MyRoomActivity.class);
        startActivity(intent);
    }
    
    private void showError(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }
    
    private void startContractsActivity() {
        Log.d(TAG, "Starting ContractsActivity");
        Intent intent = new Intent(this, ContractsActivity.class);
        startActivity(intent);
    }
    
    private void startPaymentsActivity() {
        Log.d(TAG, "Starting PaymentsActivity");
        Intent intent = new Intent(this, PaymentsActivity.class);
        startActivity(intent);
    }
    
    private void startAdminDashboard() {
        Log.d(TAG, "Starting AdminDashboardActivity");
        Intent intent = new Intent(this, AdminDashboardActivity.class);
        startActivity(intent);
    }
    
    private void startStudentManagement() {
        Log.d(TAG, "Starting StudentManagementActivity");
        Intent intent = new Intent(this, com.proiect.camin.ui.admin.StudentManagementActivity.class);
        startActivity(intent);
    }
    
    private void startRoomManagement() {
        Log.d(TAG, "Starting RoomManagementActivity");
        Intent intent = new Intent(this, com.proiect.camin.ui.admin.RoomManagementActivity.class);
        startActivity(intent);
    }
    
    private void startDormManagement() {
        Log.d(TAG, "Starting DormManagementActivity");
        Intent intent = new Intent(this, com.proiect.camin.ui.admin.DormManagementActivity.class);
        startActivity(intent);
    }
    
    private void displayUserInfo() {
        String fullName = tokenStore.getUserFullName();
        String role = tokenStore.getUserRole();
        
        // Display personalized greeting
        String greeting;
        if (fullName != null && !fullName.isEmpty()) {
            greeting = "Bine ai venit, " + fullName;
        } else {
            greeting = "Bine ai venit!";
        }
        
        // Add role and connectivity status
        String statusInfo = "Rol: " + role;
        if (!connectivityService.isConnected()) {
            statusInfo += " | Offline";
        } else if (!connectivityService.isBackendAvailable()) {
            statusInfo += " | Local Mode";
        } else {
            statusInfo += " | Online";
        }
        
        // Set greeting as main text
        binding.tvUserInfo.setText(greeting + "\n" + statusInfo);
    }
    
    private void setupRoleBasedMenu() {
        String role = tokenStore.getUserRole();
        
        // Hide all menus first
        binding.llAdminMenu.setVisibility(View.GONE);
        binding.llManagerMenu.setVisibility(View.GONE);
        binding.llStudentMenu.setVisibility(View.GONE);
        
        // Show appropriate menu based on role
        if ("ADMIN".equals(role)) {
            binding.llAdminMenu.setVisibility(View.VISIBLE);
        } else if ("MANAGER".equals(role)) {
            binding.llManagerMenu.setVisibility(View.VISIBLE);
        } else if ("STUDENT".equals(role)) {
            binding.llStudentMenu.setVisibility(View.VISIBLE);
        }
    }
    
    private void showFeatureNotImplemented(String featureName) {
        Toast.makeText(this, "🚧 " + featureName + " - în curând!", Toast.LENGTH_SHORT).show();
        // TODO: Implement these features in future iterations
    }
    
    private void logout() {
        tokenStore.clearAll();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void handleDeepLinks() {
        Intent intent = getIntent();
        Uri data = intent.getData();
        
        if (data != null && "camin".equals(data.getScheme()) && "app".equals(data.getHost())) {
            Log.d(TAG, "Deep link received: " + data.toString());
            
            String path = data.getPath();
            if (path != null) {
                navigateToDeepLink(path);
            }
        }
    }
    
    private void navigateToDeepLink(String path) {
        try {
            String[] segments = path.split("/");
            if (segments.length < 2) return;
            
            String module = segments[1]; // First part after /
            
            switch (module.toLowerCase()) {
                case "profile":
                    startProfileActivity();
                    break;
                case "preferences":
                    startPreferencesActivity();
                    break;
                case "housing":
                    startHousingRequestActivity();
                    break;
                case "room":
                    startMyRoomActivity();
                    break;
                case "contracts":
                    startContractsActivity();
                    break;
                case "payments":
                    startPaymentsActivity();
                    break;
                case "feed":
                case "events":
                    startFeedActivity();
                    break;
                case "directory":
                    startDirectoryActivity();
                    break;
                case "admin":
                    if ("ADMIN".equals(tokenStore.getUserRole())) {
                        handleAdminDeepLink(segments);
                    } else {
                        Toast.makeText(this, "🚫 Acces restrictionat - doar admin", Toast.LENGTH_SHORT).show();
                    }
                    break;
                default:
                    Log.w(TAG, "Unknown deep link module: " + module);
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error processing deep link: " + path, e);
        }
    }
    
    private void handleAdminDeepLink(String[] segments) {
        if (segments.length < 3) {
            startAdminDashboard();
            return;
        }
        
        String adminModule = segments[2];
        switch (adminModule.toLowerCase()) {
            case "students":
                startStudentManagement();
                break;
            case "rooms":
                startRoomManagement();
                break;
            case "dorms":
                startDormManagement();
                break;
            case "dashboard":
            default:
                startAdminDashboard();
                break;
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
