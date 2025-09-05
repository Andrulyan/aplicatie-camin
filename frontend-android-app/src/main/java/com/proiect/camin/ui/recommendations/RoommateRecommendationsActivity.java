package com.proiect.camin.ui.recommendations;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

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
import com.proiect.camin.ui.myroom.MyRoomActivity;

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

    private ActivityRoommateRecommendationsBinding binding;
    private RoommateRecommendationsAdapter adapter;
    private FeedApi feedApi;
    private TokenStore tokenStore;
    private int currentGroupSize = 2; // Default to pairs
    
    // Multi-select state for group selection
    private Set<Long> selectedPeerIds = new HashSet<>();
    private static final int MAX_GROUP_SELECTION = 3;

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
        setupRoomSizeToggle();
        
        loadRecommendations();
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

    private void setupRoomSizeToggle() {
        // Default selection to pairs
        binding.btnRoomSize2.setChecked(true);
        
        binding.toggleGroupRoomSize.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                // Clear previous selection when switching modes
                selectedPeerIds.clear();
                
                if (checkedId == R.id.btnRoomSize2) {
                    currentGroupSize = 2;
                    binding.tvToggleHint.setVisibility(View.GONE);
                    updateSelectionUI();
                } else if (checkedId == R.id.btnRoomSize4) {
                    currentGroupSize = 3; // 3 members + student = 4 total
                    binding.tvToggleHint.setVisibility(View.VISIBLE);
                    updateSelectionUI();
                }
                loadRecommendations();
            }
        });
    }
    
    private void updateSelectionUI() {
        if (currentGroupSize == 3) {
            // Show selection counter for group mode
            String counterText = String.format("%d/3 selectați", selectedPeerIds.size());
            binding.tvToggleHint.setText(counterText);
        }
        
        // Update adapter to show multi-select state
        if (adapter != null) {
            adapter.setMultiSelectMode(currentGroupSize == 3, selectedPeerIds);
        }
    }

    private void loadRecommendations() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("User ID not found");
            return;
        }

        showLoading(true);
        
        Call<List<RecommendationDto>> call = feedApi.getRoommateRecommendations(studentId, 5, currentGroupSize);
        call.enqueue(new Callback<List<RecommendationDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<RecommendationDto>> call, 
                                 @NonNull Response<List<RecommendationDto>> response) {
                showLoading(false);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<RecommendationDto> recommendations = response.body();
                    if (recommendations.isEmpty()) {
                        showEmpty(true);
                    } else {
                        showEmpty(false);
                        adapter.setRecommendations(recommendations);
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

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showEmpty(boolean show) {
        binding.layoutEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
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
        
        // Show top compatibility factors
        details.append("Factori principali de compatibilitate:\n");
        
        for (Map.Entry<String, Object> entry : reasons.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            
            if (key.endsWith("WeightedImpact") && value instanceof Number) {
                double impact = ((Number) value).doubleValue();
                String factor = key.replace("WeightedImpact", "");
                details.append("• ").append(formatFactorName(factor)).append(": impact ").append(String.format("%.1f", impact)).append("\n");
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
        
        // Show progress while processing
        showLoading(true);
        
        RoommateChoiceRequest request = new RoommateChoiceRequest(recommendation.getItemId());
        
        Call<Map<String, Object>> call = feedApi.confirmRoommateChoice(studentId, request);
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, 
                                 @NonNull Response<Map<String, Object>> response) {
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
        
        // Show progress while processing
        showLoading(true);
        
        List<Long> peerIdsList = new ArrayList<>(selectedPeerIds);
        RoommateGroupChoiceRequest request = new RoommateGroupChoiceRequest(peerIdsList);
        
        Call<Map<String, Object>> call = feedApi.confirmRoommateGroupChoice(studentId, request);
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, 
                                 @NonNull Response<Map<String, Object>> response) {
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
                showLoading(false);
                showError("Eroare de rețea: " + t.getMessage());
            }
        });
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
