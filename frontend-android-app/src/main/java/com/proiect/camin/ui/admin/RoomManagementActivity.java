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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.proiect.camin.R;
import com.proiect.camin.model.Room;
import com.proiect.camin.ui.admin.adapter.RoomAdapter;
import com.proiect.camin.ui.admin.dialog.AddEditRoomDialog;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.services.ConnectivityService;
import java.util.ArrayList;
import java.util.List;

public class RoomManagementActivity extends AppCompatActivity {
    private static final String TAG = "RoomManagement";
    
    private RecyclerView recyclerView;
    private RoomAdapter adapter;
    private List<Room> rooms;
    private FloatingActionButton fabAddRoom;
    private CircularProgressIndicator progressIndicator;
    private AdminService adminService;
    private ConnectivityService connectivityService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_management);
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(this);
        
        setupToolbar();
        setupViews();
        
        // Get appropriate AdminService based on connectivity
        adminService = connectivityService.getAdminService();
        loadRooms();
    }
    
    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestionare Camere");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    private void setupViews() {
        recyclerView = findViewById(R.id.recyclerViewRooms);
        fabAddRoom = findViewById(R.id.fabAddRoom);
        progressIndicator = findViewById(R.id.progressIndicator);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        rooms = new ArrayList<>();
        adapter = new RoomAdapter(rooms, this::onRoomClick, this::onRoomDelete);
        recyclerView.setAdapter(adapter);
        
        fabAddRoom.setOnClickListener(v -> showAddRoomDialog());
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
    
    private void loadRooms() {
        // Check connectivity before loading
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet. Se folosesc datele locale.", Toast.LENGTH_LONG).show();
        }
        
        showLoading(true);
        adminService.getRooms(new AdminService.AdminCallback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> result) {
                runOnUiThread(() -> {
                    showLoading(false);
                    rooms.clear();
                    rooms.addAll(result);
                    adapter.notifyDataSetChanged();
                    
                    // Show connectivity status
                    if (!connectivityService.isConnected()) {
                        Toast.makeText(RoomManagementActivity.this, 
                            "Datele sunt afișate din cache local", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(RoomManagementActivity.this, "Eroare: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void showAddRoomDialog() {
        // Check connectivity before adding
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet. Modificările vor fi salvate local.", Toast.LENGTH_LONG).show();
        }
        
        AddEditRoomDialog dialog = new AddEditRoomDialog(this, null, room -> {
            // Add new room via API
            showLoading(true);
            adminService.createRoom(room, new AdminService.AdminCallback<Room>() {
                @Override
                public void onSuccess(Room result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        rooms.add(result);
                        adapter.notifyItemInserted(rooms.size() - 1);
                        Toast.makeText(RoomManagementActivity.this, "Camera adaugata cu succes", Toast.LENGTH_SHORT).show();
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(RoomManagementActivity.this, "Eroare la adaugare: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
        dialog.show();
    }
    
    private void onRoomClick(Room room) {
        // Show edit dialog
        AddEditRoomDialog dialog = new AddEditRoomDialog(this, room, editedRoom -> {
            // Check connectivity before updating
            if (!connectivityService.isConnected()) {
                Toast.makeText(this, "Nu ai conexiune la internet. Modificările vor fi salvate local.", Toast.LENGTH_LONG).show();
            }
            
            // Update existing room via API
            showLoading(true);
            adminService.updateRoom(room.getId(), editedRoom, new AdminService.AdminCallback<Room>() {
                @Override
                public void onSuccess(Room result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        int position = rooms.indexOf(room);
                        if (position != -1) {
                            rooms.set(position, result);
                            adapter.notifyItemChanged(position);
                            Toast.makeText(RoomManagementActivity.this, "Camera actualizata cu succes", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(RoomManagementActivity.this, "Eroare la actualizare: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
        dialog.show();
    }
    
    private void onRoomDelete(Room room) {
        new AlertDialog.Builder(this)
            .setTitle("Stergere Camera")
            .setMessage("Esti sigur ca vrei sa stergi camera " + room.getName() + "?")
            .setPositiveButton("Da", (dialog, which) -> {
                // Check connectivity before deleting
                if (!connectivityService.isConnected()) {
                    Toast.makeText(this, "Nu ai conexiune la internet. Ștergerea va fi salvată local.", Toast.LENGTH_LONG).show();
                }
                
                // Delete room via API
                showLoading(true);
                adminService.deleteRoom(room.getId(), new AdminService.AdminCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            int position = rooms.indexOf(room);
                            if (position != -1) {
                                rooms.remove(position);
                                adapter.notifyItemRemoved(position);
                                Toast.makeText(RoomManagementActivity.this, "Camera stearsa cu succes", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                    
                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            Toast.makeText(RoomManagementActivity.this, "Eroare la stergere: " + error, Toast.LENGTH_LONG).show();
                        });
                    }
                });
            })
            .setNegativeButton("Nu", null)
            .show();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_room_management, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_filter) {
            // TODO: Implement filter functionality
            Toast.makeText(this, "Filtrare va fi implementata", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
