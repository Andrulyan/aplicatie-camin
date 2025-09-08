package com.proiect.camin.ui.housingrequest;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.HousingRequestDto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HousingRequestAdapter extends RecyclerView.Adapter<HousingRequestAdapter.ViewHolder> {
    
    private List<HousingRequestDto> requests = new ArrayList<>();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public void setRequests(List<HousingRequestDto> requests) {
        this.requests.clear();
        this.requests.addAll(requests);
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_housing_request, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HousingRequestDto request = requests.get(position);
        holder.bind(request);
    }
    
    @Override
    public int getItemCount() {
        return requests.size();
    }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvStatus;
        private TextView tvDormPrefs;
        private TextView tvRoomSize;
        private TextView tvDate;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDormPrefs = itemView.findViewById(R.id.tvDormPrefs);
            tvRoomSize = itemView.findViewById(R.id.tvRoomSize);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
        
        public void bind(HousingRequestDto request) {
            tvStatus.setText(request.getStatusDisplay());
            
            String dormPrefs = String.format("Cămine: %s, %s, %s", 
                    request.getDormPref1() != null ? request.getDormPref1() : "-",
                    request.getDormPref2() != null ? request.getDormPref2() : "-",
                    request.getDormPref3() != null ? request.getDormPref3() : "-");
            tvDormPrefs.setText(dormPrefs);
            
            tvRoomSize.setText(String.format("Capacitate: %d persoane", 
                    request.getRoomSizePref() != null ? request.getRoomSizePref() : 0));
            
            // 🔧 FIX: Show updated date instead of created date to reflect modifications
            if (request.getUpdatedAt() != null) {
                tvDate.setText(formatDateTime(request.getUpdatedAt()));
            } else if (request.getCreatedAt() != null) {
                tvDate.setText(formatDateTime(request.getCreatedAt()));
            } else {
                tvDate.setText("Data necunoscută");
            }
            
            // Set status color
            int statusColor = getStatusColor(request.getStatus());
            tvStatus.setTextColor(statusColor);
        }
        
        private int getStatusColor(String status) {
            if (status == null) return itemView.getContext().getColor(R.color.text_secondary);
            
            switch (status.toUpperCase()) {
                case "DRAFT":
                    return itemView.getContext().getColor(R.color.warning_color);
                case "SUBMITTED":
                    return itemView.getContext().getColor(R.color.info_color);
                case "PROPOSED":
                    return itemView.getContext().getColor(R.color.info_color);
                case "ASSIGNED":
                    return itemView.getContext().getColor(R.color.success_color);
                case "REJECTED":
                    return itemView.getContext().getColor(R.color.error_color);
                default:
                    return itemView.getContext().getColor(R.color.text_secondary);
            }
        }
        
        private String formatDateTime(String dateTimeString) {
            try {
                if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
                    return "Data necunoscută";
                }
                
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    LocalDateTime dateTime = LocalDateTime.parse(dateTimeString);
                    return dateTime.format(DATE_FORMATTER);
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
