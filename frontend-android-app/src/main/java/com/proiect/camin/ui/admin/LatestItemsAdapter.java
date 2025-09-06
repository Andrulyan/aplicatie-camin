package com.proiect.camin.ui.admin;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.AdminDashboardDto;
import com.proiect.camin.ui.admin.TicketManagementActivity;
import com.proiect.camin.ui.admin.EventManagementActivity;
import java.util.List;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.Locale;

public class LatestItemsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_REQUEST = 0;
    private static final int TYPE_TICKET = 1;
    private static final int TYPE_PAYMENT = 2;
    private static final int TYPE_EVENT = 3;
    
    private List<?> items;
    private int itemType;
    private Context context;
    
    public LatestItemsAdapter(Context context, List<?> items, int itemType) {
        this.context = context;
        this.items = items;
        this.itemType = itemType;
    }
    
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        
        switch (itemType) {
            case TYPE_REQUEST:
                return new RequestViewHolder(inflater.inflate(R.layout.item_latest_request, parent, false));
            case TYPE_TICKET:
                return new TicketViewHolder(inflater.inflate(R.layout.item_latest_ticket, parent, false));
            case TYPE_PAYMENT:
                return new PaymentViewHolder(inflater.inflate(R.layout.item_latest_payment, parent, false));
            case TYPE_EVENT:
                return new EventViewHolder(inflater.inflate(R.layout.item_latest_event, parent, false));
            default:
                return new RequestViewHolder(inflater.inflate(R.layout.item_latest_request, parent, false));
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        switch (itemType) {
            case TYPE_REQUEST:
                ((RequestViewHolder) holder).bind((AdminDashboardDto.LatestRequestItem) items.get(position));
                break;
            case TYPE_TICKET:
                ((TicketViewHolder) holder).bind((AdminDashboardDto.LatestTicketItem) items.get(position));
                break;
            case TYPE_PAYMENT:
                ((PaymentViewHolder) holder).bind((AdminDashboardDto.LatestPaymentItem) items.get(position));
                break;
            case TYPE_EVENT:
                ((EventViewHolder) holder).bind((AdminDashboardDto.LatestEventItem) items.get(position));
                break;
        }
    }
    
    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }
    
    public void updateData(List<?> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }
    
    // Request ViewHolder
    static class RequestViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvRequestId;
        private final TextView tvStudentEmail;
        private final TextView tvCreatedAt;
        private final Chip chipStatus;
        
        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequestId = itemView.findViewById(R.id.tvRequestId);
            tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
            chipStatus = itemView.findViewById(R.id.chipStatus);
        }
        
        public void bind(AdminDashboardDto.LatestRequestItem item) {
            tvRequestId.setText("#" + item.getId());
            tvStudentEmail.setText(item.getStudentEmail());
            tvCreatedAt.setText(formatTimeAgo(item.getCreatedAt()));
            chipStatus.setText(item.getStatus());
        }
    }
    
    // Ticket ViewHolder
    static class TicketViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTicketId;
        private final TextView tvTitle;
        private final TextView tvCreatedAt;
        private final Chip chipStatus;
        private final Chip chipCategory;
        
        public TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTicketId = itemView.findViewById(R.id.tvTicketId);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            chipCategory = itemView.findViewById(R.id.chipCategory);
        }
        
        public void bind(AdminDashboardDto.LatestTicketItem item) {
            tvTicketId.setText("#T" + item.getId());
            tvTitle.setText(item.getTitle());
            tvCreatedAt.setText(formatTimeAgo(item.getCreatedAt()));
            chipStatus.setText(item.getStatus());
            chipCategory.setText(item.getCategory());
            
            // Set click listener to open ticket management
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), TicketManagementActivity.class);
                intent.putExtra("ticketId", item.getId());
                itemView.getContext().startActivity(intent);
            });
        }
    }
    
    // Payment ViewHolder
    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvPaymentId;
        private final TextView tvStudentEmail;
        private final TextView tvAmount;
        private final TextView tvDueDate;
        
        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPaymentId = itemView.findViewById(R.id.tvPaymentId);
            tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
        }
        
        public void bind(AdminDashboardDto.LatestPaymentItem item) {
            tvPaymentId.setText("#P" + item.getId());
            tvStudentEmail.setText(item.getStudentEmail());
            tvAmount.setText(item.getAmount() + " RON");
            tvDueDate.setText("Scadenta: " + formatDate(item.getDueDate()));
        }
    }
    
    // Event ViewHolder
    static class EventViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvStartAt;
        private final TextView tvLocation;
        
        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStartAt = itemView.findViewById(R.id.tvStartAt);
            tvLocation = itemView.findViewById(R.id.tvLocation);
        }
        
        public void bind(AdminDashboardDto.LatestEventItem item) {
            tvTitle.setText(item.getTitle());
            tvStartAt.setText(formatDate(item.getStartAt()));
            
            if (item.getLocation() != null && !item.getLocation().isEmpty()) {
                tvLocation.setText(item.getLocation());
                tvLocation.setVisibility(View.VISIBLE);
            } else {
                tvLocation.setVisibility(View.GONE);
            }
            
            // Set click listener to open event management
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), EventManagementActivity.class);
                intent.putExtra("eventId", item.getId());
                itemView.getContext().startActivity(intent);
            });
        }
    }
    
    // Helper methods
    private static String formatTimeAgo(String dateTimeStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date date = inputFormat.parse(dateTimeStr);
            
            long diff = System.currentTimeMillis() - date.getTime();
            long minutes = diff / (60 * 1000);
            long hours = minutes / 60;
            long days = hours / 24;
            
            if (days > 0) {
                return days + (days == 1 ? " zi in urma" : " zile in urma");
            } else if (hours > 0) {
                return hours + (hours == 1 ? " ora in urma" : " ore in urma");
            } else if (minutes > 0) {
                return minutes + (minutes == 1 ? " minut in urma" : " minute in urma");
            } else {
                return "acum";
            }
        } catch (ParseException e) {
            return dateTimeStr; // Return original if parsing fails
        }
    }
    
    private static String formatDate(String dateTimeStr) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            Date date = inputFormat.parse(dateTimeStr);
            return outputFormat.format(date);
        } catch (ParseException e) {
            return dateTimeStr; // Return original if parsing fails
        }
    }
    
    public static final int REQUEST_TYPE = TYPE_REQUEST;
    public static final int TICKET_TYPE = TYPE_TICKET;
    public static final int PAYMENT_TYPE = TYPE_PAYMENT;
    public static final int EVENT_TYPE = TYPE_EVENT;
}
