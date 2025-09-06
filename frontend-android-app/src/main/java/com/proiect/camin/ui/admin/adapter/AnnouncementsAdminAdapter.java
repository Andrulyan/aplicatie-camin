package com.proiect.camin.ui.admin.adapter;

import android.content.Context;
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
import com.proiect.camin.model.dto.AnnouncementDto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AnnouncementsAdminAdapter extends RecyclerView.Adapter<AnnouncementsAdminAdapter.AnnouncementViewHolder> {
    
    public interface OnAnnouncementActionListener {
        void onAnnouncementAction(AnnouncementDto announcement, String action);
    }
    
    private List<AnnouncementDto> announcements;
    private final OnAnnouncementActionListener actionListener;
    private final Context context;
    
    public AnnouncementsAdminAdapter(Context context, List<AnnouncementDto> announcements, OnAnnouncementActionListener actionListener) {
        this.context = context;
        this.announcements = announcements;
        this.actionListener = actionListener;
    }
    
    public void updateData(List<AnnouncementDto> newAnnouncements) {
        this.announcements = newAnnouncements;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public AnnouncementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_announcement_admin, parent, false);
        return new AnnouncementViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull AnnouncementViewHolder holder, int position) {
        AnnouncementDto announcement = announcements.get(position);
        holder.bind(announcement);
    }
    
    @Override
    public int getItemCount() {
        return announcements.size();
    }
    
    class AnnouncementViewHolder extends RecyclerView.ViewHolder {
        
        private MaterialCardView cardView;
        private TextView tvTitle;
        private TextView tvBody;
        private TextView tvPublishedAt;
        private TextView tvExpiresAt;
        private Chip chipAudience;
        private MaterialButton btnEdit;
        private MaterialButton btnDelete;
        private MaterialButton btnViewDetails;
        
        public AnnouncementViewHolder(@NonNull View itemView) {
            super(itemView);
            
            cardView = itemView.findViewById(R.id.cardView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvBody = itemView.findViewById(R.id.tvBody);
            tvPublishedAt = itemView.findViewById(R.id.tvPublishedAt);
            tvExpiresAt = itemView.findViewById(R.id.tvExpiresAt);
            chipAudience = itemView.findViewById(R.id.chipAudience);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
        
        public void bind(AnnouncementDto announcement) {
            tvTitle.setText(announcement.getTitle());
            
            // Truncate body if too long
            String body = announcement.getBody();
            if (body.length() > 150) {
                body = body.substring(0, 150) + "...";
            }
            tvBody.setText(body);
            
            // Format dates
            tvPublishedAt.setText("Publicat: " + formatDateTime(announcement.getPublishedAt()));
            
            if (announcement.getExpiresAt() != null && !announcement.getExpiresAt().isEmpty()) {
                tvExpiresAt.setText("Expiră: " + formatDateTime(announcement.getExpiresAt()));
                tvExpiresAt.setVisibility(View.VISIBLE);
            } else {
                tvExpiresAt.setVisibility(View.GONE);
            }
            
            // Audience chip
            String audience = announcement.getAudience();
            if (audience != null && !audience.isEmpty()) {
                chipAudience.setText(audience);
                chipAudience.setVisibility(View.VISIBLE);
            } else {
                chipAudience.setText("TOȚI");
                chipAudience.setVisibility(View.VISIBLE);
            }
            
            // Button listeners
            btnEdit.setOnClickListener(v -> actionListener.onAnnouncementAction(announcement, "edit"));
            btnDelete.setOnClickListener(v -> actionListener.onAnnouncementAction(announcement, "delete"));
            btnViewDetails.setOnClickListener(v -> actionListener.onAnnouncementAction(announcement, "view_details"));
        }
    }
    
    private static String formatDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.isEmpty()) {
            return "";
        }
        
        try {
            // Handle different date formats from backend
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            } else {
                // Fallback for older Android versions
                return dateTimeString.replace("T", " ");
            }
        } catch (Exception e) {
            // Return original string if parsing fails
            return dateTimeString;
        }
    }
}
