package com.proiect.camin.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.lifecycle.ViewModelProvider;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityAdminDashboardBinding;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.fragments.LatestItemsFragment;
import com.proiect.camin.data.TokenStore;

import java.util.ArrayList;
import java.util.List;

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
