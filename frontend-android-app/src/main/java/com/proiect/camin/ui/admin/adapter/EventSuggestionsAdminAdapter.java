package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.EventSuggestionDto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventSuggestionsAdminAdapter extends RecyclerView.Adapter<EventSuggestionsAdminAdapter.SuggestionViewHolder> {
    
    public interface OnSuggestionActionListener {
        void onSuggestionAction(EventSuggestionDto suggestion, String action);
    }
    
    private List<EventSuggestionDto> suggestions;
    private final OnSuggestionActionListener actionListener;
    
    public EventSuggestionsAdminAdapter(List<EventSuggestionDto> suggestions, OnSuggestionActionListener actionListener) {
        this.suggestions = suggestions;
        this.actionListener = actionListener;
    }
    
    public void updateData(List<EventSuggestionDto> newSuggestions) {
        this.suggestions = newSuggestions;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public SuggestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event_suggestion_admin, parent, false);
        return new SuggestionViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SuggestionViewHolder holder, int position) {
        EventSuggestionDto suggestion = suggestions.get(position);
        holder.bind(suggestion, actionListener);
    }
    
    @Override
    public int getItemCount() {
        return suggestions != null ? suggestions.size() : 0;
    }
    
    static class SuggestionViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardView;
        private final TextView tvTitle, tvDescription, tvDateTime, tvLocation, tvCreatedBy, tvCreatedAt;
        private final Chip chipStatus;
        private final MaterialButton btnApprove, btnReject, btnViewDetails;
        
        public SuggestionViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvCreatedBy = itemView.findViewById(R.id.tvCreatedBy);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
        
        public void bind(EventSuggestionDto suggestion, OnSuggestionActionListener actionListener) {
            tvTitle.setText(suggestion.getTitle());
            tvDescription.setText(suggestion.getDescription());
            
            // Format date/time
            if (suggestion.getProposedDateTime() != null) {
                tvDateTime.setText("📅 " + formatDateTime(suggestion.getProposedDateTime()));
            } else {
                tvDateTime.setText("📅 Data nespecificată");
            }
            
            // Location
            if (suggestion.getProposedLocation() != null && !suggestion.getProposedLocation().isEmpty()) {
                tvLocation.setText("📍 " + suggestion.getProposedLocation());
                tvLocation.setVisibility(View.VISIBLE);
            } else {
                tvLocation.setVisibility(View.GONE);
            }
            
            // Created by (student who suggested)
            if (suggestion.getStudentEmail() != null) {
                tvCreatedBy.setText("Propus de: " + suggestion.getStudentEmail());
            } else {
                tvCreatedBy.setText("Propus de: Student necunoscut");
            }
            
            // Created at
            if (suggestion.getCreatedAt() != null) {
                tvCreatedAt.setText("Pe " + formatDateTime(suggestion.getCreatedAt()));
            }
            
            // Status chip
            String status = suggestion.getStatus() != null ? suggestion.getStatus() : "PENDING";
            chipStatus.setText(getStatusDisplayName(status));
            setStatusChipColor(chipStatus, status);
            
            // Show/hide action buttons based on status
            if ("PENDING".equals(status)) {
                btnApprove.setVisibility(View.VISIBLE);
                btnReject.setVisibility(View.VISIBLE);
            } else {
                btnApprove.setVisibility(View.GONE);
                btnReject.setVisibility(View.GONE);
            }
            
            // Button listeners
            btnApprove.setOnClickListener(v -> actionListener.onSuggestionAction(suggestion, "approve"));
            btnReject.setOnClickListener(v -> actionListener.onSuggestionAction(suggestion, "reject"));
            btnViewDetails.setOnClickListener(v -> actionListener.onSuggestionAction(suggestion, "view_details"));
        }
        
        private String getStatusDisplayName(String status) {
            switch (status) {
                case "PENDING": return "În așteptare";
                case "APPROVED": return "Aprobat";
                case "REJECTED": return "Respins";
                default: return status;
            }
        }
        
        private void setStatusChipColor(Chip chip, String status) {
            int colorRes;
            switch (status) {
                case "PENDING":
                    colorRes = android.R.color.holo_orange_light;
                    break;
                case "APPROVED":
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
        
        private String formatDateTime(String dateTimeStr) {
            try {
                // Try to parse as ISO datetime
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
                Date date = inputFormat.parse(dateTimeStr);
                return outputFormat.format(date);
            } catch (Exception e) {
                // Fallback to original string
                return dateTimeStr;
            }
        }
    }
}
