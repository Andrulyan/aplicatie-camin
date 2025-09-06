package com.proiect.camin.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.LinearLayout;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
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
import com.proiect.camin.network.AdminApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.model.dto.AutonameRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RoomManagementActivity extends AppCompatActivity {
    private static final String TAG = "RoomManagement";
    
    private RecyclerView recyclerView;
    private RoomAdapter adapter;
    private List<Room> rooms;
    private List<Room> allRooms; // Keep original list for filtering
    private FloatingActionButton fabAddRoom;
    private CircularProgressIndicator progressIndicator;
    private AdminService adminService;
    private ConnectivityService connectivityService;
    private AdminApi adminApi;
    private EditText etSearch;
    private Button btnAll, btnOccupied, btnPartial, btnVacant;
    private String currentFilter = "ALL";
    private String currentDormFilter = "ALL"; // New filter for dorms
    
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
        adminApi = RetrofitProvider.getAdminApi(this);
        loadRooms();
    }
    
    private void setupToolbar() {
        // Find and set toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestionare Camere");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    private void setupViews() {
        recyclerView = findViewById(R.id.recyclerViewRooms);
        fabAddRoom = findViewById(R.id.fabAddRoom);
        progressIndicator = findViewById(R.id.progressIndicator);
        // For now, disable search and filters until layout is updated
        // TODO: Add search and filter UI elements to layout
        // etSearch = findViewById(R.id.etSearch);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        rooms = new ArrayList<>();
        allRooms = new ArrayList<>();
        adapter = new RoomAdapter(rooms, this::onRoomClick, this::onRoomDelete);
        recyclerView.setAdapter(adapter);
        
        fabAddRoom.setOnClickListener(v -> showAddRoomDialog());
        
        // Search and filters are implemented via menu items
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
                    allRooms.clear();
                    allRooms.addAll(result);
                    applyCurrentFilter(); // Apply current filter instead of showing all
                    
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
        
        // Add search and filter menu items dynamically using constant IDs
        menu.add(0, 1001, 0, "Căutare").setIcon(android.R.drawable.ic_menu_search)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        
        // Status filters
        menu.add(0, 1002, 0, "Status: Toate");
        menu.add(0, 1003, 0, "Status: Ocupate");
        menu.add(0, 1004, 0, "Status: Parțial");
        menu.add(0, 1005, 0, "Status: Libere");
        
        // Dorm filters  
        menu.add(0, 1007, 0, "Cămin: Toate");
        menu.add(0, 1008, 0, "Cămin: P22");
        menu.add(0, 1009, 0, "Cămin: P3");
        menu.add(0, 1010, 0, "Cămin: P16");
        menu.add(0, 1011, 0, "Cămin: P6");
        menu.add(0, 1012, 0, "Cămin: P5");
        
        menu.add(0, 1006, 0, "Auto-name Rooms").setIcon(android.R.drawable.ic_menu_edit)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        
        return true;
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        
        if (itemId == 1001) { // action_search
            showSearchDialog();
            return true;
        } else if (itemId == 1002) { // action_filter_all
            applyFilter("ALL");
            return true;
        } else if (itemId == 1003) { // action_filter_occupied
            applyFilter("OCCUPIED");
            return true;
        } else if (itemId == 1004) { // action_filter_partial
            applyFilter("PARTIAL");
            return true;
        } else if (itemId == 1005) { // action_filter_vacant
            applyFilter("VACANT");
            return true;
        } else if (itemId == 1007) { // dorm_filter_all
            applyDormFilter("ALL");
            return true;
        } else if (itemId == 1008) { // dorm_filter_p22
            applyDormFilter("P22");
            return true;
        } else if (itemId == 1009) { // dorm_filter_p3
            applyDormFilter("P3");
            return true;
        } else if (itemId == 1010) { // dorm_filter_p16
            applyDormFilter("P16");
            return true;
        } else if (itemId == 1011) { // dorm_filter_p6
            applyDormFilter("P6");
            return true;
        } else if (itemId == 1012) { // dorm_filter_p5
            applyDormFilter("P5");
            return true;
        } else if (itemId == 1006) { // auto-name rooms
            showAutoNamingDialog();
            return true;
        } else if (itemId == R.id.action_filter) {
            showFilterDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void filterRooms(String query) {
        applyCurrentFilter(query);
    }
    
    private void applyFilter(String filter) {
        currentFilter = filter;
        updateChipSelection();
        
        // Apply combined filter (status + dorm)
        applyCombinedFilter();
    }
    
    private void applyDormFilter(String dormFilter) {
        currentDormFilter = dormFilter;
        updateChipSelection();
        
        // Apply combined filter (status + dorm)
        applyCombinedFilter();
    }
    
    private void applyCombinedFilter() {
        // For simplicity, use local filtering with combined logic
        // In production, you might want to add backend endpoints for combined filtering
        applyCurrentFilter("");
    }
    
    private void applyBackendFilter(String filterType) {
        switch (filterType) {
            case "OCCUPIED":
                adminService.getOccupiedRooms(new AdminService.AdminCallback<List<Room>>() {
                    @Override
                    public void onSuccess(List<Room> filteredRooms) {
                        runOnUiThread(() -> {
                            rooms.clear();
                            rooms.addAll(filteredRooms);
                            allRooms.clear();
                            allRooms.addAll(filteredRooms);
                            adapter.notifyDataSetChanged();
                        });
                    }
                    
                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            Toast.makeText(RoomManagementActivity.this, "Eroare la filtrarea camerelor ocupate: " + error, Toast.LENGTH_LONG).show();
                            // Fallback to local filtering
                            applyCurrentFilter();
                        });
                    }
                });
                break;
                
            case "PARTIAL":
                adminService.getPartialRooms(new AdminService.AdminCallback<List<Room>>() {
                    @Override
                    public void onSuccess(List<Room> filteredRooms) {
                        runOnUiThread(() -> {
                            rooms.clear();
                            rooms.addAll(filteredRooms);
                            allRooms.clear();
                            allRooms.addAll(filteredRooms);
                            adapter.notifyDataSetChanged();
                        });
                    }
                    
                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            Toast.makeText(RoomManagementActivity.this, "Eroare la filtrarea camerelor parțial ocupate: " + error, Toast.LENGTH_LONG).show();
                            // Fallback to local filtering
                            applyCurrentFilter();
                        });
                    }
                });
                break;
                
            case "VACANT":
                adminService.getVacantRooms(new AdminService.AdminCallback<List<Room>>() {
                    @Override
                    public void onSuccess(List<Room> filteredRooms) {
                        runOnUiThread(() -> {
                            rooms.clear();
                            rooms.addAll(filteredRooms);
                            allRooms.clear();
                            allRooms.addAll(filteredRooms);
                            adapter.notifyDataSetChanged();
                        });
                    }
                    
                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            Toast.makeText(RoomManagementActivity.this, "Eroare la filtrarea camerelor libere: " + error, Toast.LENGTH_LONG).show();
                            // Fallback to local filtering
                            applyCurrentFilter();
                        });
                    }
                });
                break;
        }
    }
    
    private void updateChipSelection() {
        // Update menu title to show current filters
        String statusText = currentFilter.equals("ALL") ? "Toate" :
                           currentFilter.equals("OCCUPIED") ? "Ocupate" :
                           currentFilter.equals("PARTIAL") ? "Parțial" : "Libere";
        
        String dormText = currentDormFilter.equals("ALL") ? "Toate" : currentDormFilter;
        
        String combinedFilter = "Status: " + statusText + " | Cămin: " + dormText;
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(combinedFilter);
        }
    }
    
    private void applyCurrentFilter() {
        applyCurrentFilter(""); // No search text for now
    }
    
    private void applyCurrentFilter(String searchQuery) {
        List<Room> filteredRooms = new ArrayList<>();
        
        for (Room room : allRooms) {
            // Apply search filter
            boolean matchesSearch = searchQuery.isEmpty() || 
                room.getName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                (room.getDormName() != null && room.getDormName().toLowerCase().contains(searchQuery.toLowerCase()));
            
            if (!matchesSearch) continue;
            
            // Apply dorm filter
            boolean matchesDorm = false;
            String roomDormName = room.getDormName();
            
            switch (currentDormFilter) {
                case "ALL":
                    matchesDorm = true;
                    break;
                case "P22":
                case "P3":
                case "P16":
                case "P6":
                case "P5":
                    matchesDorm = roomDormName != null && roomDormName.contains(currentDormFilter);
                    break;
                default:
                    matchesDorm = true; // Fallback for unknown dorms
                    break;
            }
            
            if (!matchesDorm) continue;
            
            // Apply status filter
            boolean matchesStatus = false;
            Integer bedsOccupied = room.getBedsOccupied() != null ? room.getBedsOccupied() : 0;
            Integer capacity = room.getCapacity() != null ? room.getCapacity() : 1;
            
            switch (currentFilter) {
                case "ALL":
                    matchesStatus = true;
                    break;
                case "OCCUPIED":
                    matchesStatus = bedsOccupied >= capacity;
                    break;
                case "PARTIAL":
                    matchesStatus = bedsOccupied > 0 && bedsOccupied < capacity;
                    break;
                case "VACANT":
                    matchesStatus = bedsOccupied == 0;
                    break;
            }
            
            if (matchesStatus) {
                filteredRooms.add(room);
            }
        }
        
        rooms.clear();
        rooms.addAll(filteredRooms);
        adapter.notifyDataSetChanged();
    }
    
    private void showSearchDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Căutare Cameră sau Student");
        
        final EditText input = new EditText(this);
        input.setHint("Nume student/email sau ID/nume cameră...");
        builder.setView(input);
        
        builder.setPositiveButton("Caută Student", (dialog, which) -> {
            String query = input.getText().toString().trim();
            if (!query.isEmpty()) {
                performBackendSearchByStudent(query);
            }
        });
        
        builder.setNeutralButton("Caută Cameră", (dialog, which) -> {
            String query = input.getText().toString().trim();
            if (!query.isEmpty()) {
                performBackendSearchByRoom(query);
            }
        });
        
        builder.setNegativeButton("Anulează", (dialog, which) -> {
            // Reset to all rooms
            loadRooms();
            if (getSupportActionBar() != null) {
                getSupportActionBar().setSubtitle(null);
            }
        });
        
        builder.show();
    }
    
    private void performBackendSearchByStudent(String nameOrEmail) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle("Căutare student: " + nameOrEmail);
        }
        
        adminService.searchRoomsByStudent(nameOrEmail, new AdminService.AdminCallback<List<com.proiect.camin.model.dto.RoomSearchResultDto>>() {
            @Override
            public void onSuccess(List<com.proiect.camin.model.dto.RoomSearchResultDto> results) {
                runOnUiThread(() -> {
                    showSearchResults(results);
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(RoomManagementActivity.this, "Eroare căutare: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void performBackendSearchByRoom(String roomIdOrName) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle("Căutare cameră: " + roomIdOrName);
        }
        
        adminService.searchRoomsByRoom(roomIdOrName, new AdminService.AdminCallback<List<com.proiect.camin.model.dto.RoomSearchResultDto>>() {
            @Override
            public void onSuccess(List<com.proiect.camin.model.dto.RoomSearchResultDto> results) {
                runOnUiThread(() -> {
                    showSearchResults(results);
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(RoomManagementActivity.this, "Eroare căutare: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void showSearchResults(List<com.proiect.camin.model.dto.RoomSearchResultDto> results) {
        StringBuilder message = new StringBuilder("Rezultate căutare:\n\n");
        
        for (com.proiect.camin.model.dto.RoomSearchResultDto result : results) {
            message.append("• ").append(result.getMessage()).append("\n");
            
            if ("STUDENT_WITH_ROOM".equals(result.getType())) {
                message.append("  Student: ").append(result.getStudentName()).append("\n");
                message.append("  Email: ").append(result.getStudentEmail()).append("\n");
                message.append("  Cameră: ").append(result.getDormName()).append(" - ").append(result.getRoomNumber()).append("\n");
                if (result.getRoommates() != null && !result.getRoommates().isEmpty()) {
                    message.append("  Colegi: ").append(String.join(", ", result.getRoommates())).append("\n");
                }
            } else if ("ROOM_DETAILS".equals(result.getType())) {
                message.append("  Cameră: ").append(result.getDormName()).append(" - ").append(result.getRoomNumber()).append("\n");
                message.append("  Capacitate: ").append(result.getBedsOccupied()).append("/").append(result.getCapacity()).append("\n");
                message.append("  Status: ").append(result.getStatus()).append("\n");
                if (result.getOccupantNames() != null && !result.getOccupantNames().isEmpty()) {
                    message.append("  Ocupanți: ").append(String.join(", ", result.getOccupantNames())).append("\n");
                }
            } else if ("STUDENT_NO_ROOM".equals(result.getType())) {
                message.append("  Student: ").append(result.getStudentName()).append("\n");
                message.append("  Status: Nu are cameră atribuită\n");
            }
            message.append("\n");
        }
        
        if (results.isEmpty()) {
            message.append("Nu s-au găsit rezultate.");
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Rezultate Căutare Backend");
        builder.setMessage(message.toString());
        builder.setPositiveButton("OK", null);
        builder.setNegativeButton("Înapoi la toate", (dialog, which) -> {
            loadRooms();
            if (getSupportActionBar() != null) {
                getSupportActionBar().setSubtitle(null);
            }
        });
        builder.show();
    }
    
    private void showFilterDialog() {
        String[] filterOptions = {"Toate", "Ocupate", "Parțial Ocupate", "Libere"};
        String[] filterValues = {"ALL", "OCCUPIED", "PARTIAL", "VACANT"};
        
        int currentSelection = 0;
        for (int i = 0; i < filterValues.length; i++) {
            if (filterValues[i].equals(currentFilter)) {
                currentSelection = i;
                break;
            }
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Filtrare Camere");
        builder.setSingleChoiceItems(filterOptions, currentSelection, (dialog, which) -> {
            applyFilter(filterValues[which]);
            dialog.dismiss();
        });
        builder.setNegativeButton("Anulează", null);
        
        builder.show();
    }
    
    // Auto-naming functionality
    private void showAutoNamingDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Auto-name Camere");
        builder.setMessage("Aceasta functionalitate va seta automat nume pentru camerele care nu au nume definit.\n\n" +
                          "Pattern: {DormCode}-{Floor}-{Number}\n" +
                          "Exemplu: P3-2-205\n\n" +
                          "Vrei să vezi mai întâi un preview?");
        
        builder.setPositiveButton("Preview", (dialog, which) -> {
            previewAutoNaming();
        });
        
        builder.setNegativeButton("Anulează", null);
        
        builder.setNeutralButton("Aplică Direct", (dialog, which) -> {
            showApplyConfirmationDialog();
        });
        
        builder.show();
    }
    
    private void previewAutoNaming() {
        showLoading(true);
        
        Call<Map<String, Object>> call = adminApi.previewRoomAutoNaming(10); // Limit to 10 for preview
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, 
                                 @NonNull Response<Map<String, Object>> response) {
                runOnUiThread(() -> {
                    showLoading(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        showPreviewDialog(response.body());
                    } else {
                        Toast.makeText(RoomManagementActivity.this, 
                                     "Eroare la încărcarea preview-ului: " + response.code(), 
                                     Toast.LENGTH_LONG).show();
                    }
                });
            }
            
            @Override
            public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(RoomManagementActivity.this, 
                                 "Eroare de rețea: " + t.getMessage(), 
                                 Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void showPreviewDialog(Map<String, Object> previewData) {
        StringBuilder previewText = new StringBuilder();
        
        Object totalUnnamed = previewData.get("totalUnnamed");
        Object toProcess = previewData.get("toProcess");
        
        previewText.append("Camere fără nume: ").append(totalUnnamed).append("\n");
        previewText.append("Se vor procesa: ").append(toProcess).append("\n\n");
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> preview = (List<Map<String, Object>>) previewData.get("preview");
        if (preview != null && !preview.isEmpty()) {
            previewText.append("Preview primele 10:\n\n");
            for (Map<String, Object> room : preview) {
                String current = (String) room.get("currentIdentifier");
                String proposed = (String) room.get("proposedName");
                previewText.append("• ").append(current).append(" → ").append(proposed).append("\n");
            }
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Preview Auto-naming");
        builder.setMessage(previewText.toString());
        
        builder.setPositiveButton("Aplică Toate", (dialog, which) -> {
            applyAutoNaming(null); // No limit - process all
        });
        
        builder.setNegativeButton("Anulează", null);
        builder.show();
    }
    
    private void showApplyConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmare Auto-naming");
        builder.setMessage("Ești sigur că vrei să aplici auto-naming pentru toate camerele fără nume?\n\n" +
                          "Această acțiune nu poate fi anulată.");
        
        builder.setPositiveButton("Da, Aplică", (dialog, which) -> {
            applyAutoNaming(null);
        });
        
        builder.setNegativeButton("Nu", null);
        builder.show();
    }
    
    private void applyAutoNaming(Integer limit) {
        showLoading(true);
        
        AutonameRequest request = new AutonameRequest(limit, false); // dryRun = false to actually apply
        
        Call<Map<String, Object>> call = adminApi.applyRoomAutoNaming(request);
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, 
                                 @NonNull Response<Map<String, Object>> response) {
                runOnUiThread(() -> {
                    showLoading(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Object> result = response.body();
                        showResultDialog(result);
                        
                        // Refresh the rooms list to show updated names
                        loadRooms();
                    } else {
                        Toast.makeText(RoomManagementActivity.this, 
                                     "Eroare la aplicarea auto-naming: " + response.code(), 
                                     Toast.LENGTH_LONG).show();
                    }
                });
            }
            
            @Override
            public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(RoomManagementActivity.this, 
                                 "Eroare de rețea: " + t.getMessage(), 
                                 Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void showResultDialog(Map<String, Object> result) {
        StringBuilder resultText = new StringBuilder();
        
        Object updated = result.get("updated");
        Object failed = result.get("failed");
        Boolean success = (Boolean) result.get("success");
        String message = (String) result.get("message");
        
        resultText.append("Rezultat Auto-naming:\n\n");
        
        if (message != null) {
            resultText.append(message).append("\n\n");
        }
        
        resultText.append("Camere actualizate: ").append(updated).append("\n");
        if (failed != null && !failed.equals(0)) {
            resultText.append("Eșecuri: ").append(failed).append("\n");
        }
        
        @SuppressWarnings("unchecked")
        List<String> updatedRooms = (List<String>) result.get("updatedRooms");
        if (updatedRooms != null && !updatedRooms.isEmpty()) {
            resultText.append("\nDetalii:\n");
            int count = 0;
            for (String roomUpdate : updatedRooms) {
                if (count < 10) { // Show only first 10 for readability
                    resultText.append("• ").append(roomUpdate).append("\n");
                    count++;
                } else if (count == 10) {
                    resultText.append("... și alte ").append(updatedRooms.size() - 10).append(" camere\n");
                    break;
                }
            }
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(Boolean.TRUE.equals(success) ? "Succes!" : "Partial Success");
        builder.setMessage(resultText.toString());
        builder.setPositiveButton("OK", null);
        builder.show();
    }
}
