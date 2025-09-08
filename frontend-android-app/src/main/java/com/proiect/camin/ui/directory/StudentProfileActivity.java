package com.proiect.camin.ui.directory;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityStudentProfileBinding;
import com.proiect.camin.model.dto.StudentProfileDto;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.network.StudentApi;
import com.proiect.camin.ui.chat.ChatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentProfileActivity extends AppCompatActivity {
    
    private static final String TAG = "StudentProfileActivity";
    private static final String EXTRA_STUDENT_ID = "extra_student_id";
    private static final String EXTRA_STUDENT_NAME = "extra_student_name";
    
    private ActivityStudentProfileBinding binding;
    private StudentApi studentApi;
    private Long studentId;
    private String studentName;
    
    public static Intent newIntent(Context context, Long studentId, String studentName) {
        Intent intent = new Intent(context, StudentProfileActivity.class);
        intent.putExtra(EXTRA_STUDENT_ID, studentId);
        intent.putExtra(EXTRA_STUDENT_NAME, studentName);
        return intent;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudentProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        extractExtras();
        setupToolbar();
        initializeServices();
        setupClickListeners();
        loadStudentProfile();
    }
    
    private void extractExtras() {
        studentId = getIntent().getLongExtra(EXTRA_STUDENT_ID, 0L);
        studentName = getIntent().getStringExtra(EXTRA_STUDENT_NAME);
        
        if (studentId == 0L) {
            Toast.makeText(this, "Eroare: ID student invalid", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(studentName != null ? studentName : "Profil student");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void initializeServices() {
        studentApi = RetrofitProvider.getStudentApi(this);
    }
    
    private void setupClickListeners() {
        binding.btnSendMessage.setOnClickListener(v -> {
            showPrivateMessageOptions();
        });
        
        binding.swipeRefresh.setOnRefreshListener(this::loadStudentProfile);
    }
    
    private void loadStudentProfile() {
        binding.swipeRefresh.setRefreshing(true);
        binding.errorLayout.setVisibility(View.GONE);
        binding.contentLayout.setVisibility(View.GONE);
        
        Call<StudentProfileDto> call = studentApi.getStudentProfile(studentId);
        call.enqueue(new Callback<StudentProfileDto>() {
            @Override
            public void onResponse(@NonNull Call<StudentProfileDto> call, 
                                 @NonNull Response<StudentProfileDto> response) {
                binding.swipeRefresh.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    displayProfile(response.body());
                } else {
                    Log.e(TAG, "Failed to load student profile: " + response.code());
                    showError("Nu s-a putut încărca profilul studentului");
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<StudentProfileDto> call, @NonNull Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Network error loading student profile", t);
                showError("Eroare de conexiune");
            }
        });
    }
    
    private void displayProfile(StudentProfileDto profile) {
        binding.contentLayout.setVisibility(View.VISIBLE);
        
        // Basic info
        binding.tvStudentName.setText(profile.getFullName());
        binding.tvAcademicInfo.setText(profile.getAcademicInfo());
        
        // Dorm and room info
        binding.tvDormRoomInfo.setText(profile.getDormRoomInfo());
        
        // Gender icon
        if ("M".equals(profile.getGender())) {
            binding.ivGenderIcon.setImageResource(R.drawable.ic_male);
            binding.ivGenderIcon.setContentDescription("Masculin");
        } else if ("F".equals(profile.getGender())) {
            binding.ivGenderIcon.setImageResource(R.drawable.ic_female);
            binding.ivGenderIcon.setContentDescription("Feminin");
        }
        
        // Member since (simplified)
        if (profile.getMemberSince() != null && !profile.getMemberSince().isEmpty()) {
            binding.tvMemberSince.setText("Membru din " + profile.getMemberSince().substring(0, 10));
            binding.tvMemberSince.setVisibility(View.VISIBLE);
        } else {
            binding.tvMemberSince.setVisibility(View.GONE);
        }
        
        // Assignment status
        if (profile.isHasActiveAssignment()) {
            binding.chipAssignmentStatus.setText("Cazat");
            binding.chipAssignmentStatus.setChipBackgroundColorResource(R.color.success);
        } else {
            binding.chipAssignmentStatus.setText("Necazat");
            binding.chipAssignmentStatus.setChipBackgroundColorResource(R.color.warning_color);
        }
    }
    
    private void showError(String message) {
        binding.errorLayout.setVisibility(View.VISIBLE);
        binding.tvErrorMessage.setText(message);
        binding.btnRetry.setOnClickListener(v -> loadStudentProfile());
    }
    
    private void showPrivateMessageOptions() {
        // TODO: Implement DM functionality from package 3
        // For now, show placeholder since backend only allows roommate chats
        Toast.makeText(this, 
            "Funcționalitate în dezvoltare: Mesaj privat\n" +
            "Momentan doar roommates pot să comunice", 
            Toast.LENGTH_LONG).show();
        
        // Future implementation:
        // 1. Check if DM conversation exists
        // 2. If exists, open ChatActivity with conversationId
        // 3. If not, create new conversation and open ChatActivity
        // 4. Use endpoints from package 3 DM system
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
