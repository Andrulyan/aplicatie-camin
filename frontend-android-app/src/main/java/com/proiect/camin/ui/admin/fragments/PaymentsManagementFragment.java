package com.proiect.camin.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.PaymentDto;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.adapter.PaymentsManagementAdapter;

import java.util.ArrayList;
import java.util.List;

public class PaymentsManagementFragment extends Fragment {
    
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private View emptyView;
    private PaymentsManagementAdapter adapter;
    private AdminService adminService;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_payments_management, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupAdapter();
        loadOverduePayments();
    }
    
    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        emptyView = view.findViewById(R.id.emptyView);
        
        adminService = new AdminService(getContext());
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        swipeRefresh.setOnRefreshListener(this::loadOverduePayments);
    }
    
    private void setupAdapter() {
        adapter = new PaymentsManagementAdapter(new ArrayList<>(), this::onPaymentAction);
        recyclerView.setAdapter(adapter);
    }
    
    private void loadOverduePayments() {
        swipeRefresh.setRefreshing(true);
        
        // Load overdue payments for admin management
        adminService.getOverduePayments(new AdminService.AdminCallback<List<PaymentDto>>() {
            @Override
            public void onSuccess(List<PaymentDto> payments) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        adapter.updateData(payments);
                        updateEmptyState(payments.isEmpty());
                    });
                }
            }
            
            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(getContext(), "Eroare: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }
    
    private void onPaymentAction(PaymentDto payment, String action) {
        switch (action) {
            case "send_reminder":
                sendPaymentReminder(payment);
                break;
            case "mark_paid":
                markPaymentAsPaid(payment);
                break;
            case "extend_deadline":
                extendPaymentDeadline(payment);
                break;
            case "view_details":
                viewPaymentDetails(payment);
                break;
        }
    }
    
    private void sendPaymentReminder(PaymentDto payment) {
        adminService.sendPaymentReminder(payment.getId(), 
            new AdminService.AdminCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Reminder trimis pentru " + payment.getStudentName(), Toast.LENGTH_SHORT).show();
                        });
                    }
                }
                
                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Eroare la trimiterea reminder: " + error, Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
    }
    
    private void markPaymentAsPaid(PaymentDto payment) {
        adminService.markPaymentAsPaid(payment.getId(),
            new AdminService.AdminCallback<PaymentDto>() {
                @Override
                public void onSuccess(PaymentDto updatedPayment) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Plata marcată ca achitată", Toast.LENGTH_SHORT).show();
                            loadOverduePayments(); // Refresh list
                        });
                    }
                }
                
                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Eroare: " + error, Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
    }
    
    private void extendPaymentDeadline(PaymentDto payment) {
        // Show date picker dialog to extend deadline
        if (getActivity() != null) {
            ExtendDeadlineDialog dialog = new ExtendDeadlineDialog(getActivity(), payment, 
                newDeadline -> {
                    adminService.extendPaymentDeadline(payment.getId(), newDeadline,
                        new AdminService.AdminCallback<PaymentDto>() {
                            @Override
                            public void onSuccess(PaymentDto updatedPayment) {
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        Toast.makeText(getContext(), "Termen extins până la " + newDeadline, Toast.LENGTH_SHORT).show();
                                        loadOverduePayments(); // Refresh list
                                    });
                                }
                            }
                            
                            @Override
                            public void onError(String error) {
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        Toast.makeText(getContext(), "Eroare: " + error, Toast.LENGTH_SHORT).show();
                                    });
                                }
                            }
                        });
                });
            dialog.show();
        }
    }
    
    private void viewPaymentDetails(PaymentDto payment) {
        if (getActivity() != null) {
            PaymentDetailsDialog dialog = new PaymentDetailsDialog(getActivity(), payment);
            dialog.show();
        }
    }
    
    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }
    
    // Simple dialog interfaces
    public interface OnDeadlineExtendedListener {
        void onDeadlineExtended(String newDeadline);
    }
    
    static class ExtendDeadlineDialog extends android.app.Dialog {
        private PaymentDto payment;
        private OnDeadlineExtendedListener listener;
        
        public ExtendDeadlineDialog(android.content.Context context, PaymentDto payment, OnDeadlineExtendedListener listener) {
            super(context);
            this.payment = payment;
            this.listener = listener;
            setContentView(R.layout.dialog_simple_text);
            // Simplified implementation - in real app would show date picker
            android.widget.TextView tv = findViewById(R.id.tvMessage);
            tv.setText("Funcționalitatea de extindere termen va fi implementată cu date picker.");
            android.widget.Button btnOk = findViewById(R.id.btnOk);
            btnOk.setOnClickListener(v -> dismiss());
        }
    }
    
    static class PaymentDetailsDialog extends android.app.Dialog {
        private PaymentDto payment;
        
        public PaymentDetailsDialog(android.content.Context context, PaymentDto payment) {
            super(context);
            this.payment = payment;
            setContentView(R.layout.dialog_simple_text);
            android.widget.TextView tv = findViewById(R.id.tvMessage);
            String amountStr = payment.getAmount() != null ? String.format("%.2f", payment.getAmount().doubleValue()) : "0.00";
            String dueDateStr = payment.getDueDate() != null ? payment.getDueDate().toString() : "Necunoscută";
            tv.setText(String.format("Plată #%d\n\nStudent: %s\nSumă: %s RON\nScadență: %s\nStatus: %s", 
                payment.getId(), payment.getStudentName(), amountStr, 
                dueDateStr, payment.getStatus()));
            android.widget.Button btnOk = findViewById(R.id.btnOk);
            btnOk.setOnClickListener(v -> dismiss());
        }
    }
}