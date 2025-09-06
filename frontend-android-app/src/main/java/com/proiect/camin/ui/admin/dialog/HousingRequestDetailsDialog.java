package com.proiect.camin.ui.admin.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.HousingRequestDto;

public class HousingRequestDetailsDialog extends Dialog {
    
    private HousingRequestDto request;
    
    public HousingRequestDetailsDialog(@NonNull Context context, HousingRequestDto request) {
        super(context);
        this.request = request;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_housing_request_details);
        
        setupViews();
        populateData();
    }
    
    private void setupViews() {
        Button btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> dismiss());
    }
    
    private void populateData() {
        TextView tvStudentName = findViewById(R.id.tvStudentName);
        TextView tvStudentEmail = findViewById(R.id.tvStudentEmail);
        TextView tvDormPrefs = findViewById(R.id.tvDormPrefs);
        TextView tvRoomSize = findViewById(R.id.tvRoomSize);
        TextView tvStatus = findViewById(R.id.tvStatus);
        TextView tvCreatedAt = findViewById(R.id.tvCreatedAt);
        
        tvStudentName.setText(request.getStudentFullName() != null ? 
            request.getStudentFullName() : "Student necunoscut");
        tvStudentEmail.setText(request.getStudentEmail());
        
        // Build preferences
        StringBuilder prefs = new StringBuilder();
        if (request.getDormPref1() != null) prefs.append("1. ").append(request.getDormPref1()).append("\n");
        if (request.getDormPref2() != null) prefs.append("2. ").append(request.getDormPref2()).append("\n");
        if (request.getDormPref3() != null) prefs.append("3. ").append(request.getDormPref3());
        tvDormPrefs.setText(prefs.toString());
        
        tvRoomSize.setText(request.getRoomSizePref() != null ? 
            request.getRoomSizePref() + " persoane" : "Necunoscută");
        
        tvStatus.setText(request.getStatus() != null ? request.getStatus() : "NECUNOSCUT");
        
        if (request.getCreatedAt() != null) {
            tvCreatedAt.setText(request.getCreatedAt().toString());
        } else {
            tvCreatedAt.setText("Data necunoscută");
        }
    }
}
