package com.proiect.camin.ui.admin;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityAiAssignmentBinding;
import com.proiect.camin.model.dto.AiBatchDto;
import com.proiect.camin.model.dto.AiBatchCreateDto;
import com.proiect.camin.model.dto.ProposalDto;
import com.proiect.camin.services.AiAssignmentService;

import java.util.ArrayList;
import java.util.List;

public class AiAssignmentActivity extends AppCompatActivity {
    private static final String TAG = "AiAssignmentActivity";
    
    private ActivityAiAssignmentBinding binding;
    private AiAssignmentService aiService;
    private AiBatchesAdapter batchesAdapter;
    
    private static final String[] DORM_OPTIONS = {"Toate caminele", "P3", "P5", "P6", "P16", "P22"};
    private static final String[] DORM_VALUES = {"ALL", "P3", "P5", "P6", "P16", "P22"};
    
    private static final String[] GENDER_OPTIONS = {"Toate genurile", "Bărbați", "Femei"};
    private static final String[] GENDER_VALUES = {null, "M", "F"};
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAiAssignmentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        aiService = new AiAssignmentService(this);
        
        setupToolbar();
        setupViews();
        setupSwipeRefresh();
        loadBatches();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("AI Repartizare");
        }
    }
    
    private void setupViews() {
        // Setup dorm selector
        ArrayAdapter<String> dormAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_dropdown_item, DORM_OPTIONS
        );
        binding.spinnerDorm.setAdapter(dormAdapter);
        
        // Setup gender selector
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_dropdown_item, GENDER_OPTIONS
        );
        binding.spinnerGender.setAdapter(genderAdapter);
        
        // Setup RecyclerView
        binding.rvBatches.setLayoutManager(new LinearLayoutManager(this));
        batchesAdapter = new AiBatchesAdapter(new ArrayList<>(), batch -> viewBatchDetails(batch));
        binding.rvBatches.setAdapter(batchesAdapter);
        
        // Setup button
        binding.btnCreateBatch.setOnClickListener(v -> createBatch());
    }
    
    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(this::loadBatches);
        binding.swipeRefreshLayout.setColorSchemeResources(
                R.color.primary_color,
                R.color.secondary_color
        );
    }
    
    private void createBatch() {
        int dormIndex = binding.spinnerDorm.getSelectedItemPosition();
        int genderIndex = binding.spinnerGender.getSelectedItemPosition();
        
        String dormValue = DORM_VALUES[dormIndex];
        String genderValue = GENDER_VALUES[genderIndex];
        
        showLoading(true);
        
        // Backend poate procesa orice combinație: dorm specific/ALL + gender specific/ALL
        AiBatchCreateDto batchCreate = new AiBatchCreateDto(dormValue, genderValue, "BASELINE");
        
        aiService.createBatch(batchCreate, new AiAssignmentService.AiCallback<AiBatchDto>() {
            @Override
            public void onSuccess(AiBatchDto result) {
                runOnUiThread(() -> {
                    showLoading(false);
                    String message = dormValue.equals("ALL") ? 
                        "Batch AI creat pentru toate caminele! Status: " + result.getStatus() :
                        "Batch AI creat pentru " + dormValue + "! Status: " + result.getStatus();
                    Toast.makeText(AiAssignmentActivity.this, message, Toast.LENGTH_LONG).show();
                    loadBatches(); // Refresh list
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Eroare la crearea batch-ului AI: " + error);
                });
            }
        });
    }
    
    private void loadBatches() {
        Log.d(TAG, "Loading AI batches");
        showLoading(true);
        
        aiService.getBatches(new AiAssignmentService.AiCallback<List<AiBatchDto>>() {
            @Override
            public void onSuccess(List<AiBatchDto> result) {
                runOnUiThread(() -> {
                    showLoading(false);
                    updateUI(result);
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Eroare la încărcarea batch-urilor: " + error);
                });
            }
        });
    }
    
    private void updateUI(List<AiBatchDto> batches) {
        batchesAdapter.updateData(batches);
        
        if (batches.isEmpty()) {
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.rvBatches.setVisibility(View.GONE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
            binding.rvBatches.setVisibility(View.VISIBLE);
        }
    }
    
    private void viewBatchDetails(AiBatchDto batch) {
        if ("DRAFT".equals(batch.getStatus()) || "PENDING".equals(batch.getStatus())) {
            // Încă în procesare
            Toast.makeText(this, "Batch #" + batch.getId() + " încă în procesare...", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if ("PROPOSED".equals(batch.getStatus())) {
            // Arată proposals cu opțiune de commit
            showBatchProposals(batch);
        } else if ("COMMITTED".equals(batch.getStatus())) {
            // Batch deja commit
            Toast.makeText(this, "Batch #" + batch.getId() + " a fost deja aplicat", Toast.LENGTH_SHORT).show();
        } else {
            // Status necunoscut
            Toast.makeText(this, "Batch #" + batch.getId() + " - Status: " + batch.getStatus(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showLoading(boolean show) {
        binding.swipeRefreshLayout.setRefreshing(show);
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnCreateBatch.setEnabled(!show);
        
        if (show) {
            binding.tvEmptyState.setVisibility(View.GONE);
        }
    }
    
    private void showError(String error) {
        binding.tvEmptyState.setText("Eroare: " + error);
        binding.tvEmptyState.setVisibility(View.VISIBLE);
        binding.rvBatches.setVisibility(View.GONE);
        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    private void showBatchProposals(AiBatchDto batch) {
        // Încarcă proposals pentru acest batch
        showLoading(true);
        
        aiService.getBatchProposals(batch.getId(), new AiAssignmentService.AiCallback<List<ProposalDto>>() {
            @Override
            public void onSuccess(List<ProposalDto> proposals) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showProposalsDialog(batch, proposals);
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Eroare la încărcarea propunerilor: " + error);
                });
            }
        });
    }
    
    private void showProposalsDialog(AiBatchDto batch, List<ProposalDto> proposals) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Propuneri Batch #" + batch.getId());
        
        StringBuilder message = new StringBuilder();
        message.append("Găsite ").append(proposals.size()).append(" propuneri de repartizare:\\n\\n");
        
        for (int i = 0; i < Math.min(proposals.size(), 5); i++) {
            ProposalDto proposal = proposals.get(i);
            message.append("• ").append(proposal.getStudentName())
                   .append(" → Camera ").append(proposal.getRoomNumber())
                   .append(" (").append(proposal.getDormName()).append(")\\n");
        }
        
        if (proposals.size() > 5) {
            message.append("... și încă ").append(proposals.size() - 5).append(" propuneri\\n");
        }
        
        message.append("\\nDorești să aplici aceste repartizări?\\n");
        message.append("⚠️ Această acțiune va crea assignment-uri, contracte și plăți.");
        
        builder.setMessage(message.toString());
        builder.setPositiveButton("Aplică Repartizările", (dialog, which) -> commitBatch(batch));
        builder.setNegativeButton("Anulează", null);
        builder.show();
    }
    
    private void commitBatch(AiBatchDto batch) {
        showLoading(true);
        
        aiService.commitBatch(batch.getId(), new AiAssignmentService.AiCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(AiAssignmentActivity.this, 
                        "Batch #" + batch.getId() + " aplicat cu succes! Repartizările, contractele și plățile au fost create.", 
                        Toast.LENGTH_LONG).show();
                    loadBatches(); // Refresh list to show COMMITTED status
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Eroare la aplicarea batch-ului: " + error);
                });
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
