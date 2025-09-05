package com.proiect.camin.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.proiect.camin.R;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.ui.admin.adapter.DormAdapter;
import com.proiect.camin.ui.admin.dialog.AddEditDormDialog;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.services.ConnectivityService;
import java.util.ArrayList;
import java.util.List;

public class DormManagementActivity extends AppCompatActivity {
    private static final String TAG = "DormManagement";
    
    private RecyclerView recyclerView;
    private DormAdapter adapter;
    private List<Dorm> dorms;
    private FloatingActionButton fabAddDorm;
    private CircularProgressIndicator progressIndicator;
    private AdminService adminService;
    private ConnectivityService connectivityService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dorm_management);
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(this);
        
        setupToolbar();
        setupViews();
        
        // Get appropriate AdminService based on connectivity
        adminService = connectivityService.getAdminService();
        loadDorms();
    }
    
    private void setupToolbar() {
        // Find and set toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestionare Caminuri");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    private void setupViews() {
        recyclerView = findViewById(R.id.recyclerViewDorms);
        fabAddDorm = findViewById(R.id.fabAddDorm);
        progressIndicator = findViewById(R.id.progressIndicator);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        dorms = new ArrayList<>();
        adapter = new DormAdapter(dorms, this::onDormClick, this::onDormDelete);
        recyclerView.setAdapter(adapter);
        
        fabAddDorm.setOnClickListener(v -> showAddDormDialog());
    }
    
    private void showLoading(boolean show) {
        if (show) {
            progressIndicator.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            progressIndicator.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
    
    private void loadDorms() {
        // Check connectivity before loading
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet. Se folosesc datele locale.", Toast.LENGTH_LONG).show();
        }
        
        showLoading(true);
        adminService.getDorms(new AdminService.AdminCallback<List<Dorm>>() {
            @Override
            public void onSuccess(List<Dorm> result) {
                runOnUiThread(() -> {
                    showLoading(false);
                    dorms.clear();
                    dorms.addAll(result);
                    adapter.notifyDataSetChanged();
                    
                    // Show connectivity status
                    if (!connectivityService.isConnected()) {
                        Toast.makeText(DormManagementActivity.this, 
                            "Datele sunt afișate din cache local", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(DormManagementActivity.this, "Eroare: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void showAddDormDialog() {
        // Check connectivity before adding
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet. Modificările vor fi salvate local.", Toast.LENGTH_LONG).show();
        }
        
        AddEditDormDialog dialog = new AddEditDormDialog(this, null, dorm -> {
            // Add new dorm via API
            showLoading(true);
            adminService.createDorm(dorm, new AdminService.AdminCallback<Dorm>() {
                @Override
                public void onSuccess(Dorm result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        dorms.add(result);
                        adapter.notifyItemInserted(dorms.size() - 1);
                        Toast.makeText(DormManagementActivity.this, "Camin adaugat cu succes", Toast.LENGTH_SHORT).show();
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(DormManagementActivity.this, "Eroare la adaugare: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
        dialog.show();
    }
    
    private void onDormClick(Dorm dorm) {
        // Show edit dialog
        AddEditDormDialog dialog = new AddEditDormDialog(this, dorm, editedDorm -> {
            // Check connectivity before updating
            if (!connectivityService.isConnected()) {
                Toast.makeText(this, "Nu ai conexiune la internet. Modificările vor fi salvate local.", Toast.LENGTH_LONG).show();
            }
            
            // Update existing dorm via API
            showLoading(true);
            adminService.updateDorm(dorm.getId(), editedDorm, new AdminService.AdminCallback<Dorm>() {
                @Override
                public void onSuccess(Dorm result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        int position = dorms.indexOf(dorm);
                        if (position != -1) {
                            dorms.set(position, result);
                            adapter.notifyItemChanged(position);
                            Toast.makeText(DormManagementActivity.this, "Camin actualizat cu succes", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(DormManagementActivity.this, "Eroare la actualizare: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
        dialog.show();
    }
    
    private void onDormDelete(Dorm dorm) {
        new AlertDialog.Builder(this)
            .setTitle("Stergere Camin")
            .setMessage("Esti sigur ca vrei sa stergi caminul " + dorm.getName() + "?")
            .setPositiveButton("Da", (dialog, which) -> {
                // Check connectivity before deleting
                if (!connectivityService.isConnected()) {
                    Toast.makeText(this, "Nu ai conexiune la internet. Ștergerea va fi salvată local.", Toast.LENGTH_LONG).show();
                }
                
                // Delete dorm via API
                showLoading(true);
                adminService.deleteDorm(dorm.getId(), new AdminService.AdminCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            int position = dorms.indexOf(dorm);
                            if (position != -1) {
                                dorms.remove(position);
                                adapter.notifyItemRemoved(position);
                                Toast.makeText(DormManagementActivity.this, "Camin sters cu succes", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                    
                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            Toast.makeText(DormManagementActivity.this, "Eroare la stergere: " + error, Toast.LENGTH_LONG).show();
                        });
                    }
                });
            })
            .setNegativeButton("Nu", null)
            .show();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dorm_management, menu);
        return true;
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_view_stats) {
            // TODO: Implement dorm statistics view
            Toast.makeText(this, "Statistici camin va fi implementate", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
