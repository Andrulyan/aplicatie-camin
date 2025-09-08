package com.proiect.camin.ui.payments.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.databinding.ItemPaymentBinding;
import com.proiect.camin.model.dto.PaymentDto;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PaymentsAdapter extends ListAdapter<PaymentDto, PaymentsAdapter.PaymentViewHolder> {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("ro", "RO"));
    
    public interface OnPaymentClickListener {
        void onPaymentClick(PaymentDto payment);
    }
    
    private OnPaymentClickListener onPaymentClickListener;
    
    public PaymentsAdapter() {
        super(DIFF_CALLBACK);
    }
    
    public void setOnPaymentClickListener(OnPaymentClickListener listener) {
        this.onPaymentClickListener = listener;
    }
    
    private static final DiffUtil.ItemCallback<PaymentDto> DIFF_CALLBACK = new DiffUtil.ItemCallback<PaymentDto>() {
        @Override
        public boolean areItemsTheSame(@NonNull PaymentDto oldItem, @NonNull PaymentDto newItem) {
            return oldItem.getId().equals(newItem.getId());
        }
        
        @Override
        public boolean areContentsTheSame(@NonNull PaymentDto oldItem, @NonNull PaymentDto newItem) {
            return oldItem.equals(newItem);
        }
    };
    
    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPaymentBinding binding = ItemPaymentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PaymentViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        holder.bind(getItem(position), onPaymentClickListener);
    }
    
    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        private final ItemPaymentBinding binding;
        
        public PaymentViewHolder(@NonNull ItemPaymentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(PaymentDto payment, OnPaymentClickListener listener) {
            binding.textMonth.setText(payment.getMonthName() != null ? payment.getMonthName() : "Luna " + payment.getMonth());
            binding.textAmount.setText(CURRENCY_FORMAT.format(payment.getAmount()));
            binding.textDueDate.setText("Scadență: " + payment.getDueDate().format(DATE_FORMATTER));
            
            if (payment.getRoomNumber() != null && payment.getDormName() != null) {
                binding.textRoomInfo.setText(payment.getDormName() + " - Camera " + payment.getRoomNumber());
                binding.textRoomInfo.setVisibility(android.view.View.VISIBLE);
            } else {
                binding.textRoomInfo.setVisibility(android.view.View.GONE);
            }
            
            // Set status
            String statusText = getStatusText(payment.getStatus());
            binding.textStatus.setText(statusText);
            
            int statusColor = getStatusColor(payment.getStatus());
            binding.textStatus.setTextColor(statusColor);
            binding.cardView.setStrokeColor(statusColor);
            
            // Show/hide payment button based on status
            if ("PENDING".equals(payment.getStatus())) {
                binding.btnPay.setVisibility(android.view.View.VISIBLE);
                binding.btnPay.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onPaymentClick(payment);
                    }
                });
            } else {
                binding.btnPay.setVisibility(android.view.View.GONE);
            }
            
            // Show payment details if paid
            if ("PAID".equals(payment.getStatus()) && payment.getPaidAt() != null) {
                binding.textPaidAt.setText("Plătit: " + payment.getPaidAt().format(DATETIME_FORMATTER));
                binding.textPaidAt.setVisibility(android.view.View.VISIBLE);
                
                if (payment.getMethod() != null) {
                    binding.textMethod.setText("Metodă: " + payment.getMethod());
                    binding.textMethod.setVisibility(android.view.View.VISIBLE);
                } else {
                    binding.textMethod.setVisibility(android.view.View.GONE);
                }
            } else {
                binding.textPaidAt.setVisibility(android.view.View.GONE);
                binding.textMethod.setVisibility(android.view.View.GONE);
            }
        }
        
        private String getStatusText(String status) {
            switch (status) {
                case "PENDING": return "În așteptare";
                case "PAID": return "Plătit";
                case "OVERDUE": return "Întârziat";
                default: return status;
            }
        }
        
        private int getStatusColor(String status) {
            switch (status) {
                case "PENDING": return 0xFF2196F3; // Blue
                case "PAID": return 0xFF4CAF50; // Green
                case "OVERDUE": return 0xFFF44336; // Red
                default: return 0xFF757575; // Gray
            }
        }
    }
}
