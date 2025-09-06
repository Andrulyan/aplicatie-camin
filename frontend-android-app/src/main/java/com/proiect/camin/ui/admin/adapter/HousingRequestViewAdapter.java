package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.HousingRequestDto;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HousingRequestViewAdapter extends RecyclerView.Adapter<HousingRequestViewAdapter.ViewHolder> {
    
    public interface OnRequestClickListener {
        void onRequestClick(HousingRequestDto request);
    }
    
    private List<HousingRequestDto> requests;
    private final OnRequestClickListener clickListener;
    
    public HousingRequestViewAdapter(List<HousingRequestDto> requests, OnRequestClickListener clickListener) {
        this.requests = requests;
        this.clickListener = clickListener;
    }
    
    public void updateData(List<HousingRequestDto> newRequests) {
        android.util.Log.d("HousingRequestAdapter", "📦 updateData() called with " + (newRequests != null ? newRequests.size() : "null") + " items");
        this.requests = newRequests;
        notifyDataSetChanged();
        android.util.Log.d("HousingRequestAdapter", "✅ notifyDataSetChanged() called");
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_housing_request_view, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HousingRequestDto request = requests.get(position);
        holder.bind(request, clickListener);
    }
    
    @Override
    public int getItemCount() {
        int count = requests != null ? requests.size() : 0;
        android.util.Log.d("HousingRequestAdapter", "📊 getItemCount() returning: " + count);
        return count;
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardView;
        private final TextView tvStudentName, tvStudentEmail, tvDormPrefs, tvRoomSize, tvCreatedAt;
        private final Chip chipStatus, chipRoommate;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvDormPrefs = itemView.findViewById(R.id.tvDormPrefs);
            tvRoomSize = itemView.findViewById(R.id.tvRoomSize);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            chipRoommate = itemView.findViewById(R.id.chipRoommate);
        }
        
        public void bind(HousingRequestDto request, OnRequestClickListener clickListener) {
            // Student info
            if (request.getStudentFullName() != null && !request.getStudentFullName().isEmpty()) {
                tvStudentName.setText(request.getStudentFullName());
            } else {
                tvStudentName.setText("Nume necunoscut");
            }
            
            if (request.getStudentEmail() != null) {
                tvStudentEmail.setText(request.getStudentEmail());
            } else {
                tvStudentEmail.setText("Email necunoscut");
            }
            
            // Dorm preferences
            StringBuilder dormPrefs = new StringBuilder("🏠 Preferințe: ");
            if (request.getDormPref1() != null) {
                dormPrefs.append(request.getDormPref1());
                if (request.getDormPref2() != null) {
                    dormPrefs.append(", ").append(request.getDormPref2());
                    if (request.getDormPref3() != null) {
                        dormPrefs.append(", ").append(request.getDormPref3());
                    }
                }
            } else {
                dormPrefs.append("Nespecificate");
            }
            tvDormPrefs.setText(dormPrefs.toString());
            
            // Room size preference
            if (request.getRoomSizePref() != null && request.getRoomSizePref() > 0) {
                tvRoomSize.setText("👥 Cameră preferată: " + request.getRoomSizePref() + " persoane");
                tvRoomSize.setVisibility(View.VISIBLE);
            } else {
                tvRoomSize.setVisibility(View.GONE);
            }
            
            // Created date
            if (request.getCreatedAt() != null) {
                tvCreatedAt.setText("📅 Cerere făcută pe: " + formatDateTime(request.getCreatedAt()));
            } else {
                tvCreatedAt.setText("📅 Data necunoscută");
            }
            
            // Status chip
            String status = request.getStatus() != null ? request.getStatus().toString() : "UNKNOWN";
            chipStatus.setText(getStatusDisplayName(status));
            setStatusChipColor(chipStatus, status);
            
            // Roommate choice indicator
            Boolean chooseOwnRoommate = request.getChooseOwnRoommate();
            if (chooseOwnRoommate == null || !chooseOwnRoommate) {
                chipRoommate.setText("Pentru AI");
                chipRoommate.setChipBackgroundColorResource(android.R.color.holo_blue_light);
                chipRoommate.setVisibility(View.VISIBLE);
            } else {
                chipRoommate.setText("Are coleg");
                chipRoommate.setChipBackgroundColorResource(android.R.color.holo_green_light);
                chipRoommate.setVisibility(View.VISIBLE);
            }
            
            // Click listener
            cardView.setOnClickListener(v -> clickListener.onRequestClick(request));
        }
        
        private String getStatusDisplayName(String status) {
            switch (status) {
                case "DRAFT": return "Ciornă";
                case "SUBMITTED": return "Trimisă";
                case "PROPOSED": return "Propusă";
                case "ASSIGNED": return "Repartizată";
                case "REJECTED": return "Respinsă";
                default: return status;
            }
        }
        
        private void setStatusChipColor(Chip chip, String status) {
            int colorRes;
            switch (status) {
                case "DRAFT":
                    colorRes = android.R.color.darker_gray;
                    break;
                case "SUBMITTED":
                    colorRes = android.R.color.holo_orange_light;
                    break;
                case "PROPOSED":
                    colorRes = android.R.color.holo_blue_light;
                    break;
                case "ASSIGNED":
                    colorRes = android.R.color.holo_green_light;
                    break;
                case "REJECTED":
                    colorRes = android.R.color.holo_red_light;
                    break;
                default:
                    colorRes = android.R.color.darker_gray;
                    break;
            }
            chip.setChipBackgroundColorResource(colorRes);
        }
        
        private String formatDate(String dateTimeStr) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
                Date date = inputFormat.parse(dateTimeStr);
                return outputFormat.format(date);
            } catch (Exception e) {
                // Fallback to original string
                return dateTimeStr;
            }
        }
        
        private String formatDateTime(String dateTimeString) {
            try {
                if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
                    return "Data necunoscută";
                }
                
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    LocalDateTime dateTime = LocalDateTime.parse(dateTimeString);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.getDefault());
                    return dateTime.format(formatter);
                } else {
                    // Fallback for older Android versions - just show the first part of the string
                    return dateTimeString.replace("T", " ").substring(0, Math.min(16, dateTimeString.length()));
                }
            } catch (Exception e) {
                return "Data invalidă";
            }
        }
    }
}
