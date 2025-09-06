package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.TicketDto;

import java.util.List;

public class TicketsManagementAdapter extends RecyclerView.Adapter<TicketsManagementAdapter.TicketViewHolder> {
    
    private List<TicketDto> tickets;
    private OnTicketActionListener listener;
    
    public interface OnTicketActionListener {
        void onTicketAction(TicketDto ticket, String action);
    }
    
    public TicketsManagementAdapter(List<TicketDto> tickets, OnTicketActionListener listener) {
        this.tickets = tickets;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ticket, parent, false);
        return new TicketViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        TicketDto ticket = tickets.get(position);
        holder.bind(ticket);
    }
    
    @Override
    public int getItemCount() {
        return tickets != null ? tickets.size() : 0;
    }
    
    public void updateData(List<TicketDto> newTickets) {
        this.tickets = newTickets;
        notifyDataSetChanged();
    }
    
    class TicketViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTicketTitle;
        private TextView tvTicketDescription;
        private TextView tvTicketId;
        private TextView tvCreatedAt;
        private com.google.android.material.chip.Chip chipStatus;
        private com.google.android.material.chip.Chip chipCategory;
        private com.google.android.material.chip.Chip chipPriority;
        
        TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTicketTitle = itemView.findViewById(R.id.tvTicketTitle);
            tvTicketDescription = itemView.findViewById(R.id.tvTicketDescription);
            tvTicketId = itemView.findViewById(R.id.tvTicketId);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            chipCategory = itemView.findViewById(R.id.chipCategory);
            chipPriority = itemView.findViewById(R.id.chipPriority);
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onTicketAction(tickets.get(position), "manage");
                    }
                }
            });
        }
        
        void bind(TicketDto ticket) {
            tvTicketTitle.setText(ticket.getTitle());
            tvTicketDescription.setText(ticket.getDescription());
            tvTicketId.setText("ID: " + ticket.getId());
            
            // Format created date - simplified
            if (ticket.getCreatedAt() != null) {
                tvCreatedAt.setText(ticket.getCreatedAt());
            }
            
            // Status chip
            chipStatus.setText(ticket.getStatus());
            
            // Category chip - fallback if null
            if (ticket.getCategory() != null) {
                chipCategory.setText(ticket.getCategory());
                chipCategory.setVisibility(View.VISIBLE);
            } else {
                chipCategory.setVisibility(View.GONE);
            }
            
            // Priority chip - fallback  
            chipPriority.setText("NORMAL"); // Default priority
            chipPriority.setVisibility(View.VISIBLE);
        }
    }
}
