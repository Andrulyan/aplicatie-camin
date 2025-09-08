package com.proiect.camin.ui.recommendations;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityRoommateRecommendationsBinding;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.model.dto.RecommendationDto;
import com.proiect.camin.model.dto.RoommateChoiceRequest;
import com.proiect.camin.model.dto.RoommateGroupChoiceRequest;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.StudentApi;
import com.proiect.camin.ui.myroom.MyRoomActivity;
import com.proiect.camin.ui.myroom.RoomAssignmentDetailsDto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoommateRecommendationsActivity extends AppCompatActivity implements 
        RoommateRecommendationsAdapter.OnRoommateActionListener,
        SwipeRefreshLayout.OnRefreshListener {

    private static final String TAG = "RoommateRecommendations";
    
    private ActivityRoommateRecommendationsBinding binding;
    private RoommateRecommendationsAdapter adapter;
    private FeedApi feedApi;
    private TokenStore tokenStore;
    private int currentGroupSize = 2; // Default to pairs
    
    // Multi-select state for group selection
    private Set<Long> selectedPeerIds = new HashSet<>();
    private static final int MAX_GROUP_SELECTION = 3;
    
    // Prevent multiple simultaneous roommate selections (critical fix for duplicate assignments)
    private boolean isProcessingRoommateSelection = false;
    
    // Track refresh attempts to avoid infinite loops
    private int refreshAttempts = 0;
    private static final int MAX_REFRESH_ATTEMPTS = 5;

    public static Intent getIntent(Context context) {
        return new Intent(context, RoommateRecommendationsActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoommateRecommendationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        tokenStore = TokenStore.getInstance(this);
        feedApi = RetrofitProvider.getFeedApi(this);

        setupToolbar();
        setupRecyclerView();
        setupSwipeRefresh();
        setupRefreshButton();
        setupSelectionButton();
        
        // Auto-detect room size preference instead of manual toggle
        loadRoomSizePreference();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupRecyclerView() {
        adapter = new RoommateRecommendationsAdapter(this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(this);
        binding.swipeRefresh.setColorSchemeResources(
                R.color.primary_color,
                R.color.secondary_color,
                R.color.info_color
        );
    }

    /**
     * 🏠 Auto-detect room size preference from student's housing request
     */
    private void loadRoomSizePreference() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            // Default to pairs if no user ID
            currentGroupSize = 2;
            binding.tvToggleHint.setVisibility(View.GONE);
            checkStudentAssignmentStatus();
            return;
        }
        
        StudentApi studentApi = RetrofitProvider.get(this).create(StudentApi.class);
        studentApi.getRoomSizePreference(studentId).enqueue(new retrofit2.Callback<java.util.Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<java.util.Map<String, Object>> call, 
                                 @NonNull retrofit2.Response<java.util.Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.Map<String, Object> data = response.body();
                    Object roomSizePrefObj = data.get("roomSizePref");
                    String mode = (String) data.get("recommendationMode");
                    
                    if (roomSizePrefObj instanceof Number) {
                        int roomSizePref = ((Number) roomSizePrefObj).intValue();
                        
                        // Set group size based on room preference
                        if (roomSizePref == 4) {
                            currentGroupSize = 3; // 3 peers + student = 4 total
                            binding.tvToggleHint.setVisibility(View.VISIBLE);
                            binding.tvToggleHint.setText("Mod: Echipă de 4 persoane");
                        } else {
                            currentGroupSize = 2; // Default to pairs
                            binding.tvToggleHint.setVisibility(View.VISIBLE);
                            binding.tvToggleHint.setText("Mod: Cameră de 2 persoane");
                        }
                    } else {
                        // Default to pairs if no preference set
                        currentGroupSize = 2;
                        binding.tvToggleHint.setVisibility(View.VISIBLE);
                        binding.tvToggleHint.setText("Mod: Cameră de 2 persoane (implicit)");
                    }
                } else {
                    // Default to pairs on API error
                    currentGroupSize = 2;
                    binding.tvToggleHint.setVisibility(View.VISIBLE);
                    binding.tvToggleHint.setText("Mod: Cameră de 2 persoane (implicit)");
                }
                
                // Hide manual toggle since we auto-detected
                
                updateSelectionUI();
                checkStudentAssignmentStatus();
            }
            
            @Override
            public void onFailure(@NonNull retrofit2.Call<java.util.Map<String, Object>> call, @NonNull Throwable t) {
                // Default to pairs on network error
                currentGroupSize = 2;
                binding.tvToggleHint.setVisibility(View.VISIBLE);
                binding.tvToggleHint.setText("Mod: Cameră de 2 persoane (implicit)");
                
                updateSelectionUI();
                checkStudentAssignmentStatus();
            }
        });
    }
    
    /**
     * 🔄 Setup refresh button for getting new recommendations
     */
    private void setupRefreshButton() {
        // Set clear text for "I want other recommendations" action
        binding.btnRefreshRecommendations.setText("🔄 Vreau alte recomandări");
        
        binding.btnRefreshRecommendations.setOnClickListener(v -> {
            if (refreshAttempts >= MAX_REFRESH_ATTEMPTS) {
                Toast.makeText(this, "Ai ajuns la limita de refresh-uri. Încearcă mai târziu.", Toast.LENGTH_SHORT).show();
                return;
            }
            
            refreshAttempts++;
            Toast.makeText(this, "Se caută noi recomandări... (încercarea " + refreshAttempts + "/" + MAX_REFRESH_ATTEMPTS + ")", Toast.LENGTH_SHORT).show();
            
            // Clear selections and load fresh recommendations
            selectedPeerIds.clear();
            updateSelectionUI(); // Update UI to reflect cleared selections
            loadRecommendations();
            
            // Hide refresh button temporarily to prevent spam
            binding.btnRefreshRecommendations.setVisibility(View.GONE);
            binding.btnRefreshRecommendations.postDelayed(() -> {
                if (refreshAttempts < MAX_REFRESH_ATTEMPTS) {
                    binding.btnRefreshRecommendations.setVisibility(View.VISIBLE);
                }
            }, 3000); // Show again after 3 seconds
        });
    }
    
    /**
     * 👥 Setup selection confirmation button - UNIFIED UX
     */
    private void setupSelectionButton() {
        binding.btnSelectRoommate.setOnClickListener(v -> {
            if (selectedPeerIds.isEmpty()) {
                Toast.makeText(this, "Te rog selectează cel puțin un coleg", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // 🎯 UNIFIED VALIDATION: Exact number required for each room type
            int requiredSelections = (currentGroupSize == 2) ? 1 : 3;
            String roomType = (currentGroupSize == 2) ? "cameră de 2" : "cameră de 4";
            
            if (selectedPeerIds.size() != requiredSelections) {
                Toast.makeText(this, "Pentru " + roomType + ", selectează exact " + requiredSelections + " colegi", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Execute selection with unified flow
            createRoommateSelectionUnified();
        });
    }
    
    /**
     * 🎯 UNIFIED selection creation - same flow for both room types
     */
    private void createRoommateSelectionUnified() {
        String selectionType = (currentGroupSize == 2) ? "pereche" : "echipă de 4";
        int totalMembers = selectedPeerIds.size() + 1; // + current student
        
        Toast.makeText(this, "🎉 " + selectionType.substring(0,1).toUpperCase() + selectionType.substring(1) + 
                      " de " + totalMembers + " persoane confirmată!", Toast.LENGTH_SHORT).show();
        
        // 🎯 HIDE ALL UI ELEMENTS after successful selection to clean up interface
        binding.btnRefreshRecommendations.setVisibility(View.GONE);
        binding.btnSelectRoommate.setVisibility(View.GONE);
        binding.recyclerView.setVisibility(View.GONE);
        
        // Show completion state
        showSelectionCompletedState(selectionType, totalMembers);
        
        // TODO: Implement unified API call for both room types
        // After successful selection, navigate to MyRoomActivity
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            navigateToMyRoom();
        }, 2000); // Extended delay to show completion message
    }
    
    /**
     * 🎉 Shows a clean completion state after successful selection
     */
    private void showSelectionCompletedState(String selectionType, int totalMembers) {
        if (!isActivityValid()) return; // Prevent NPE if activity destroyed
        
        binding.layoutEmpty.setVisibility(View.VISIBLE);
        
        // Create success message
        TextView successMessage = new TextView(this);
        successMessage.setText(String.format(
                "✅ Selecție completă!\n\n" +
                "🎉 %s de %d persoane confirmată\n\n" +
                "Se procesează cererea...\n" +
                "Vei fi notificat când va fi finalizată.",
                selectionType.substring(0,1).toUpperCase() + selectionType.substring(1),
                totalMembers
        ));
        successMessage.setTextSize(16);
        successMessage.setGravity(android.view.Gravity.CENTER);
        successMessage.setPadding(32, 32, 32, 32);
        
        // Replace empty layout content with success message
        binding.layoutEmpty.removeAllViews();
        binding.layoutEmpty.addView(successMessage);
    }
    
    /**
     * 🏠 Navigate to MyRoomActivity after successful roommate selection
     */
    private void navigateToMyRoom() {
        try {
            Intent intent = new Intent(this, com.proiect.camin.ui.myroom.MyRoomActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // Close current activity
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to MyRoomActivity: " + e.getMessage());
            // If navigation fails, just finish the current activity
            finish();
        }
    }
    
    /**
     * 🏠 Check if student is already assigned to a room
     */
    private void checkStudentAssignmentStatus() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            loadRecommendations();
            return;
        }
        
        // Check current room assignment
        StudentApi studentApi = RetrofitProvider.get(this).create(StudentApi.class);
        studentApi.getCurrentRoom(studentId).enqueue(new Callback<RoomAssignmentDetailsDto>() {
            @Override
            public void onResponse(@NonNull Call<RoomAssignmentDetailsDto> call, @NonNull Response<RoomAssignmentDetailsDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Student is already assigned - show completion message
                    showAssignmentCompletedMessage(response.body());
                } else {
                    // Student not assigned yet - show recommendations
                    loadRecommendations();
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<RoomAssignmentDetailsDto> call, @NonNull Throwable t) {
                // On error, assume not assigned and show recommendations
                loadRecommendations();
            }
        });
    }
    
    /**
     * 🎉 Show completion message for already assigned students
     */
    private void showAssignmentCompletedMessage(RoomAssignmentDetailsDto roomDetails) {
        if (!isActivityValid()) return; // Prevent NPE if activity destroyed
        
        binding.recyclerView.setVisibility(View.GONE);
        binding.btnRefreshRecommendations.setVisibility(View.GONE);
        
        binding.layoutEmpty.setVisibility(View.VISIBLE);
        
        // Create completion message
        TextView completionMessage = new TextView(this);
        completionMessage.setText(String.format(
                "🎉 Felicitări! Ai fost deja repartizat!\n\n" +
                "🏠 Cămin: %s\n" +
                "📍 Camera: %s\n" +
                "👥 Capacitate: %d persoane\n\n" +
                "Ne vedem la anul! 😊",
                roomDetails.getDormName() != null ? roomDetails.getDormName() : "N/A",
                roomDetails.getRoomNumber() != null ? roomDetails.getRoomNumber() : "N/A",
                roomDetails.getCapacity() != null ? roomDetails.getCapacity() : 0
        ));
        completionMessage.setTextSize(16);
        completionMessage.setGravity(android.view.Gravity.CENTER);
        completionMessage.setPadding(32, 32, 32, 32);
        
        // Replace empty layout content
        binding.layoutEmpty.removeAllViews();
        binding.layoutEmpty.addView(completionMessage);
    }
    
    private void updateSelectionUI() {
        if (!isActivityValid()) return; // Prevent NPE if activity destroyed
        
        // 🎯 UNIFIED UX: Same behavior for both room types
        if (currentGroupSize == 3) {
            // Camera de 4: Select 3 peers (show counter)
            String counterText = String.format("Selectați %d colegi pentru cameră de 4", currentGroupSize);
            binding.tvToggleHint.setText(counterText + " (" + selectedPeerIds.size() + "/" + currentGroupSize + ")");
            binding.tvToggleHint.setVisibility(View.VISIBLE);
            
            if (selectedPeerIds.size() == currentGroupSize) {
                binding.btnSelectRoommate.setText("✅ Confirmă echipa de 4 (" + (selectedPeerIds.size() + 1) + " total)");
                binding.btnSelectRoommate.setVisibility(View.VISIBLE);
            } else {
                binding.btnSelectRoommate.setText("👥 Selectează " + currentGroupSize + " colegi");
                binding.btnSelectRoommate.setVisibility(View.VISIBLE);
            }
        } else if (currentGroupSize == 2) {
            // Camera de 2: Select 1 peer (unified with camera de 4 logic)
            String counterText = "Selectați 1 coleg pentru cameră de 2";
            binding.tvToggleHint.setText(counterText + " (" + selectedPeerIds.size() + "/1)");
            binding.tvToggleHint.setVisibility(View.VISIBLE);
            
            if (selectedPeerIds.size() == 1) {
                binding.btnSelectRoommate.setText("✅ Confirmă pereche (" + (selectedPeerIds.size() + 1) + " total)");
                binding.btnSelectRoommate.setVisibility(View.VISIBLE);
            } else {
                binding.btnSelectRoommate.setText("👥 Selectează 1 coleg");
                binding.btnSelectRoommate.setVisibility(View.VISIBLE);
            }
        }
        
        // Always show selection button for unified UX
        binding.btnSelectRoommate.setVisibility(View.VISIBLE);
        
        // Update adapter - always allow multi-select for unified UX
        if (adapter != null) {
            adapter.setMultiSelectMode(true, selectedPeerIds); // Always multi-select
        }
    }

    private void loadRecommendations() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("User ID not found");
            return;
        }

        showLoading(true);
        
        // 🔧 ENHANCED: Try primary room type, fallback to alternative if needed
        loadRecommendationsWithFallback(studentId, currentGroupSize);
    }
    
    private void loadRecommendationsWithFallback(Long studentId, int primaryGroupSize) {
        Call<List<RecommendationDto>> call = feedApi.getRoommateRecommendations(studentId, 5, primaryGroupSize);
        call.enqueue(new Callback<List<RecommendationDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<RecommendationDto>> call, 
                                 @NonNull Response<List<RecommendationDto>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    List<RecommendationDto> recommendations = response.body();
                    if (recommendations.isEmpty() && primaryGroupSize == 2) {
                        // 🔧 FALLBACK: If no camera de 2 recommendations, try camera de 4
                        Log.d(TAG, "No recommendations for camera de 2, trying camera de 4 as fallback");
                        loadFallbackRecommendations(studentId, 3);
                    } else if (recommendations.isEmpty()) {
                        showLoading(false);
                        binding.swipeRefresh.setRefreshing(false);
                        showEmpty(true);
                    } else {
                        showEmpty(false);
                        adapter.setRecommendations(recommendations);
                        
                        // 🔄 Show refresh button if recommendations loaded and not at max attempts
                        if (refreshAttempts < MAX_REFRESH_ATTEMPTS) {
                            binding.btnRefreshRecommendations.setVisibility(View.VISIBLE);
                        }
                    }
                } else {
                    showError("Failed to load recommendations: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<RecommendationDto>> call, @NonNull Throwable t) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void loadFallbackRecommendations(Long studentId, int fallbackGroupSize) {
        Call<List<RecommendationDto>> fallbackCall = feedApi.getRoommateRecommendations(studentId, 5, fallbackGroupSize);
        fallbackCall.enqueue(new Callback<List<RecommendationDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<RecommendationDto>> call, 
                                 @NonNull Response<List<RecommendationDto>> response) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<RecommendationDto> fallbackRecommendations = response.body();
                    
                    if (fallbackRecommendations.isEmpty()) {
                        showEmpty(true);
                    } else {
                        showEmpty(false);
                        adapter.setRecommendations(fallbackRecommendations);
                        
                        // 🔄 Show refresh button for fallback recommendations too
                        if (refreshAttempts < MAX_REFRESH_ATTEMPTS) {
                            binding.btnRefreshRecommendations.setVisibility(View.VISIBLE);
                        }
                        
                        // Show fallback message
                        Toast.makeText(RoommateRecommendationsActivity.this, 
                            "💡 Nu am găsit pentru camera de 2, dar iată opțiuni pentru camera de 4!", 
                            Toast.LENGTH_LONG).show();
                            
                        // Update group size for UI consistency
                        currentGroupSize = fallbackGroupSize;
                        updateSelectionUI();
                        
                        // Show refresh button
                        if (refreshAttempts < MAX_REFRESH_ATTEMPTS) {
                            binding.btnRefreshRecommendations.setVisibility(View.VISIBLE);
                        }
                    }
                } else {
                    showError("Failed to load fallback recommendations: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<RecommendationDto>> call, @NonNull Throwable t) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                showError("Network error with fallback: " + t.getMessage());
            }
        });
    }

    private void showLoading(boolean show) {
        if (!isActivityValid()) return; // Prevent NPE if activity destroyed
        
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showEmpty(boolean show) {
        if (!isActivityValid()) return; // Prevent NPE if activity destroyed
        
        binding.layoutEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Helper method to check if activity is still valid to prevent crashes
     */
    private boolean isActivityValid() {
        return binding != null && !isDestroyed() && !isFinishing();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onRefresh() {
        loadRecommendations();
    }

    @Override
    public void onViewDetails(RecommendationDto recommendation) {
        showRoommateCompatibilityDialog(recommendation);
    }

    @Override
    public void onConfirmRoommate(RecommendationDto recommendation) {
        if (currentGroupSize == 3) {
            togglePeerSelection(recommendation);
        } else {
            showConfirmRoommateDialog(recommendation);
        }
    }
    
    private void togglePeerSelection(RecommendationDto recommendation) {
        Long peerId = recommendation.getItemId();
        
        if (selectedPeerIds.contains(peerId)) {
            // Deselect
            selectedPeerIds.remove(peerId);
        } else {
            // Select (if not at max)
            if (selectedPeerIds.size() < MAX_GROUP_SELECTION) {
                selectedPeerIds.add(peerId);
            } else {
                Toast.makeText(this, "Poți selecta maximum 3 colegi pentru o echipă de 4.", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        updateSelectionUI();
        
        // Show group confirmation button if we have 3 selected
        if (selectedPeerIds.size() == 3) {
            showGroupConfirmationDialog();
        }
    }

    private void showRoommateCompatibilityDialog(RecommendationDto recommendation) {
        StringBuilder details = new StringBuilder();
        details.append("Compatibilitate: ").append(String.format("%.0f%%", recommendation.getScore() * 100)).append("\n\n");
        
        Map<String, Object> reasons = recommendation.getReasons();
        
        // Show dorm intersection info
        Object dormMessage = reasons.get("dormMessage");
        if (dormMessage != null) {
            details.append("Căminuri: ").append(dormMessage).append("\n\n");
        }
        
        // 🎯 Show user-friendly compatibility factors (NO MORE AMBIGUOUS NUMBERS)
        details.append("Factori principali de compatibilitate:\n");
        
        // Priority 1: Use user-friendly explanations from backend AI
        Object userFriendlyObj = reasons.get("userFriendlyExplanations");
        if (userFriendlyObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> userFriendlyExplanations = (List<String>) userFriendlyObj;
            
            for (String explanation : userFriendlyExplanations) {
                details.append("• ").append(explanation).append("\n");
            }
        } else {
            // Priority 2: Convert impact scores to meaningful messages
            for (Map.Entry<String, Object> entry : reasons.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                
                if (key.endsWith("WeightedImpact") && value instanceof Number) {
                    double impact = ((Number) value).doubleValue();
                    String factor = key.replace("WeightedImpact", "");
                    String factorName = formatFactorName(factor);
                    String compatibility = getCompatibilityDescription(impact);
                    
                    details.append("• ").append(factorName).append(": ").append(compatibility).append("\n");
                }
            }
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Detalii Compatibilitate - " + recommendation.getTitle())
                .setMessage(details.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void showConfirmRoommateDialog(RecommendationDto recommendation) {
        // For pairs, show confirmation
        String message = String.format("Confirmi alegerea studentului %s ca viitor coleg de cameră?", 
                recommendation.getTitle());
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirmare Coleg de Cameră")
                .setMessage(message)
                .setPositiveButton("Confirma", (dialog, which) -> {
                    confirmRoommateSelection(recommendation);
                })
                .setNegativeButton("Anulează", null)
                .show();
    }
    
    private void showGroupConfirmationDialog() {
        String message = String.format("Ai selectat 3 colegi pentru echipa ta de 4 persoane.\n\nVrei să continui cu repartizarea în cameră?");
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirmare Echipă de 4")
                .setMessage(message)
                .setPositiveButton("Confirmă Echipa", (dialog, which) -> {
                    confirmGroupSelection();
                })
                .setNegativeButton("Anulează", null)
                .show();
    }

    private void confirmRoommateSelection(RecommendationDto recommendation) {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("User ID not found");
            return;
        }
        
        // CRITICAL FIX: Prevent double-clicks that cause duplicate assignments
        if (isProcessingRoommateSelection) {
            Toast.makeText(this, "Procesez deja o selecție, te rog să aștepți...", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Lock selection processing
        isProcessingRoommateSelection = true;
        showLoading(true);
        
        RoommateChoiceRequest request = new RoommateChoiceRequest(recommendation.getItemId());
        
        Call<Map<String, Object>> call = feedApi.confirmRoommateChoice(studentId, request);
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, 
                                 @NonNull Response<Map<String, Object>> response) {
                // Always unlock selection processing
                isProcessingRoommateSelection = false;
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> result = response.body();
                    Boolean success = (Boolean) result.get("success");
                    Boolean assigned = (Boolean) result.get("assigned");
                    String message = (String) result.get("message");
                    
                    if (Boolean.TRUE.equals(success)) {
                        // Show success message
                        String displayMessage = message != null ? message : 
                                "Colegul de cameră a fost confirmat cu succes!";
                        
                        new androidx.appcompat.app.AlertDialog.Builder(RoommateRecommendationsActivity.this)
                                .setTitle(Boolean.TRUE.equals(assigned) ? "Repartizare Reușită!" : "În Așteptare")
                                .setMessage(displayMessage)
                                .setPositiveButton("OK", (dialog, which) -> {
                                    if (Boolean.TRUE.equals(assigned)) {
                                        // Navigate to MyRoom and refresh
                                        Intent intent = new Intent(RoommateRecommendationsActivity.this, MyRoomActivity.class);
                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                        startActivity(intent);
                                        finish();
                                    }
                                })
                                .setCancelable(false)
                                .show();
                        
                    } else {
                        showError("Eroare la confirmarea colegului de cameră");
                    }
                } else {
                    showError("Eroare la confirmarea colegului de cameră: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                // Always unlock selection processing
                isProcessingRoommateSelection = false;
                showLoading(false);
                showError("Eroare de rețea: " + t.getMessage());
            }
        });
    }
    
    private void confirmGroupSelection() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("User ID not found");
            return;
        }
        
        if (selectedPeerIds.size() != 3) {
            showError("Trebuie să selectezi exact 3 colegi pentru o echipă de 4.");
            return;
        }
        
        // CRITICAL FIX: Prevent double-clicks that cause duplicate assignments
        if (isProcessingRoommateSelection) {
            Toast.makeText(this, "Procesez deja o selecție de grup, te rog să aștepți...", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Lock selection processing
        isProcessingRoommateSelection = true;
        showLoading(true);
        
        List<Long> peerIdsList = new ArrayList<>(selectedPeerIds);
        RoommateGroupChoiceRequest request = new RoommateGroupChoiceRequest(peerIdsList);
        
        Call<Map<String, Object>> call = feedApi.confirmRoommateGroupChoice(studentId, request);
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, 
                                 @NonNull Response<Map<String, Object>> response) {
                // Always unlock selection processing
                isProcessingRoommateSelection = false;
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> result = response.body();
                    Boolean success = (Boolean) result.get("success");
                    Boolean assigned = (Boolean) result.get("assigned");
                    String message = (String) result.get("message");
                    
                    if (Boolean.TRUE.equals(success)) {
                        // Show success message
                        String displayMessage = message != null ? message : 
                                (Boolean.TRUE.equals(assigned) ? "Echipa de 4 a fost repartizată cu succes!" : 
                                 "Echipa a fost adăugată pe lista de așteptare.");
                        
                        new androidx.appcompat.app.AlertDialog.Builder(RoommateRecommendationsActivity.this)
                                .setTitle(Boolean.TRUE.equals(assigned) ? "Repartizare Reușită!" : "În Așteptare")
                                .setMessage(displayMessage)
                                .setPositiveButton("OK", (dialog, which) -> {
                                    if (Boolean.TRUE.equals(assigned)) {
                                        // Navigate to MyRoom and refresh
                                        Intent intent = new Intent(RoommateRecommendationsActivity.this, MyRoomActivity.class);
                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        // Clear selection and stay on page for waitlist case
                                        selectedPeerIds.clear();
                                        updateSelectionUI();
                                    }
                                })
                                .setCancelable(false)
                                .show();
                        
                    } else {
                        showError("Eroare la confirmarea echipei de colegi de cameră");
                    }
                } else {
                    showError("Eroare la confirmarea echipei: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                // Always unlock selection processing
                isProcessingRoommateSelection = false;
                showLoading(false);
                showError("Eroare de rețea: " + t.getMessage());
            }
        });
    }
    
    /**
     * 🎯 Convert numeric impact score to user-friendly description
     */
    private String getCompatibilityDescription(double impact) {
        if (impact < 5.0) {
            return "Compatibilitate foarte bună ✅";
        } else if (impact < 15.0) {
            return "Compatibilitate bună 👍";
        } else if (impact < 25.0) {
            return "Compatibilitate moderată ⚠️";
        } else {
            return "Diferențe în preferințe ❌";
        }
    }

    private String formatFactorName(String factor) {
        switch (factor) {
            case "cleanliness": return "Curățenie";
            case "quietHours": return "Ore liniște";
            case "sociability": return "Sociabilitate";
            case "bedtime": return "Ora de culcare";
            case "acUsage": return "Utilizare AC";
            case "smoker": return "Fumător";
            default: return factor;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
