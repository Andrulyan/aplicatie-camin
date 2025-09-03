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

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityAdminDashboardBinding;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.fragments.LatestItemsFragment;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {
    private static final String TAG = "AdminDashboardActivity";
    
    private ActivityAdminDashboardBinding binding;
    private AdminService adminService;
    private KpiCardsAdapter kpiAdapter;
    private LatestItemsPagerAdapter pagerAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        adminService = new AdminService(this);
        
        setupToolbar();
        setupViews();
        setupSwipeRefresh();
        loadDashboardData();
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
        binding.btnImportCsv.setOnClickListener(v -> showFeatureNotImplemented("Import CSV"));
        binding.btnCreateEvent.setOnClickListener(v -> showFeatureNotImplemented("Creeaza Eveniment"));
        binding.btnRunAi.setOnClickListener(v -> showFeatureNotImplemented("Rulare AI"));
    }
    
    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(this::loadDashboardData);
        binding.swipeRefreshLayout.setColorSchemeResources(
                R.color.primary_color,
                R.color.secondary_color
        );
    }
    
    private void loadDashboardData() {
        Log.d(TAG, "Loading dashboard data");
        showLoading(true);
        
        adminService.getDashboard(new AdminService.AdminCallback<AdminDashboardDto>() {
            @Override
            public void onSuccess(AdminDashboardDto dashboard) {
                Log.d(TAG, "Dashboard data loaded successfully");
                runOnUiThread(() -> {
                    showLoading(false);
                    updateUI(dashboard);
                });
            }
            
            @Override
            public void onError(String error) {
                Log.e(TAG, "Error loading dashboard data: " + error);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError(error);
                });
            }
        });
    }
    
    private void updateUI(AdminDashboardDto dashboard) {
        // Update KPI cards
        List<KpiCardsAdapter.KpiCard> kpiCards = createKpiCards(dashboard);
        kpiAdapter.updateData(kpiCards);
        
        // Update latest items
        pagerAdapter.updateData(dashboard.getLatest());
        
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
        binding.tvError.setText("Eroare la incarcarea datelor: " + error);
        binding.tvError.setVisibility(View.VISIBLE);
    }
    
    private void showFeatureNotImplemented(String featureName) {
        Toast.makeText(this, featureName + " va fi implementata in curand", Toast.LENGTH_SHORT).show();
        // TODO: Implement these features in future iterations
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
        private AdminDashboardDto.LatestItems latestItems;
        
        public LatestItemsPagerAdapter(FragmentActivity activity) {
            super(activity);
        }
        
        public void updateData(AdminDashboardDto.LatestItems latestItems) {
            this.latestItems = latestItems;
            notifyDataSetChanged();
        }
        
        @Override
        public Fragment createFragment(int position) {
            if (latestItems == null) {
                return LatestItemsFragment.newInstance(new ArrayList<>(), position);
            }
            
            switch (position) {
                case 0:
                    return LatestItemsFragment.newInstance(latestItems.getRequests(), LatestItemsAdapter.REQUEST_TYPE);
                case 1:
                    return LatestItemsFragment.newInstance(latestItems.getTickets(), LatestItemsAdapter.TICKET_TYPE);
                case 2:
                    return LatestItemsFragment.newInstance(latestItems.getOverduePayments(), LatestItemsAdapter.PAYMENT_TYPE);
                case 3:
                    return LatestItemsFragment.newInstance(latestItems.getUpcomingEvents(), LatestItemsAdapter.EVENT_TYPE);
                default:
                    return LatestItemsFragment.newInstance(new ArrayList<>(), position);
            }
        }
        
        @Override
        public int getItemCount() {
            return 4; // 4 tabs: Requests, Tickets, Payments, Events
        }
    }
}
