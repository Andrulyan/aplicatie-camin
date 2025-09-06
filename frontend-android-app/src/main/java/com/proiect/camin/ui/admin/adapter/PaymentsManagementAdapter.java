package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.PaymentDto;

import java.util.List;
import java.util.Locale;

public class PaymentsManagementAdapter extends RecyclerView.Adapter<PaymentsManagementAdapter.PaymentViewHolder> {
    
    private List<PaymentDto> payments;
    private OnPaymentActionListener listener;
    
    public interface OnPaymentActionListener {
        void onPaymentAction(PaymentDto payment, String action);
    }
    
    public PaymentsManagementAdapter(List<PaymentDto> payments, OnPaymentActionListener listener) {
        this.payments = payments;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment_management, parent, false);
        return new PaymentViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentDto payment = payments.get(position);
        holder.bind(payment);
    }
    
    @Override
    public int getItemCount() {
        return payments != null ? payments.size() : 0;
    }
    
    public void updateData(List<PaymentDto> newPayments) {
        this.payments = newPayments;
        notifyDataSetChanged();
    }
    
    class PaymentViewHolder extends RecyclerView.ViewHolder {
        private TextView tvPaymentId;
        private TextView tvStudentName;
        private TextView tvAmount;
        private TextView tvDueDate;
        private TextView tvOverdueDays;
        private MaterialButton btnReminder;
        private MaterialButton btnMarkPaid;
        private MaterialButton btnExtend;
        private MaterialButton btnDetails;
        
        PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvPaymentId = itemView.findViewById(R.id.tvPaymentId);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvOverdueDays = itemView.findViewById(R.id.tvOverdueDays);
            btnReminder = itemView.findViewById(R.id.btnReminder);
            btnMarkPaid = itemView.findViewById(R.id.btnMarkPaid);
            btnExtend = itemView.findViewById(R.id.btnExtend);
            btnDetails = itemView.findViewById(R.id.btnDetails);
        }
        
        void bind(PaymentDto payment) {
            tvPaymentId.setText("#P" + payment.getId());
            tvStudentName.setText(payment.getStudentName() != null ? 
                payment.getStudentName() : "Student necunoscut");
            
            tvAmount.setText(String.format(Locale.getDefault(), "%.2f RON", 
                payment.getAmount() != null ? payment.getAmount().doubleValue() : 0.0));
            
            // Format due date
            if (payment.getDueDate() != null) {
                java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault());
                tvDueDate.setText("Scadență: " + payment.getDueDate().format(formatter));
                
                // Calculate overdue days (simplified calculation)
                tvOverdueDays.setText("🔴 Restant");
                tvOverdueDays.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
            } else {
                tvDueDate.setText("Scadență: Necunoscută");
                tvOverdueDays.setText("Status necunoscut");
            }
            
            // Button listeners
            btnReminder.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPaymentAction(payment, "send_reminder");
                }
            });
            
            btnMarkPaid.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPaymentAction(payment, "mark_paid");
                }
            });
            
            btnExtend.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPaymentAction(payment, "extend_deadline");
                }
            });
            
            btnDetails.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPaymentAction(payment, "view_details");
                }
            });
        }
    }
}
