package com.proiect.camin.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import androidx.viewpager2.widget.ViewPager2;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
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
    private LatestItemsPagerAdapter pagerAdapter;
    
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
        
        // Setup ViewPager for latest items
        pagerAdapter = new LatestItemsPagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);
        
        // Setup tabs
        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0: tab.setText("Cereri"); break;
                        case 1: tab.setText("Tichete"); break;
                        case 2: tab.setText("Plati Restante"); break;
                        case 3: tab.setText("Evenimente"); break;
                    }
                }).attach();
        
        // Setup quick action buttons
        binding.btnImportCsv.setOnClickListener(v -> startImportCsv());
        binding.btnCreateEvent.setOnClickListener(v -> startCreateEvent());
        binding.btnRunAi.setOnClickListener(v -> startAiAssignment());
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
    
    // ViewPager adapter for latest items tabs
    private static class LatestItemsPagerAdapter extends FragmentStateAdapter {
        
        public LatestItemsPagerAdapter(FragmentActivity activity) {
            super(activity);
        }
        
        @Override
        public Fragment createFragment(int position) {
            // Each fragment will get data directly from shared ViewModel
            switch (position) {
                case 0:
                    return LatestItemsFragment.newInstance(LatestItemsAdapter.REQUEST_TYPE);
                case 1:
                    return LatestItemsFragment.newInstance(LatestItemsAdapter.TICKET_TYPE);
                case 2:
                    return LatestItemsFragment.newInstance(LatestItemsAdapter.PAYMENT_TYPE);
                case 3:
                    return LatestItemsFragment.newInstance(LatestItemsAdapter.EVENT_TYPE);
                default:
                    return LatestItemsFragment.newInstance(LatestItemsAdapter.REQUEST_TYPE);
            }
        }
        
        @Override
        public int getItemCount() {
            return 4; // 4 tabs: Requests, Tickets, Payments, Events
        }
    }
}
