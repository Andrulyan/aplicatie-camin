package com.proiect.camin.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.AiBatchDto;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class AiBatchesAdapter extends RecyclerView.Adapter<AiBatchesAdapter.BatchViewHolder> {
    private List<AiBatchDto> batches;
    private OnBatchClickListener listener;
    
    public interface OnBatchClickListener {
        void onBatchClick(AiBatchDto batch);
    }
    
    public AiBatchesAdapter(List<AiBatchDto> batches, OnBatchClickListener listener) {
        this.batches = batches;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public BatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_ai_batch, parent, false);
        return new BatchViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull BatchViewHolder holder, int position) {
        AiBatchDto batch = batches.get(position);
        holder.bind(batch);
    }
    
    @Override
    public int getItemCount() {
        return batches.size();
    }
    
    public void updateData(List<AiBatchDto> newBatches) {
        this.batches = newBatches;
        notifyDataSetChanged();
    }
    
    class BatchViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvBatchId;
        private final TextView tvDormGender;
        private final TextView tvProposals;
        private final TextView tvCreatedAt;
        private final Chip chipStatus;
        
        public BatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBatchId = itemView.findViewById(R.id.tvBatchId);
            tvDormGender = itemView.findViewById(R.id.tvDormGender);
            tvProposals = itemView.findViewById(R.id.tvProposals);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBatchClick(batches.get(getAdapterPosition()));
                }
            });
        }
        
        public void bind(AiBatchDto batch) {
            tvBatchId.setText("Batch #" + batch.getId());
            tvDormGender.setText(batch.getDormId() + " - " + 
                (batch.getGender().equals("MALE") ? "Masculin" : "Feminin"));
            
            String proposalsText = batch.getProposalCount() + " propuneri";
            if (batch.getAcceptedCount() != null && batch.getAcceptedCount() > 0) {
                proposalsText += " (" + batch.getAcceptedCount() + " acceptate)";
            }
            tvProposals.setText(proposalsText);
            
            if (batch.getCreatedAt() != null) {
                // Convert LocalDateTime to compatible format for API 24+
                try {
                    // Use string representation and parse manually to avoid API 26+ requirement
                    String dateTimeStr = batch.getCreatedAt().toString();
                    String dateStr = formatDateTime(dateTimeStr);
                    tvCreatedAt.setText(dateStr);
                } catch (Exception e) {
                    tvCreatedAt.setText("Data necunoscută");
                }
            }
            
            chipStatus.setText(batch.getStatus());
            
            // Set chip color based on status
            switch (batch.getStatus()) {
                case "PENDING":
                    chipStatus.setChipBackgroundColorResource(R.color.warning_color);
                    break;
                case "COMPLETED":
                    chipStatus.setChipBackgroundColorResource(R.color.success_color);
                    break;
                case "COMMITTED":
                    chipStatus.setChipBackgroundColorResource(R.color.info_color);
                    break;
                default:
                    chipStatus.setChipBackgroundColorResource(R.color.primary_color);
                    break;
            }
        }
    }
    
    // Helper method to format LocalDateTime string for API 24+ compatibility
    private String formatDateTime(String dateTimeStr) {
        try {
            // Parse ISO format like "2024-01-15T14:30:00"
            if (dateTimeStr.contains("T")) {
                String[] parts = dateTimeStr.split("T");
                String datePart = parts[0]; // "2024-01-15"
                String timePart = parts[1]; // "14:30:00"
                
                // Extract components
                String[] dateComponents = datePart.split("-");
                String[] timeComponents = timePart.split(":");
                
                if (dateComponents.length >= 3 && timeComponents.length >= 2) {
                    String day = dateComponents[2];
                    String month = getMonthName(Integer.parseInt(dateComponents[1]));
                    String year = dateComponents[0];
                    String hour = timeComponents[0];
                    String minute = timeComponents[1];
                    
                    return day + " " + month + " " + year + ", " + hour + ":" + minute;
                }
            }
        } catch (Exception e) {
            // Fallback to original string if parsing fails
        }
        return dateTimeStr;
    }
    
    private String getMonthName(int month) {
        String[] months = {"Ian", "Feb", "Mar", "Apr", "Mai", "Iun", 
                          "Iul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        return (month >= 1 && month <= 12) ? months[month - 1] : "?";
    }
}
