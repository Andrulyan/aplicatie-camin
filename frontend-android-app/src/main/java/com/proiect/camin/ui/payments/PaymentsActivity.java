package com.proiect.camin.ui.payments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityPaymentsBinding;
import com.proiect.camin.ui.payments.adapter.PaymentsAdapter;

public class PaymentsActivity extends AppCompatActivity {
    
    private ActivityPaymentsBinding binding;
    private PaymentsViewModel viewModel;
    private PaymentsAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupActionBar();
        setupRecyclerView();
        setupViewModel();
        setupClickListeners();
        observeViewModel();
        
        viewModel.loadPayments();
    }
    
    private void setupActionBar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.title_payments));
        }
    }
    
    private void setupRecyclerView() {
        adapter = new PaymentsAdapter();
        adapter.setOnPaymentClickListener(payment -> {
            // Show confirmation dialog before payment
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirmare plată")
                .setMessage("Dorești să plătești " + payment.getAmount() + " RON pentru " + payment.getMonthName() + "?")
                .setPositiveButton("Plătește", (dialog, which) -> {
                    viewModel.payPayment(payment.getId());
                })
                .setNegativeButton("Anulează", null)
                .show();
        });
        binding.recyclerViewPayments.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewPayments.setAdapter(adapter);
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(PaymentsViewModel.class);
    }
    
    private void setupClickListeners() {
        binding.fabExportCsv.setOnClickListener(v -> exportPayments("csv"));
        binding.fabExportPdf.setOnClickListener(v -> exportPayments("pdf"));
        
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.loadPayments();
        });
        
        binding.chipAll.setOnClickListener(v -> viewModel.filterByStatus(null));
        binding.chipPending.setOnClickListener(v -> viewModel.filterByStatus("PENDING"));
        binding.chipPaid.setOnClickListener(v -> viewModel.filterByStatus("PAID"));
        binding.chipOverdue.setOnClickListener(v -> viewModel.filterByStatus("OVERDUE"));
    }
    
    private void observeViewModel() {
        viewModel.getPayments().observe(this, payments -> {
            if (binding == null) return; // Prevent NPE when activity is destroyed
            if (payments != null) {
                adapter.submitList(payments);
                binding.emptyView.setVisibility(payments.isEmpty() ? View.VISIBLE : View.GONE);
                binding.recyclerViewPayments.setVisibility(payments.isEmpty() ? View.GONE : View.VISIBLE);
            }
        });
        
        viewModel.getLoading().observe(this, loading -> {
            if (binding == null) return; // Prevent NPE when activity is destroyed
            binding.swipeRefreshLayout.setRefreshing(loading);
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });
        
        viewModel.getError().observe(this, error -> {
            if (binding == null) return; // Prevent NPE when activity is destroyed
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
        
        viewModel.getDownloadUrl().observe(this, url -> {
            if (binding == null) return; // Prevent NPE when activity is destroyed
            if (url != null) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(this, getString(R.string.error_no_app_for_file), Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        viewModel.getExportSuccess().observe(this, success -> {
            if (binding == null) return; // Prevent NPE when activity is destroyed
            if (success) {
                Toast.makeText(this, getString(R.string.export_success), Toast.LENGTH_SHORT).show();
            }
        });
        
        viewModel.getSelectedStatus().observe(this, status -> {
            if (binding == null) return; // Prevent NPE when activity is destroyed
            updateFilterChips(status);
        });
    }
    
    private void updateFilterChips(String selectedStatus) {
        if (binding == null) return; // Prevent NPE when activity is destroyed
        binding.chipAll.setChecked(selectedStatus == null);
        binding.chipPending.setChecked("PENDING".equals(selectedStatus));
        binding.chipPaid.setChecked("PAID".equals(selectedStatus));
        binding.chipOverdue.setChecked("OVERDUE".equals(selectedStatus));
    }
    
    private void exportPayments(String format) {
        viewModel.exportPayments(format);
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
