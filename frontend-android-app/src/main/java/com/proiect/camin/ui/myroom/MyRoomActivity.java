package com.proiect.camin.ui.myroom;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityMyRoomBinding;
import com.proiect.camin.ui.myroom.adapter.RoommatesAdapter;

public class MyRoomActivity extends AppCompatActivity {
    
    private static final String TAG = "MyRoomActivity";
    
    private ActivityMyRoomBinding binding;
    private MyRoomViewModel viewModel;
    private RoommatesAdapter adapter;
    
    // Polling mechanism (30-45 seconds random interval, only until allocated)
    private Handler pollHandler = new Handler(Looper.getMainLooper());
    private boolean hasActiveRoom = false;
    private Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            // Only poll if student is not allocated yet
            if (!hasActiveRoom) {
                android.util.Log.d(TAG, "Auto-refreshing MyRoom (30-45s poll until allocated)");
                viewModel.loadCurrentRoom();
                // Random interval between 30-45 seconds
                int randomInterval = 30000 + (int) (Math.random() * 15000); // 30000-45000ms
                pollHandler.postDelayed(this, randomInterval);
            } else {
                android.util.Log.d(TAG, "Student allocated - stopped polling");
            }
        }
    };
    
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
        startPolling();
    }
    
    private void setupActionBar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Camera mea");
        }
    }
    
    private void setupRecyclerView() {
        adapter = new RoommatesAdapter(this::openChatWithRoommate);
        binding.recyclerViewRoommates.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewRoommates.setAdapter(adapter);
    }
    
    private void openChatWithRoommate(RoomAssignmentDetailsDto.RoommateDto roommate) {
        // 💬 OPEN REAL CHAT ACTIVITY
        RoomAssignmentDetailsDto roomDetails = viewModel.getRoomDetails().getValue();
        if (roomDetails == null) {
            Toast.makeText(this, "Nu pot încărca informațiile camerei", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Navigate to ChatActivity
        android.content.Intent chatIntent = com.proiect.camin.ui.chat.ChatActivity.newIntent(
                this,
                roommate.getStudentId(),
                roommate.getStudentName(),
                roomDetails.getRoomId()
        );
        
        startActivity(chatIntent);
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MyRoomViewModel.class);
    }
    
    private void setupClickListeners() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.loadCurrentRoom();
        });
        
        binding.btnRequestChange.setOnClickListener(v -> {
            Toast.makeText(this, "🚀 Schimbă camera - în curând!", Toast.LENGTH_SHORT).show();
        });
        
        binding.btnReportIssue.setOnClickListener(v -> {
            Toast.makeText(this, "🛠️ Raportează problemă - în curând!", Toast.LENGTH_SHORT).show();
        });
        
        binding.btnRoomServices.setOnClickListener(v -> {
            Toast.makeText(this, "🏠 Servicii cameră - în curând!", Toast.LENGTH_SHORT).show();
        });
    }
    
    private void observeViewModel() {
        viewModel.getRoomDetails().observe(this, roomDetails -> {
            if (roomDetails != null) {
                updateRoomInfo(roomDetails);
                adapter.submitList(roomDetails.getRoommates());
                binding.contentLayout.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
                
                // Student has room assignment - stop polling
                if (!hasActiveRoom) {
                    hasActiveRoom = true;
                    android.util.Log.d(TAG, "Student got allocated - stopping polling");
                    stopPolling();
                }
                
                updateLastUpdateTimestamp();
            } else {
                // No room assignment - ensure polling continues (if not already allocated)
                hasActiveRoom = false;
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
                    // No room assignment - continue polling
                    hasActiveRoom = false;
                } else {
                    Toast.makeText(this, "❌ " + error, Toast.LENGTH_SHORT).show();
                }
                updateLastUpdateTimestamp(); // Update timestamp even on error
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
    
    private void startPolling() {
        int initialDelay = 30000 + (int) (Math.random() * 15000); // 30-45s initial delay
        pollHandler.postDelayed(pollRunnable, initialDelay);
        android.util.Log.d(TAG, "Started 30-45s polling for MyRoom (until allocated)");
    }

    private void stopPolling() {
        pollHandler.removeCallbacks(pollRunnable);
        android.util.Log.d(TAG, "Stopped MyRoom polling");
    }

    private void updateLastUpdateTimestamp() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        String currentTime = timeFormat.format(new Date());
        binding.tvLastUpdate.setText("Ultima actualizare: " + currentTime);
        binding.tvLastUpdate.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopPolling(); // Clean up polling when activity is destroyed
        binding = null;
    }
}
