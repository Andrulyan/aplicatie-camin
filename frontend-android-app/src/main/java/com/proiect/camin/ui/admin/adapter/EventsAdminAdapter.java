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
import com.proiect.camin.model.dto.EventDto;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventsAdminAdapter extends RecyclerView.Adapter<EventsAdminAdapter.EventViewHolder> {
    
    public interface OnEventActionListener {
        void onEventAction(EventDto event, String action);
    }
    
    private List<EventDto> events;
    private final OnEventActionListener actionListener;
    
    public EventsAdminAdapter(List<EventDto> events, OnEventActionListener actionListener) {
        this.events = events;
        this.actionListener = actionListener;
    }
    
    public void updateData(List<EventDto> newEvents) {
        this.events = newEvents;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event_admin, parent, false);
        return new EventViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        EventDto event = events.get(position);
        holder.bind(event, actionListener);
    }
    
    @Override
    public int getItemCount() {
        return events != null ? events.size() : 0;
    }
    
    static class EventViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardView;
        private final TextView tvTitle, tvDescription, tvDateTime, tvLocation, tvCapacity, tvCreatedBy;
        private final Chip chipStatus;
        private final MaterialButton btnEdit, btnDelete, btnViewDetails;
        
        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvCapacity = itemView.findViewById(R.id.tvCapacity);
            tvCreatedBy = itemView.findViewById(R.id.tvCreatedBy);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
        
        public void bind(EventDto event, OnEventActionListener actionListener) {
            tvTitle.setText(event.getTitle());
            tvDescription.setText(event.getDescription());
            
            // Format date/time
            if (event.getStartAt() != null) {
                tvDateTime.setText("📅 " + formatDateTime(event.getStartAt()));
            } else {
                tvDateTime.setText("📅 Data nespecificată");
            }
            
            // Location
            if (event.getLocation() != null && !event.getLocation().isEmpty()) {
                tvLocation.setText("📍 " + event.getLocation());
                tvLocation.setVisibility(View.VISIBLE);
            } else {
                tvLocation.setVisibility(View.GONE);
            }
            
            // Capacity
            if (event.getCapacity() != null && event.getCapacity() > 0) {
                tvCapacity.setText("👥 Capacitate: " + event.getCapacity() + " persoane");
                tvCapacity.setVisibility(View.VISIBLE);
            } else {
                tvCapacity.setVisibility(View.GONE);
            }
            
            // Created by
            if (event.getCreatedBy() != null) {
                tvCreatedBy.setText("Organizat de: " + event.getCreatedBy());
            } else {
                tvCreatedBy.setText("Organizator necunoscut");
            }
            
            // Status chip
            chipStatus.setText("Publicat");
            chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light);
            
            // Button listeners
            btnEdit.setOnClickListener(v -> actionListener.onEventAction(event, "edit"));
            btnDelete.setOnClickListener(v -> actionListener.onEventAction(event, "delete"));
            btnViewDetails.setOnClickListener(v -> actionListener.onEventAction(event, "view_details"));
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
