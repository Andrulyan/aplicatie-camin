package com.proiect.camin.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityCsvImportBinding;
import com.proiect.camin.model.dto.ImportSummaryDto;
import com.proiect.camin.network.AdminApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.storage.TokenStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CsvImportActivity extends AppCompatActivity {
    private static final String TAG = "CsvImportActivity";
    
    private ActivityCsvImportBinding binding;
    private AdminApi adminApi;
    private Uri selectedFileUri;
    private String selectedImportType;
    
    private final String[] importTypes = {"users", "preferences", "requests", "pricing", "rooms"};
    private final String[] importLabels = {"Utilizatori", "Preferinte", "Cereri Cazare", "Preturi", "Camere"};
    
    private final ActivityResultLauncher<Intent> filePickerLauncher = 
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                selectedFileUri = result.getData().getData();
                if (selectedFileUri != null) {
                    updateFileSelection();
                }
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCsvImportBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        adminApi = RetrofitProvider.getInstance().create(AdminApi.class);
        
        setupToolbar();
        setupViews();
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
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_dropdown_item, importLabels);
        binding.spinnerImportType.setAdapter(adapter);
        
        // Setup file picker button
        binding.btnSelectFile.setOnClickListener(v -> openFilePicker());
        
        // Setup import button
        binding.btnImport.setOnClickListener(v -> startImport());
        
        // Initially disable import button
        binding.btnImport.setEnabled(false);
        
        // Update UI state when import type is selected
        binding.spinnerImportType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                selectedImportType = importTypes[position];
                updateImportButtonState();
                updateHelpText();
            }
            
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                selectedImportType = null;
                updateImportButtonState();
            }
        });
        
        // Set initial selection
        binding.spinnerImportType.setSelection(0);
    }
    
    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("text/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"text/csv", "text/plain"});
        
        Intent chooser = Intent.createChooser(intent, "Selecteaza fisier CSV");
        filePickerLauncher.launch(chooser);
    }
    
    private void updateFileSelection() {
        if (selectedFileUri != null) {
            String fileName = getFileName(selectedFileUri);
            binding.tvSelectedFile.setText("Fisier selectat: " + fileName);
            binding.tvSelectedFile.setVisibility(View.VISIBLE);
            updateImportButtonState();
        }
    }
    
    private void updateImportButtonState() {
        boolean canImport = selectedFileUri != null && selectedImportType != null;
        binding.btnImport.setEnabled(canImport);
    }
    
    private void updateHelpText() {
        if (selectedImportType == null) return;
        
        String helpText = getHelpTextForImportType(selectedImportType);
        binding.tvHelpText.setText(helpText);
        binding.tvHelpText.setVisibility(View.VISIBLE);
    }
    
    private String getHelpTextForImportType(String importType) {
        switch (importType) {
            case "users":
                return "CSV cu coloane: email, fullName, faculty, field, studyLevel, year, fundingType, role, password, gender, exemption, exemption_pct";
            case "preferences":
                return "CSV cu coloane: email, cleanliness, quiet_hours, smoker, ac_usage, sociability, bedtime, w_cleanliness, w_quiet_hours, w_smoker, w_ac_usage, w_sociability, w_bedtime";
            case "requests":
                return "CSV cu coloane: email, dormPref1, dormPref2, dormPref3, roomSizePref, medicalNote, backlogs, continuity, medicalPriority";
            case "pricing":
                return "CSV cu coloane: fundingType, basePrice";
            case "rooms":
                return "CSV cu coloane: dormName, roomNumber, type, capacity, roomGenderPolicy, monthlyRent, floor, active, hasBathroom, hasKitchen";
            default:
                return "";
        }
    }
    
    private String getFileName(Uri uri) {
        String path = uri.getPath();
        if (path != null && path.contains("/")) {
            return path.substring(path.lastIndexOf("/") + 1);
        }
        return "fisier.csv";
    }
    
    private void startImport() {
        if (selectedFileUri == null || selectedImportType == null) {
            Toast.makeText(this, "Selecteaza fisierul si tipul de import", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showLoading(true);
        
        try {
            // Create multipart body from URI
            InputStream inputStream = getContentResolver().openInputStream(selectedFileUri);
            File tempFile = createTempFileFromInputStream(inputStream);
            
            RequestBody requestBody = RequestBody.create(MediaType.parse("text/csv"), tempFile);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", tempFile.getName(), requestBody);
            
            Call<ImportSummaryDto> call = getImportCall(filePart);
            call.enqueue(new Callback<ImportSummaryDto>() {
                @Override
                public void onResponse(Call<ImportSummaryDto> call, Response<ImportSummaryDto> response) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        if (response.isSuccessful() && response.body() != null) {
                            showImportResults(response.body());
                        } else {
                            showError("Eroare la import: " + response.message());
                        }
                    });
                    
                    // Clean up temp file
                    tempFile.delete();
                }
                
                @Override
                public void onFailure(Call<ImportSummaryDto> call, Throwable t) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        showError("Eroare de conexiune: " + t.getMessage());
                    });
                    
                    // Clean up temp file
                    tempFile.delete();
                }
            });
            
        } catch (IOException e) {
            showLoading(false);
            showError("Eroare la citirea fisierului: " + e.getMessage());
        }
    }
    
    private File createTempFileFromInputStream(InputStream inputStream) throws IOException {
        File tempFile = File.createTempFile("import", ".csv", getCacheDir());
        FileOutputStream outputStream = new FileOutputStream(tempFile);
        
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        
        outputStream.close();
        inputStream.close();
        
        return tempFile;
    }
    
    private Call<ImportSummaryDto> getImportCall(MultipartBody.Part filePart) {
        switch (selectedImportType) {
            case "users":
                return adminApi.importUsers(filePart);
            case "preferences":
                return adminApi.importPreferences(filePart);
            case "requests":
                return adminApi.importRequests(filePart);
            case "pricing":
                return adminApi.importPricing(filePart);
            case "rooms":
                return adminApi.importRooms(filePart);
            default:
                throw new IllegalArgumentException("Unknown import type: " + selectedImportType);
        }
    }
    
    private void showImportResults(ImportSummaryDto result) {
        StringBuilder message = new StringBuilder();
        message.append("Import finalizat!\n\n");
        message.append("Creati: ").append(result.getCreated()).append("\n");
        message.append("Actualizati: ").append(result.getUpdated()).append("\n");
        message.append("Ignorati: ").append(result.getSkipped()).append("\n");
        
        if (result.hasErrors()) {
            message.append("\nErori (").append(result.getErrors().size()).append("):");
            for (String error : result.getErrors()) {
                message.append("\n• ").append(error);
            }
        }
        
        new MaterialAlertDialogBuilder(this)
            .setTitle("Rezultat Import")
            .setMessage(message.toString())
            .setPositiveButton("OK", (dialog, which) -> {
                if (!result.hasErrors()) {
                    finish(); // Close activity on successful import
                }
            })
            .show();
    }
    
    private void showError(String error) {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Eroare")
            .setMessage(error)
            .setPositiveButton("OK", null)
            .show();
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnImport.setEnabled(!show && selectedFileUri != null);
        binding.btnSelectFile.setEnabled(!show);
        binding.spinnerImportType.setEnabled(!show);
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
