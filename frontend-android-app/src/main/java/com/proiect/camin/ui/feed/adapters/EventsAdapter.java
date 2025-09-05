package com.proiect.camin.ui.feed.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.EventDto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.ViewHolder> {
    private List<EventDto> events;
    private OnEventActionListener listener;
    private Set<Long> loadingEvents = new HashSet<>();

    public interface OnEventActionListener {
        void onEventSignup(EventDto event, String status);
    }

    public EventsAdapter(List<EventDto> events, OnEventActionListener listener) {
        this.events = events;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventDto event = events.get(position);
        holder.tvTitle.setText(event.getTitle());
        holder.tvDescription.setText(event.getDescription());
        holder.tvLocation.setText("Location: " + event.getLocation());
        holder.tvDate.setText(event.getStartAt());
        
        // Setup tags
        if (event.getTags() != null && !event.getTags().isEmpty()) {
            holder.tvTags.setText("Tags: " + String.join(", ", event.getTags()));
            holder.tvTags.setVisibility(View.VISIBLE);
        } else {
            holder.tvTags.setVisibility(View.GONE);
        }

        // Setup signup buttons based on current status
        String currentStatus = event.getUserSignupStatus();
        setupButtons(holder, event, currentStatus);
    }

    private void setupButtons(ViewHolder holder, EventDto event, String currentStatus) {
        boolean isLoading = loadingEvents.contains(event.getId());
        
        // Disable buttons if loading
        if (isLoading) {
            holder.btnGoing.setEnabled(false);
            holder.btnInterested.setEnabled(false);
            holder.btnGoing.setText("Going...");
            holder.btnInterested.setText("Interested...");
            return;
        }
        
        // Reset button states - ensure default OFF (not preset)
        holder.btnGoing.setEnabled(true);
        holder.btnInterested.setEnabled(true);
        holder.btnGoing.setText("Going");
        holder.btnInterested.setText("Interested");

        // Only highlight if user has explicitly chosen a status
        if ("GOING".equals(currentStatus)) {
            holder.btnGoing.setText("✓ Going");
            holder.btnGoing.setEnabled(false); // Can't unselect directly
        } else if ("INTERESTED".equals(currentStatus)) {
            holder.btnInterested.setText("✓ Interested");  
            holder.btnInterested.setEnabled(false); // Can't unselect directly
        }
        // For null/empty status: both buttons remain unselected (default OFF)

        holder.btnGoing.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEventSignup(event, "GOING");
            }
        });

        holder.btnInterested.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEventSignup(event, "INTERESTED");
            }
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public void updateData(List<EventDto> newData) {
        events.clear();
        events.addAll(newData);
        notifyDataSetChanged();
    }

    public void addData(List<EventDto> newData) {
        int oldSize = events.size();
        events.addAll(newData);
        notifyItemRangeInserted(oldSize, newData.size());
    }
    
    public void setEventLoading(Long eventId, boolean loading) {
        if (loading) {
            loadingEvents.add(eventId);
        } else {
            loadingEvents.remove(eventId);
        }
        // Find and update the specific item
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).getId().equals(eventId)) {
                notifyItemChanged(i);
                break;
            }
        }
    }
    
    public void updateSingleEvent(EventDto updatedEvent) {
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).getId().equals(updatedEvent.getId())) {
                events.set(i, updatedEvent);
                notifyItemChanged(i);
                break;
            }
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvLocation, tvDate, tvTags;
        Button btnGoing, btnInterested;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTags = itemView.findViewById(R.id.tvTags);
            btnGoing = itemView.findViewById(R.id.btnGoing);
            btnInterested = itemView.findViewById(R.id.btnInterested);
        }
    }
}
