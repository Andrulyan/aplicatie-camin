package com.proiect.camin.ui.myroom;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityMyRoomBinding;
import com.proiect.camin.ui.myroom.adapter.RoommatesAdapter;

public class MyRoomActivity extends AppCompatActivity {
    
    private ActivityMyRoomBinding binding;
    private MyRoomViewModel viewModel;
    private RoommatesAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyRoomBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupActionBar();
        setupRecyclerView();
        setupViewModel();
        setupClickListeners();
        observeViewModel();
        
        viewModel.loadCurrentRoom();
    }
    
    private void setupActionBar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Camera mea");
        }
    }
    
    private void setupRecyclerView() {
        adapter = new RoommatesAdapter();
        binding.recyclerViewRoommates.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewRoommates.setAdapter(adapter);
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MyRoomViewModel.class);
    }
    
    private void setupClickListeners() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.loadCurrentRoom();
        });
        
        binding.btnRequestChange.setOnClickListener(v -> {
            Toast.makeText(this, "Funcționalitate în dezvoltare", Toast.LENGTH_SHORT).show();
        });
        
        binding.btnReportIssue.setOnClickListener(v -> {
            Toast.makeText(this, "Funcționalitate în dezvoltare", Toast.LENGTH_SHORT).show();
        });
        
        binding.btnRoomServices.setOnClickListener(v -> {
            Toast.makeText(this, "Funcționalitate în dezvoltare", Toast.LENGTH_SHORT).show();
        });
    }
    
    private void observeViewModel() {
        viewModel.getRoomDetails().observe(this, roomDetails -> {
            if (roomDetails != null) {
                updateRoomInfo(roomDetails);
                adapter.submitList(roomDetails.getRoommates());
                binding.contentLayout.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
            }
        });
        
        viewModel.getLoading().observe(this, loading -> {
            binding.swipeRefreshLayout.setRefreshing(loading);
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });
        
        viewModel.getError().observe(this, error -> {
            if (error != null) {
                if (error.contains("No active room assignment")) {
                    binding.contentLayout.setVisibility(View.GONE);
                    binding.emptyView.setVisibility(View.VISIBLE);
                } else {
                    Toast.makeText(this, "Eroare: " + error, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
    
    private void updateRoomInfo(RoomAssignmentDetailsDto roomDetails) {
        binding.textRoomNumber.setText("Camera " + roomDetails.getRoomNumber());
        binding.textDormName.setText(roomDetails.getDormName());
        
        // Display dorm address if available
        if (roomDetails.getDormAddress() != null && !roomDetails.getDormAddress().isEmpty()) {
            binding.textDormAddress.setText(roomDetails.getDormAddress());
            binding.textDormAddress.setVisibility(View.VISIBLE);
        } else {
            binding.textDormAddress.setVisibility(View.GONE);
        }
        
        binding.textRoomType.setText(getRoomTypeText(roomDetails.getRoomType()));
        binding.textFloor.setText("Etajul " + roomDetails.getFloor());
        binding.textCapacity.setText(roomDetails.getBedsOccupied() + "/" + roomDetails.getCapacity() + " locuri ocupate");
        
        // Room features
        binding.chipBathroom.setVisibility(roomDetails.getHasBathroom() ? View.VISIBLE : View.GONE);
        binding.chipKitchen.setVisibility(roomDetails.getHasKitchen() ? View.VISIBLE : View.GONE);
        
        // Bathroom type
        if (roomDetails.getBathroomType() != null) {
            binding.chipBathroomType.setText(getBathroomTypeText(roomDetails.getBathroomType()));
            binding.chipBathroomType.setVisibility(View.VISIBLE);
        } else {
            binding.chipBathroomType.setVisibility(View.GONE);
        }
        
        // Assignment period
        String period = "Din " + roomDetails.getFromDate().toString();
        if (roomDetails.getToDate() != null) {
            period += " până la " + roomDetails.getToDate().toString();
        }
        binding.textAssignmentPeriod.setText(period);
        
        // Monthly rent
        if (roomDetails.getMonthlyRent() != null) {
            binding.textMonthlyRent.setText("Chirie: " + roomDetails.getMonthlyRent() + " lei/lună");
        }
    }
    
    private String getRoomTypeText(String roomType) {
        switch (roomType) {
            case "SINGLE": return "Camera individuală";
            case "DOUBLE": return "Camera dublă";
            case "TRIPLE": return "Camera triplă";
            case "QUAD": return "Camera cvadruplă";
            default: return roomType;
        }
    }
    
    private String getBathroomTypeText(String bathroomType) {
        switch (bathroomType) {
            case "PRIVATE": return "Baie proprie";
            case "SHARED_FLOOR": return "Baie comună etaj";
            case "SHARED_WING": return "Baie comună sectie";
            case "NONE": return "Fără baie";
            default: return bathroomType;
        }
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
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
