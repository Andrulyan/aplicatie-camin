package com.proiect.camin.ui.feed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ItemTicketBinding;
import com.proiect.camin.model.dto.TicketDto;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {

    private List<TicketDto> tickets = new ArrayList<>();
    private OnTicketClickListener clickListener;

    public interface OnTicketClickListener {
        void onTicketClick(TicketDto ticket);
    }

    public void setOnTicketClickListener(OnTicketClickListener listener) {
        this.clickListener = listener;
    }

    public void setTickets(List<TicketDto> tickets) {
        this.tickets = tickets != null ? tickets : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void addTickets(List<TicketDto> newTickets) {
        if (newTickets != null && !newTickets.isEmpty()) {
            int startPosition = tickets.size();
            tickets.addAll(newTickets);
            notifyItemRangeInserted(startPosition, newTickets.size());
        }
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTicketBinding binding = ItemTicketBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new TicketViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        TicketDto ticket = tickets.get(position);
        holder.bind(ticket);
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    class TicketViewHolder extends RecyclerView.ViewHolder {
        private final ItemTicketBinding binding;

        public TicketViewHolder(ItemTicketBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // Set click listener for the entire item
            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    clickListener.onTicketClick(tickets.get(getAdapterPosition()));
                }
            });
        }

        public void bind(TicketDto ticket) {
            binding.tvTicketTitle.setText(ticket.getTitle());
            binding.tvTicketDescription.setText(ticket.getDescription());
            binding.tvTicketId.setText("ID: " + ticket.getId());

            // Set status chip
            setStatusChip(ticket.getStatus());
            
            // Set category chip
            setCategoryChip(ticket.getCategory());
            
            // Set priority chip
            setPriorityChip(ticket.getPriority());

            // Format and set created date
            setCreatedDate(ticket.getCreatedAt());
        }

        private void setStatusChip(String status) {
            binding.chipStatus.setText(status);
            
            int backgroundColorRes;
            int textColorRes;
            
            switch (status != null ? status.toUpperCase() : "OPEN") {
                case "OPEN":
                    backgroundColorRes = R.color.chip_open_background;
                    textColorRes = R.color.chip_open_text;
                    break;
                case "IN_PROGRESS":
                    backgroundColorRes = R.color.chip_in_progress_background;
                    textColorRes = R.color.chip_in_progress_text;
                    break;
                case "RESOLVED":
                    backgroundColorRes = R.color.chip_resolved_background;
                    textColorRes = R.color.chip_resolved_text;
                    break;
                case "REJECTED":
                    backgroundColorRes = R.color.chip_rejected_background;
                    textColorRes = R.color.chip_rejected_text;
                    break;
                default:
                    backgroundColorRes = R.color.chip_open_background;
                    textColorRes = R.color.chip_open_text;
            }
            
            binding.chipStatus.setChipBackgroundColorResource(backgroundColorRes);
            binding.chipStatus.setTextColor(ContextCompat.getColor(binding.getRoot().getContext(), textColorRes));
        }

        private void setCategoryChip(String category) {
            String displayCategory = getCategoryDisplayName(category);
            binding.chipCategory.setText(displayCategory);
        }

        private void setPriorityChip(String priority) {
            String displayPriority = priority != null ? priority : "MEDIUM";
            binding.chipPriority.setText(displayPriority);
            
            // You can add different colors for different priorities if needed
            int backgroundColorRes = R.color.chip_priority_background;
            int textColorRes = R.color.chip_priority_text;
            
            switch (displayPriority.toUpperCase()) {
                case "HIGH":
                case "URGENT":
                    backgroundColorRes = R.color.chip_rejected_background;
                    textColorRes = R.color.chip_rejected_text;
                    break;
                case "LOW":
                    backgroundColorRes = R.color.chip_resolved_background;
                    textColorRes = R.color.chip_resolved_text;
                    break;
            }
            
            binding.chipPriority.setChipBackgroundColorResource(backgroundColorRes);
            binding.chipPriority.setTextColor(ContextCompat.getColor(binding.getRoot().getContext(), textColorRes));
        }

        private String getCategoryDisplayName(String category) {
            if (category == null) return "ALTE";
            
            switch (category.toUpperCase()) {
                case "TECHNICAL":
                case "MAINTENANCE":
                    return "MENTENANTA";
                case "CLEANING":
                    return "CURATENIE";
                case "SECURITY":
                    return "SECURITATE";
                case "NOISE":
                    return "ZGOMOT";
                case "OTHER":
                    return "ALTE";
                default:
                    return category;
            }
        }

        private void setCreatedDate(String createdAt) {
            if (createdAt == null || createdAt.isEmpty()) {
                binding.tvCreatedAt.setText("Data necunoscuta");
                return;
            }

            try {
                // Assuming the date is in ISO format, we'll format it nicely
                // For now, just display the first part before 'T'
                String dateOnly = createdAt.split("T")[0];
                binding.tvCreatedAt.setText(dateOnly);
            } catch (Exception e) {
                binding.tvCreatedAt.setText(createdAt);
            }
        }
    }
}
