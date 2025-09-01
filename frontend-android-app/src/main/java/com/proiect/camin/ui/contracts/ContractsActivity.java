package com.proiect.camin.ui.contracts;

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
import com.proiect.camin.databinding.ActivityContractsBinding;
import com.proiect.camin.ui.contracts.adapter.ContractsAdapter;

public class ContractsActivity extends AppCompatActivity {
    
    private ActivityContractsBinding binding;
    private ContractsViewModel viewModel;
    private ContractsAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContractsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupActionBar();
        setupRecyclerView();
        setupViewModel();
        setupClickListeners();
        observeViewModel();
        
        viewModel.loadContracts();
    }
    
    private void setupActionBar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Contractele mele");
        }
    }
    
    private void setupRecyclerView() {
        adapter = new ContractsAdapter();
        binding.recyclerViewContracts.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewContracts.setAdapter(adapter);
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(ContractsViewModel.class);
    }
    
    private void setupClickListeners() {
        binding.fabExportCsv.setOnClickListener(v -> exportContracts("csv"));
        binding.fabExportPdf.setOnClickListener(v -> exportContracts("pdf"));
        
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.loadContracts();
        });
    }
    
    private void observeViewModel() {
        viewModel.getContracts().observe(this, contracts -> {
            if (contracts != null) {
                adapter.submitList(contracts);
                binding.emptyView.setVisibility(contracts.isEmpty() ? View.VISIBLE : View.GONE);
                binding.recyclerViewContracts.setVisibility(contracts.isEmpty() ? View.GONE : View.VISIBLE);
            }
        });
        
        viewModel.getLoading().observe(this, loading -> {
            binding.swipeRefreshLayout.setRefreshing(loading);
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });
        
        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, "Eroare: " + error, Toast.LENGTH_LONG).show();
            }
        });
        
        viewModel.getDownloadUrl().observe(this, url -> {
            if (url != null) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Nu s-a găsit aplicația pentru deschiderea fișierului", Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        viewModel.getExportSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Export realizat cu succes!", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void exportContracts(String format) {
        viewModel.exportContracts(format);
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
