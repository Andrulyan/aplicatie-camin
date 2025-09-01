package com.proiect.camin.ui.feed.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.AnnouncementDto;

import java.util.List;

public class AnnouncementsAdapter extends RecyclerView.Adapter<AnnouncementsAdapter.ViewHolder> {
    private List<AnnouncementDto> announcements;

    public AnnouncementsAdapter(List<AnnouncementDto> announcements) {
        this.announcements = announcements;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_announcement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnnouncementDto announcement = announcements.get(position);
        holder.tvTitle.setText(announcement.getTitle());
        holder.tvBody.setText(announcement.getBody());
        holder.tvDate.setText(announcement.getPublishedAt());
        holder.tvAudience.setText("Audience: " + announcement.getAudience());
    }

    @Override
    public int getItemCount() {
        return announcements.size();
    }

    public void updateData(List<AnnouncementDto> newData) {
        announcements.clear();
        announcements.addAll(newData);
        notifyDataSetChanged();
    }

    public void addData(List<AnnouncementDto> newData) {
        int oldSize = announcements.size();
        announcements.addAll(newData);
        notifyItemRangeInserted(oldSize, newData.size());
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvBody, tvDate, tvAudience;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvBody = itemView.findViewById(R.id.tvBody);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAudience = itemView.findViewById(R.id.tvAudience);
        }
    }
}
