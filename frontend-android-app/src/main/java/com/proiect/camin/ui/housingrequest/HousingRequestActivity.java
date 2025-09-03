package com.proiect.camin.ui.housingrequest;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.snackbar.Snackbar;
import com.proiect.camin.R;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.databinding.ActivityHousingRequestBinding;
import com.proiect.camin.model.dto.HousingRequestDto;
import com.proiect.camin.model.dto.HousingRequestCreateDto;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.StudentApi;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class HousingRequestActivity extends AppCompatActivity {
    private static final String TAG = "HousingRequestActivity";
    
    private ActivityHousingRequestBinding binding;
    private StudentApi studentApi;
    private TokenStore tokenStore;
    private HousingRequestAdapter adapter;
    
    private HousingRequestDto currentRequest;
    private boolean isEditMode = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHousingRequestBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        tokenStore = TokenStore.getInstance(this);
        studentApi = RetrofitProvider.get(this).create(StudentApi.class);
        
        setupToolbar();
        setupRecyclerView();
        setupButtons();
        loadHousingRequests();
    }
    
    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
    }
    
    private void setupRecyclerView() {
        adapter = new HousingRequestAdapter();
        binding.recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewHistory.setAdapter(adapter);
    }
    
    private void setupButtons() {
        binding.btnSubmit.setOnClickListener(v -> {
            if (isEditMode) {
                updateRequest();
            } else {
                createRequest();
            }
        });
        
        binding.btnEditRequest.setOnClickListener(v -> enterEditMode());
    }
    
    private void loadHousingRequests() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("ID utilizator invalid");
            return;
        }
        
        showLoading(true);
        studentApi.getHousingRequests(studentId).enqueue(new Callback<List<HousingRequestDto>>() {
            @Override
            public void onResponse(Call<List<HousingRequestDto>> call, Response<List<HousingRequestDto>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    handleHousingRequestsLoaded(response.body());
                } else {
                    Log.e(TAG, "Failed to load housing requests: " + response.code());
                    showError("Nu s-au putut încărca cererile de cazare");
                }
            }
            
            @Override
            public void onFailure(Call<List<HousingRequestDto>> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Error loading housing requests", t);
                showError("Eroare la încărcarea cererilor: " + t.getMessage());
            }
        });
    }
    
    private void handleHousingRequestsLoaded(List<HousingRequestDto> requests) {
        if (requests.isEmpty()) {
            // No requests - show creation form
            showCreationForm();
        } else {
            // Has requests - find current active request
            currentRequest = findActiveRequest(requests);
            if (currentRequest != null) {
                showCurrentRequestStatus();
            } else {
                showCreationForm();
            }
            
            // Show history
            adapter.setRequests(requests);
            binding.cardHistory.setVisibility(View.VISIBLE);
        }
    }
    
    private HousingRequestDto findActiveRequest(List<HousingRequestDto> requests) {
        // Find the most recent request that's not REJECTED
        return requests.stream()
                .filter(r -> !"REJECTED".equals(r.getStatus()))
                .findFirst()
                .orElse(null);
    }
    
    private void showCurrentRequestStatus() {
        binding.cardCurrentStatus.setVisibility(View.VISIBLE);
        binding.cardRequestForm.setVisibility(View.GONE);
        
        String statusText = "Status: " + currentRequest.getStatusDisplay();
        binding.tvCurrentStatus.setText(statusText);
        
        String details = String.format("Cămin: %s, %s, %s\nCapacitate: %d persoane",
                currentRequest.getDormPref1() != null ? currentRequest.getDormPref1() : "N/A",
                currentRequest.getDormPref2() != null ? currentRequest.getDormPref2() : "N/A", 
                currentRequest.getDormPref3() != null ? currentRequest.getDormPref3() : "N/A",
                currentRequest.getRoomSizePref() != null ? currentRequest.getRoomSizePref() : 0);
        binding.tvCurrentDetails.setText(details);
        
        // Only allow editing if status allows it
        boolean canEdit = "SUBMITTED".equals(currentRequest.getStatus()) || "DRAFT".equals(currentRequest.getStatus());
        binding.btnEditRequest.setVisibility(canEdit ? View.VISIBLE : View.GONE);
    }
    
    private void showCreationForm() {
        binding.cardCurrentStatus.setVisibility(View.GONE);
        binding.cardRequestForm.setVisibility(View.VISIBLE);
        binding.tvFormTitle.setText("Cerere noua de cazare");
        binding.btnSubmit.setText("Trimite cererea");
        isEditMode = false;
    }
    
    private void enterEditMode() {
        binding.cardCurrentStatus.setVisibility(View.GONE);
        binding.cardRequestForm.setVisibility(View.VISIBLE);
        binding.tvFormTitle.setText("Modifica cererea de cazare");
        binding.btnSubmit.setText("Actualizeaza cererea");
        isEditMode = true;
        
        // Populate form with current request data
        if (currentRequest != null) {
            binding.etDormPref1.setText(currentRequest.getDormPref1());
            binding.etDormPref2.setText(currentRequest.getDormPref2());
            binding.etDormPref3.setText(currentRequest.getDormPref3());
            binding.sliderRoomSize.setValue(currentRequest.getRoomSizePref() != null ? currentRequest.getRoomSizePref() : 2);
            binding.etMedicalNote.setText(currentRequest.getMedicalNote());
        }
    }
    
    private void createRequest() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            showError("ID utilizator invalid");
            return;
        }
        
        HousingRequestCreateDto request = createRequestFromForm();
        if (!request.isValid()) {
            showError("Primul cămin și capacitatea camerei sunt obligatorii");
            return;
        }
        
        showLoading(true);
        studentApi.createHousingRequest(studentId, request).enqueue(new Callback<HousingRequestDto>() {
            @Override
            public void onResponse(Call<HousingRequestDto> call, Response<HousingRequestDto> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    showSuccess("Cererea de cazare a fost trimisă cu succes");
                    loadHousingRequests(); // Refresh the list
                } else {
                    Log.e(TAG, "Failed to create housing request: " + response.code());
                    showError("Nu s-a putut trimite cererea de cazare");
                }
            }
            
            @Override
            public void onFailure(Call<HousingRequestDto> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Error creating housing request", t);
                showError("Eroare la trimiterea cererii: " + t.getMessage());
            }
        });
    }
    
    private void updateRequest() {
        Long studentId = tokenStore.getUserId();
        if (studentId == null || currentRequest == null) {
            showError("Date invalide pentru actualizare");
            return;
        }
        
        HousingRequestCreateDto request = createRequestFromForm();
        if (!request.isValid()) {
            showError("Primul cămin și capacitatea camerei sunt obligatorii");
            return;
        }
        
        showLoading(true);
        studentApi.updateHousingRequest(studentId, currentRequest.getId(), request).enqueue(new Callback<HousingRequestDto>() {
            @Override
            public void onResponse(Call<HousingRequestDto> call, Response<HousingRequestDto> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    showSuccess("Cererea de cazare a fost actualizată cu succes");
                    isEditMode = false;
                    loadHousingRequests(); // Refresh the list
                } else {
                    Log.e(TAG, "Failed to update housing request: " + response.code());
                    showError("Nu s-a putut actualiza cererea de cazare");
                }
            }
            
            @Override
            public void onFailure(Call<HousingRequestDto> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Error updating housing request", t);
                showError("Eroare la actualizarea cererii: " + t.getMessage());
            }
        });
    }
    
    private HousingRequestCreateDto createRequestFromForm() {
        String dormPref1 = binding.etDormPref1.getText().toString().trim();
        String dormPref2 = binding.etDormPref2.getText().toString().trim();
        String dormPref3 = binding.etDormPref3.getText().toString().trim();
        Integer roomSize = (int) binding.sliderRoomSize.getValue();
        String medicalNote = binding.etMedicalNote.getText().toString().trim();
        
        return new HousingRequestCreateDto(
                TextUtils.isEmpty(dormPref1) ? null : dormPref1,
                TextUtils.isEmpty(dormPref2) ? null : dormPref2,
                TextUtils.isEmpty(dormPref3) ? null : dormPref3,
                roomSize,
                TextUtils.isEmpty(medicalNote) ? null : medicalNote
        );
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnSubmit.setEnabled(!show);
        binding.btnEditRequest.setEnabled(!show);
    }
    
    private void showError(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
    }
    
    private void showSuccess(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT)
                .setBackgroundTint(getColor(R.color.success_color))
                .show();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
