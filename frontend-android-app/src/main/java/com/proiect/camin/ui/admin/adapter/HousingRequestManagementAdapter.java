package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.HousingRequestDto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HousingRequestManagementAdapter extends RecyclerView.Adapter<HousingRequestManagementAdapter.RequestViewHolder> {
    
    private List<HousingRequestDto> requests;
    private OnRequestActionListener listener;
    
    public interface OnRequestActionListener {
        void onRequestAction(HousingRequestDto request, String action);
    }
    
    public HousingRequestManagementAdapter(List<HousingRequestDto> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_housing_request_management, parent, false);
        return new RequestViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        HousingRequestDto request = requests.get(position);
        holder.bind(request);
    }
    
    @Override
    public int getItemCount() {
        return requests != null ? requests.size() : 0;
    }
    
    public void updateData(List<HousingRequestDto> newRequests) {
        this.requests = newRequests;
        notifyDataSetChanged();
    }
    
    class RequestViewHolder extends RecyclerView.ViewHolder {
        private TextView tvStudentName;
        private TextView tvStudentEmail;
        private TextView tvDormPrefs;
        private TextView tvCreatedAt;
        private TextView tvRoomSize;
        private Button btnApprove;
        private Button btnReject;
        private Button btnDetails;
        
        RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvDormPrefs = itemView.findViewById(R.id.tvDormPrefs);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
            tvRoomSize = itemView.findViewById(R.id.tvRoomSize);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnDetails = itemView.findViewById(R.id.btnDetails);
        }
        
        void bind(HousingRequestDto request) {
            tvStudentName.setText(request.getStudentFullName() != null ? 
                request.getStudentFullName() : "Student necunoscut");
            tvStudentEmail.setText(request.getStudentEmail());
            
            // Build preferences string
            StringBuilder prefs = new StringBuilder("Preferințe: ");
            if (request.getDormPref1() != null) prefs.append(request.getDormPref1());
            if (request.getDormPref2() != null) prefs.append(", ").append(request.getDormPref2());
            if (request.getDormPref3() != null) prefs.append(", ").append(request.getDormPref3());
            tvDormPrefs.setText(prefs.toString());
            
            // Format creation date
            if (request.getCreatedAt() != null) {
                SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault());
                tvCreatedAt.setText("Trimis: " + formatter.format(new Date()));
            } else {
                tvCreatedAt.setText("Trimis: Data necunoscută");
            }
            
            // Room size preference
            tvRoomSize.setText("Capacitate dorită: " + 
                (request.getRoomSizePref() != null ? request.getRoomSizePref() + " persoane" : "Necunoscută"));
            
            // Button listeners
            btnApprove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRequestAction(request, "approve");
                }
            });
            
            btnReject.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRequestAction(request, "reject");
                }
            });
            
            btnDetails.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRequestAction(request, "view_details");
                }
            });
        }
    }
}
