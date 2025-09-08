package com.proiect.camin.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.lifecycle.ViewModelProvider;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityAdminDashboardBinding;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.fragments.LatestItemsFragment;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.AdminApi;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminDashboardActivity extends AppCompatActivity {
    private static final String TAG = "AdminDashboardActivity";
    
    private ActivityAdminDashboardBinding binding;
    private AdminService adminService;
    private AdminDashboardViewModel viewModel;
    private KpiCardsAdapter kpiAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        adminService = new AdminService(this);
        viewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);
        
        setupToolbar();
        setupViews();
        setupSwipeRefresh();
        setupObservers();
        displayAdminGreeting();
        
        // Load data via ViewModel
        viewModel.loadDashboardData();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Dashboard Admin");
        }
    }
    
    private void setupViews() {
        // Setup KPI cards RecyclerView
        binding.rvKpiCards.setLayoutManager(new LinearLayoutManager(this));
        kpiAdapter = new KpiCardsAdapter(new ArrayList<>());
        binding.rvKpiCards.setAdapter(kpiAdapter);
        
        // Setup quick action buttons
        binding.btnImportCsv.setOnClickListener(v -> startImportCsv());
        binding.btnCreateEvent.setOnClickListener(v -> startCreateEvent());
        binding.btnRunAi.setOnClickListener(v -> startAiAssignment());
        binding.btnHousingDeadline.setOnClickListener(v -> manageHousingDeadline());
        
        // Setup management sections button
        binding.btnOpenManagement.setOnClickListener(v -> openManagementSections());
        
        // 🎬 Setup demo controls buttons
        setupDemoControls();
    }
    
    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> viewModel.refresh());
        binding.swipeRefreshLayout.setColorSchemeResources(
                R.color.primary_color,
                R.color.secondary_color
        );
    }
    
    private void displayAdminGreeting() {
        TokenStore tokenStore = TokenStore.getInstance(this);
        String fullName = tokenStore.getUserFullName();
        
        // Display personalized greeting for admin
        String greeting;
        if (fullName != null && !fullName.isEmpty()) {
            greeting = "Bine ai venit, " + fullName;
        } else {
            greeting = "Bine ai venit, Admin!";
        }
        
        binding.tvAdminGreeting.setText(greeting);
    }

    private void setupObservers() {
        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            showLoading(isLoading != null && isLoading);
        });
        
        // Observe error messages
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                showError(error);
                viewModel.clearError();
            }
        });
        
        // Observe dashboard data for KPI cards
        viewModel.getDashboardData().observe(this, dashboard -> {
            if (dashboard != null) {
                updateUI(dashboard);
            }
        });
    }
    
    private void updateUI(AdminDashboardDto dashboard) {
        // Update KPI cards
        List<KpiCardsAdapter.KpiCard> kpiCards = createKpiCards(dashboard);
        kpiAdapter.updateData(kpiCards);
        
        // Note: Latest items are now handled by ViewModel observers in fragments
        
        // Show content
        binding.contentLayout.setVisibility(View.VISIBLE);
        binding.tvError.setVisibility(View.GONE);
    }
    
    private List<KpiCardsAdapter.KpiCard> createKpiCards(AdminDashboardDto dashboard) {
        List<KpiCardsAdapter.KpiCard> cards = new ArrayList<>();
        
        // Students card
        cards.add(new KpiCardsAdapter.KpiCard(
                "Studenti Total",
                String.valueOf(dashboard.getStudents().getTotal()),
                "Activi: " + dashboard.getStudents().getActive(),
                null,
                R.drawable.ic_person
        ));
        
        // Rooms card
        double occupancyPct = dashboard.getRooms().getOccupancyPct() != null ? 
            dashboard.getRooms().getOccupancyPct() : 0.0;
        cards.add(new KpiCardsAdapter.KpiCard(
                "Camere",
                String.valueOf(dashboard.getRooms().getTotal()),
                "Ocupate: " + dashboard.getRooms().getOccupied(),
                String.format("%.1f%% ocupare", occupancyPct),
                R.drawable.ic_bed
        ));
        
        // Requests card
        long totalRequests = dashboard.getRequests().getSubmitted() + 
                           dashboard.getRequests().getInReview() + 
                           dashboard.getRequests().getApproved() + 
                           dashboard.getRequests().getRejected();
        cards.add(new KpiCardsAdapter.KpiCard(
                "Cereri Cazare",
                String.valueOf(totalRequests),
                "Trimise: " + dashboard.getRequests().getSubmitted(),
                null,
                R.drawable.ic_assignment
        ));
        
        // Tickets card
        long totalTickets = dashboard.getTickets().getOpen() + dashboard.getTickets().getInProgress();
        cards.add(new KpiCardsAdapter.KpiCard(
                "Tichete Active",
                String.valueOf(totalTickets),
                "Deschise: " + dashboard.getTickets().getOpen(),
                null,
                R.drawable.ic_support
        ));
        
        // Payments card
        if (dashboard.getPayments().getOverdueCount() > 0) {
            cards.add(new KpiCardsAdapter.KpiCard(
                    "Plati Restante",
                    String.valueOf(dashboard.getPayments().getOverdueCount()),
                    dashboard.getPayments().getOverdueAmount() + " RON",
                    null,
                    R.drawable.ic_payment
            ));
        }
        
        // Events card
        cards.add(new KpiCardsAdapter.KpiCard(
                "Evenimente Urmatoare",
                String.valueOf(dashboard.getEvents().getUpcoming7d()),
                "In urmatoarele 7 zile",
                null,
                R.drawable.ic_event
        ));
        
        // AI card
        if (dashboard.getAi().getPendingBatches() > 0) {
            cards.add(new KpiCardsAdapter.KpiCard(
                    "AI Repartizari",
                    String.valueOf(dashboard.getAi().getPendingBatches()),
                    "In asteptare",
                    null,
                    R.drawable.ic_auto_awesome
            ));
        }
        
        return cards;
    }
    
    private void showLoading(boolean show) {
        binding.swipeRefreshLayout.setRefreshing(show);
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        
        if (show) {
            binding.contentLayout.setVisibility(View.GONE);
            binding.tvError.setVisibility(View.GONE);
        }
    }
    
    private void showError(String error) {
        binding.contentLayout.setVisibility(View.GONE);
        binding.progressBar.setVisibility(View.GONE);
        binding.tvError.setText("❌ Nu se pot încărca datele: " + error);
        binding.tvError.setVisibility(View.VISIBLE);
    }
    
    private void startImportCsv() {
        Log.d(TAG, "Starting ImportCsvActivity");
        Intent intent = new Intent(this, ImportCsvActivity.class);
        startActivity(intent);
    }
    
    private void startCreateEvent() {
        Log.d(TAG, "Starting CreateEventActivity");
        Intent intent = new Intent(this, CreateEventActivity.class);
        startActivity(intent);
    }
    
    private void startAiAssignment() {
        Log.d(TAG, "Starting AiAssignmentActivity");
        Intent intent = new Intent(this, AiAssignmentActivity.class);
        startActivity(intent);
    }
    
    private void manageHousingDeadline() {
        Log.d(TAG, "Managing housing deadline");
        showHousingDeadlineDialog();
    }
    
    private void showHousingDeadlineDialog() {
        // First, get current deadline
        adminService.getHousingDeadline(new AdminService.AdminCallback<com.proiect.camin.model.dto.HousingDeadlineDto>() {
            @Override
            public void onSuccess(com.proiect.camin.model.dto.HousingDeadlineDto deadline) {
                runOnUiThread(() -> showDeadlineEditDialog(deadline));
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    // Show dialog with no current deadline
                    showDeadlineEditDialog(null);
                });
            }
        });
    }
    
    private void showDeadlineEditDialog(com.proiect.camin.model.dto.HousingDeadlineDto currentDeadline) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Gestionare Termen Limita Cazare");
        
        String message = "Termen limita actual: ";
        if (currentDeadline != null && currentDeadline.getFormattedDeadline() != null) {
            message += currentDeadline.getFormattedDeadline();
            message += currentDeadline.isActive() ? " (ACTIV)" : " (EXPIRAT)";
        } else {
            message += "Nu este setat";
        }
        message += "\n\nDoriti sa modificati termenul limita?";
        
        builder.setMessage(message);
        builder.setPositiveButton("Modifica", (dialog, which) -> showDateTimePicker(currentDeadline));
        builder.setNeutralButton("Anuleaza", null);
        
        if (currentDeadline != null) {
            builder.setNegativeButton("Elimina", (dialog, which) -> removeDeadline());
        }
        
        builder.show();
    }
    
    private void showDateTimePicker(com.proiect.camin.model.dto.HousingDeadlineDto currentDeadline) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        
        // Set to next month by default if no current deadline
        if (currentDeadline == null) {
            calendar.add(java.util.Calendar.MONTH, 1);
        }
        
        android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    // After date selected, show time picker
                    android.app.TimePickerDialog timePickerDialog = new android.app.TimePickerDialog(
                            this,
                            (timeView, hourOfDay, minute) -> {
                                // Create new deadline
                                java.util.Calendar newDeadline = java.util.Calendar.getInstance();
                                newDeadline.set(year, month, dayOfMonth, hourOfDay, minute, 0);
                                updateHousingDeadline(newDeadline);
                            },
                            23,  // default 23:59
                            59,
                            true
                    );
                    timePickerDialog.setTitle("Selectati ora limita");
                    timePickerDialog.show();
                },
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.setTitle("Selectati data limita");
        datePickerDialog.show();
    }
    
    private void updateHousingDeadline(java.util.Calendar deadline) {
        // Convert Calendar to ISO string for backend
        java.text.SimpleDateFormat isoFormat = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault());
        String deadlineStr = isoFormat.format(deadline.getTime());
        
        com.proiect.camin.model.dto.HousingDeadlineDto dto = new com.proiect.camin.model.dto.HousingDeadlineDto();
        dto.setDeadline(deadlineStr);
        
        adminService.updateHousingDeadline(dto, new AdminService.AdminCallback<com.proiect.camin.model.dto.HousingDeadlineDto>() {
            @Override
            public void onSuccess(com.proiect.camin.model.dto.HousingDeadlineDto result) {
                runOnUiThread(() -> {
                    Toast.makeText(AdminDashboardActivity.this, 
                        "Termen limita actualizat: " + result.getFormattedDeadline(), 
                        Toast.LENGTH_LONG).show();
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(AdminDashboardActivity.this, 
                        "Eroare la actualizarea termenului: " + error, 
                        Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void removeDeadline() {
        // Remove deadline by setting it far in the future
        java.util.Calendar farFuture = java.util.Calendar.getInstance();
        farFuture.add(java.util.Calendar.YEAR, 10);
        
        updateHousingDeadline(farFuture);
    }
    
    // 🔄 ================== RESETARE SISTEM METHODS ==================
    
    /**
     * Setup Resetare Sistem buttons and load initial statistics
     */
    private void setupDemoControls() {
        // Setup button click listeners
        binding.btnQuickReset.setOnClickListener(v -> confirmAndExecuteReset("QUICK", "🔄 Reset Rapid", "Resetează repartizările și statusul cererilor de cazare?"));
        binding.btnAiReset.setOnClickListener(v -> confirmAndExecuteReset("AI_ONLY", "🤖 Reset AI", "Resetează doar batchurile și propunerile AI?"));
        binding.btnFullReset.setOnClickListener(v -> confirmAndExecuteReset("FULL", "💥 Reset Complet", "⚠️ ATENȚIE: Aceasta va șterge TOATE repartizările, contractele și plățile!"));
        binding.btnRoomReset.setOnClickListener(v -> confirmAndExecuteReset("ROOMS_ONLY", "🏠 Reset Camere", "Resetează contoarele de ocupare ale camerelor?"));
        
        // Load initial statistics
        loadDemoStatistics();
    }
    
    /**
     * Load and display system statistics for demo overview
     */
    private void loadDemoStatistics() {
        AdminApi adminApi = RetrofitProvider.get(this).create(AdminApi.class);
        adminApi.getDemoStatistics().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> result = response.body();
                    Boolean success = (Boolean) result.get("success");
                    
                    if (success != null && success) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> stats = (Map<String, Object>) result.get("stats");
                        updateDemoStatsDisplay(stats);
                    } else {
                        binding.tvDemoStats.setText("❌ Nu s-au putut încărca statisticile");
                    }
                } else {
                    Log.e(TAG, "Failed to load demo statistics: " + response.code());
                    binding.tvDemoStats.setText("❌ Eroare la încărcarea statisticilor (HTTP " + response.code() + ")");
                }
            }
            
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.e(TAG, "Error loading demo statistics", t);
                binding.tvDemoStats.setText("❌ Eroare de rețea la încărcarea statisticilor");
            }
        });
    }
    
    /**
     * Update the statistics display with current system state
     */
    private void updateDemoStatsDisplay(Map<String, Object> stats) {
        if (stats == null) {
            binding.tvDemoStats.setText("❌ Nu sunt statistici disponibile");
            return;
        }
        
        String statsText = String.format(
            "📊 Starea Sistemului:\n" +
            "🏠 Repartizări Active: %s | 📋 Contracte Active: %s | 💰 Plăți Pendinte: %s\n" +
            "📝 Cereri Repartizate: %s | 🛏️ Paturi Ocupate: %s | 🤖 Batchuri AI: %s",
            getStatValue(stats, "activeRoomAssignments"),
            getStatValue(stats, "activeContracts"),
            getStatValue(stats, "pendingPayments"),
            getStatValue(stats, "assignedHousingRequests"),
            getStatValue(stats, "occupiedBeds"),
            getStatValue(stats, "activeBatches")
        );
        
        binding.tvDemoStats.setText(statsText);
    }
    
    private String getStatValue(Map<String, Object> stats, String key) {
        Object value = stats.get(key);
        return value != null ? value.toString() : "0";
    }
    
    /**
     * Show confirmation dialog and execute reset if confirmed
     */
    private void confirmAndExecuteReset(String resetType, String title, String message) {
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message + "\n\nAceastă acțiune nu poate fi anulată!")
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setPositiveButton("✅ Confirmă", (dialog, which) -> executeReset(resetType))
            .setNegativeButton("❌ Anulează", null)
            .show();
    }
    
    /**
     * Execute the specified reset type
     */
    private void executeReset(String resetType) {
        // Show loading state
        setResetButtonsEnabled(false);
        binding.tvDemoStats.setText("⏳ Se execută reset-ul " + resetType + "...");
        
        AdminApi adminApi = RetrofitProvider.get(this).create(AdminApi.class);
        adminApi.executeReset(resetType, true).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                setResetButtonsEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> result = response.body();
                    Boolean success = (Boolean) result.get("success");
                    
                    if (success != null && success) {
                        Toast.makeText(AdminDashboardActivity.this, "✅ Reset-ul s-a finalizat cu succes!", Toast.LENGTH_LONG).show();
                        
                        @SuppressWarnings("unchecked")
                        Map<String, Object> resetResult = (Map<String, Object>) result.get("resetResult");
                        showResetSummary(resetResult);
                        
                        // Reload statistics
                        loadDemoStatistics();
                        
                        // Refresh dashboard data
                        viewModel.refresh();
                        
                    } else {
                        String error = (String) result.get("error");
                        Toast.makeText(AdminDashboardActivity.this, "❌ Reset-ul a eșuat: " + error, Toast.LENGTH_LONG).show();
                        binding.tvDemoStats.setText("❌ Reset-ul a eșuat: " + error);
                    }
                } else {
                    Log.e(TAG, "Reset failed with HTTP " + response.code());
                    Toast.makeText(AdminDashboardActivity.this, "❌ Reset-ul a eșuat (HTTP " + response.code() + ")", Toast.LENGTH_LONG).show();
                    binding.tvDemoStats.setText("❌ Reset-ul a eșuat (HTTP " + response.code() + ")");
                }
            }
            
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                setResetButtonsEnabled(true);
                Log.e(TAG, "Reset network error", t);
                Toast.makeText(AdminDashboardActivity.this, "❌ Eroare de rețea: " + t.getMessage(), Toast.LENGTH_LONG).show();
                binding.tvDemoStats.setText("❌ Eroare de rețea în timpul reset-ului");
            }
        });
    }
    
    /**
     * Show detailed reset summary in dialog
     */
    private void showResetSummary(Map<String, Object> resetResult) {
        if (resetResult == null) return;
        
        StringBuilder summary = new StringBuilder("🎉 Sumarul Reset-ului:\n\n");
        
        for (Map.Entry<String, Object> entry : resetResult.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            
            // Skip technical fields
            if (key.equals("success") || key.equals("resetType") || key.equals("timestamp")) continue;
            
            // Format the display with Romanian translations
            String displayKey = translateResetKey(key);
            summary.append("• ").append(displayKey).append(": ").append(value).append("\n");
        }
        
        new AlertDialog.Builder(this)
            .setTitle("✅ Reset Finalizat")
            .setMessage(summary.toString())
            .setPositiveButton("OK", null)
            .show();
    }
    
    /**
     * Translate reset result keys to Romanian
     */
    private String translateResetKey(String key) {
        switch (key) {
            case "roomAssignmentsDeleted": return "Repartizări șterse";
            case "housingRequestsReset": return "Cereri resetate";
            case "roomsReset": return "Camere resetate";
            case "contractsDeleted": return "Contracte șterse";
            case "paymentsDeleted": return "Plăți șterse";
            case "proposalsDeleted": return "Propuneri șterse";
            case "batchesDeleted": return "Batchuri șterse";
            default:
                // Fallback to formatted English
                String displayKey = key.replaceAll("([A-Z])", " $1").toLowerCase();
                return displayKey.substring(0, 1).toUpperCase() + displayKey.substring(1);
        }
    }
    
    /**
     * Enable/disable reset buttons (for loading state)
     */
    private void setResetButtonsEnabled(boolean enabled) {
        binding.btnQuickReset.setEnabled(enabled);
        binding.btnAiReset.setEnabled(enabled);
        binding.btnFullReset.setEnabled(enabled);
        binding.btnRoomReset.setEnabled(enabled);
    }
    
    // ================== END RESETARE SISTEM METHODS ==================
    
    private void openManagementSections() {
        Log.d(TAG, "Opening ManagementSectionsActivity");
        Intent intent = new Intent(this, ManagementSectionsActivity.class);
        startActivity(intent);
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
