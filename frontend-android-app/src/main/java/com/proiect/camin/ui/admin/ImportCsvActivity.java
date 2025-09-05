package com.proiect.camin.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityImportCsvBinding;
import com.proiect.camin.model.dto.ImportSummaryDto;
import com.proiect.camin.services.AdminService;

import java.io.IOException;
import java.io.InputStream;

public class ImportCsvActivity extends AppCompatActivity {
    private static final String TAG = "ImportCsvActivity";
    
    private ActivityImportCsvBinding binding;
    private AdminService adminService;
    private Uri selectedFileUri;
    
    private ActivityResultLauncher<String[]> filePickerLauncher;
    
    private static final String[] IMPORT_TYPES = {
        "Utilizatori", "Camere", "Preferinte", "Cereri", "Tarife"
    };
    
    private static final String[] IMPORT_ENDPOINTS = {
        "users", "rooms", "preferences", "requests", "pricing"
    };
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityImportCsvBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        adminService = new AdminService(this);
        
        setupToolbar();
        setupViews();
        setupFilePickerLauncher();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Import CSV");
        }
    }
    
    private void setupViews() {
        // Setup import type spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_dropdown_item, IMPORT_TYPES
        );
        binding.spinnerImportType.setAdapter(adapter);
        
        // Setup file selection
        binding.btnSelectFile.setOnClickListener(v -> selectFile());
        binding.btnImport.setOnClickListener(v -> performImport());
        
        // Initially disable import button
        binding.btnImport.setEnabled(false);
    }
    
    private void setupFilePickerLauncher() {
        filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    selectedFileUri = uri;
                    binding.tvSelectedFile.setText(getFileName(uri));
                    binding.tvSelectedFile.setVisibility(View.VISIBLE);
                    binding.btnImport.setEnabled(true);
                    Log.d(TAG, "Selected file: " + uri.toString());
                }
            }
        );
    }
    
    private void selectFile() {
        String[] mimeTypes = {"text/csv", "text/comma-separated-values", "application/csv"};
        filePickerLauncher.launch(mimeTypes);
    }
    
    private void performImport() {
        if (selectedFileUri == null) {
            Toast.makeText(this, "Selecteaza un fisier CSV", Toast.LENGTH_SHORT).show();
            return;
        }
        
        int selectedTypeIndex = binding.spinnerImportType.getSelectedItemPosition();
        String importType = IMPORT_ENDPOINTS[selectedTypeIndex];
        
        showLoading(true);
        
        try {
            InputStream inputStream = getContentResolver().openInputStream(selectedFileUri);
            if (inputStream == null) {
                showError("Nu s-a putut citi fisierul");
                return;
            }
            
            adminService.importCsv(importType, inputStream, new AdminService.AdminCallback<ImportSummaryDto>() {
                @Override
                public void onSuccess(ImportSummaryDto result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        showImportResults(result);
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        showError("Import esuat: " + error);
                    });
                }
            });
            
        } catch (IOException e) {
            showLoading(false);
            showError("Eroare la citirea fisierului: " + e.getMessage());
            Log.e(TAG, "Error reading file", e);
        }
    }
    
    private void showImportResults(ImportSummaryDto result) {
        binding.layoutResults.setVisibility(View.VISIBLE);
        binding.tvResultsTitle.setText("Rezultate Import");
        
        StringBuilder results = new StringBuilder();
        results.append("Creat: ").append(result.getCreated()).append("\n");
        results.append("Actualizat: ").append(result.getUpdated()).append("\n");
        results.append("Omis: ").append(result.getSkipped()).append("\n");
        
        if (!result.getErrors().isEmpty()) {
            results.append("\nErori:\n");
            for (String error : result.getErrors()) {
                results.append("• ").append(error).append("\n");
            }
        }
        
        binding.tvResults.setText(results.toString());
        
        // Reset for next import
        selectedFileUri = null;
        binding.tvSelectedFile.setVisibility(View.GONE);
        binding.btnImport.setEnabled(false);
        
        Toast.makeText(this, "Import finalizat cu succes!", Toast.LENGTH_LONG).show();
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnImport.setEnabled(!show && selectedFileUri != null);
        binding.btnSelectFile.setEnabled(!show);
        binding.spinnerImportType.setEnabled(!show);
    }
    
    private void showError(String error) {
        binding.layoutResults.setVisibility(View.VISIBLE);
        binding.tvResultsTitle.setText("Eroare");
        binding.tvResults.setText(error);
        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
    }
    
    private String getFileName(Uri uri) {
        String path = uri.getPath();
        if (path != null && path.contains("/")) {
            return path.substring(path.lastIndexOf("/") + 1);
        }
        return "fisier.csv";
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
