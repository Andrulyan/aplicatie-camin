package com.proiect.camin.ui.admin.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView;
import android.view.View;
import androidx.annotation.NonNull;
import com.proiect.camin.R;
import com.proiect.camin.model.Room;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.network.RetrofitProvider;
import java.util.List;
import java.util.ArrayList;

public class AddEditRoomDialog extends Dialog {
    
    private Context context;
    private Room room;
    private OnRoomSaveListener onRoomSaveListener;
    
    private EditText etRoomName;
    private Spinner spinnerDorm;
    private Spinner spinnerCapacity;
    private Spinner spinnerRoomType;
    private Spinner spinnerGenderPolicy;
    private Spinner spinnerStatus;
    private List<Dorm> availableDorms;
    private AdminService adminService;
    
    public interface OnRoomSaveListener {
        void onRoomSave(Room room);
    }
    
    public AddEditRoomDialog(@NonNull Context context, Room room, OnRoomSaveListener listener) {
        super(context);
        this.context = context;
        this.room = room;
        this.onRoomSaveListener = listener;
        this.adminService = new AdminService(context);
        this.availableDorms = new ArrayList<>();
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_add_edit_room);
        
        // Make dialog full screen
        getWindow().setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        );
        
        setupViews();
        populateFields();
        setupListeners();
    }
    
    private void setupViews() {
        etRoomName = findViewById(R.id.etRoomName);
        spinnerDorm = findViewById(R.id.spinnerDorm);
        spinnerCapacity = findViewById(R.id.spinnerCapacity);
        spinnerRoomType = findViewById(R.id.spinnerRoomType);
        spinnerGenderPolicy = findViewById(R.id.spinnerGenderPolicy);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        
        // Load dorms dynamically from backend
        loadDorms();
        
        // Setup capacity spinner (will be updated dynamically based on dorm selection)
        updateCapacityOptions(null); // Initial setup
        
        // Setup room type spinner
        String[] roomTypes = {"DOUBLE", "QUAD"};
        ArrayAdapter<String> roomTypeAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, roomTypes);
        roomTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRoomType.setAdapter(roomTypeAdapter);
        
        // Setup gender policy spinner
        String[] genderPolicies = {"MALE", "FEMALE"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, genderPolicies);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenderPolicy.setAdapter(genderAdapter);
        
        // Setup status spinner
        String[] statuses = {"Libera", "Ocupata"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);
        
        // Set dialog title
        TextView tvTitle = findViewById(R.id.tvTitle);
        if (room == null) {
            tvTitle.setText("Adauga Camera Noua");
        } else {
            tvTitle.setText("Editeaza Camera");
        }
    }
    
    private void populateFields() {
        if (room != null) {
            etRoomName.setText(room.getName());
            
            // Set dorm spinner based on dormId (done after dorms are loaded)
            setSelectedDorm(room.getDormId());
            
            // Set capacity spinner
            if (room.getCapacity() != null && room.getCapacity() >= 1 && room.getCapacity() <= 4) {
                spinnerCapacity.setSelection(room.getCapacity() - 1);
            }
            
            // Set room type spinner
            if (room.getRoomType() != null) {
                if ("DOUBLE".equals(room.getRoomType())) {
                    spinnerRoomType.setSelection(0);
                } else if ("QUAD".equals(room.getRoomType())) {
                    spinnerRoomType.setSelection(1);
                }
            }
            
            // Set gender policy spinner
            if (room.getGenderPolicy() != null) {
                if ("MALE".equals(room.getGenderPolicy())) {
                    spinnerGenderPolicy.setSelection(0);
                } else if ("FEMALE".equals(room.getGenderPolicy())) {
                    spinnerGenderPolicy.setSelection(1);
                }
            }
            
            // Set status spinner
            spinnerStatus.setSelection(room.isOccupied() ? 1 : 0);
        }
    }
    
    private void loadDorms() {
        adminService.getDorms(new AdminService.AdminCallback<List<Dorm>>() {
            @Override
            public void onSuccess(List<Dorm> dorms) {
                availableDorms.clear();
                availableDorms.addAll(dorms);
                
                // Create adapter with dorm names
                ArrayList<String> dormNames = new ArrayList<>();
                for (Dorm dorm : dorms) {
                    dormNames.add(dorm.getName());
                }
                
                ArrayAdapter<String> dormAdapter = new ArrayAdapter<>(context, 
                    android.R.layout.simple_spinner_item, dormNames);
                dormAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerDorm.setAdapter(dormAdapter);
                
                // Set selected dorm if editing
                if (room != null) {
                    setSelectedDorm(room.getDormId());
                }
                
                // Setup dorm selection listener to update capacity options
                spinnerDorm.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (position >= 0 && position < availableDorms.size()) {
                            Dorm selectedDorm = availableDorms.get(position);
                            updateCapacityOptions(selectedDorm.getName());
                        }
                    }
                    
                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(context, "Nu s-au putut incarca caminele: " + error, Toast.LENGTH_LONG).show();
                // Don't use hardcoded fallback - better to show error and let user retry
            }
        });
    }
    
    private void setSelectedDorm(Long dormId) {
        if (dormId != null && !availableDorms.isEmpty()) {
            for (int i = 0; i < availableDorms.size(); i++) {
                if (availableDorms.get(i).getId().equals(dormId)) {
                    spinnerDorm.setSelection(i);
                    // Update capacity options based on selected dorm
                    updateCapacityOptions(availableDorms.get(i).getName());
                    break;
                }
            }
        }
    }
    
    private void updateCapacityOptions(String dormName) {
        String[] capacities;
        
        if (dormName != null) {
            // P16/P22 → capacitate permit doar 2
            // P3/P5/P6 → capacitate permit doar 4
            if (dormName.equals("P16") || dormName.equals("P22")) {
                capacities = new String[]{"1 persoana", "2 persoane"};
            } else if (dormName.equals("P3") || dormName.equals("P5") || dormName.equals("P6")) {
                capacities = new String[]{"1 persoana", "2 persoane", "3 persoane", "4 persoane"};
            } else {
                // Default for other dorms - allow up to 4
                capacities = new String[]{"1 persoana", "2 persoane", "3 persoane", "4 persoane"};
            }
        } else {
            // Initial setup - default options
            capacities = new String[]{"1 persoana", "2 persoane", "3 persoane", "4 persoane"};
        }
        
        ArrayAdapter<String> capacityAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, capacities);
        capacityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCapacity.setAdapter(capacityAdapter);
        
        // Reset selection to first option when options change (only for new rooms)
        if (room == null) { 
            spinnerCapacity.setSelection(0);
        }
    }
    
    private void setupListeners() {
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);
        
        btnSave.setOnClickListener(v -> saveRoom());
        btnCancel.setOnClickListener(v -> dismiss());
    }
    
    private void saveRoom() {
        String roomName = etRoomName.getText().toString().trim();
        
        // Validation
        if (roomName.isEmpty()) {
            etRoomName.setError("Numele camerei este obligatoriu");
            return;
        }
        
        if (availableDorms.isEmpty()) {
            Toast.makeText(context, "Nu s-au incarcat caminele. Incercati din nou.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Get selected values
        int dormPosition = spinnerDorm.getSelectedItemPosition();
        if (dormPosition < 0 || dormPosition >= availableDorms.size()) {
            Toast.makeText(context, "Selectati un camin valid.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Dorm selectedDorm = availableDorms.get(dormPosition);
        Long dormId = selectedDorm.getId();
        int capacity = spinnerCapacity.getSelectedItemPosition() + 1;
        String roomType = spinnerRoomType.getSelectedItem().toString();
        String genderPolicy = spinnerGenderPolicy.getSelectedItem().toString();
        boolean isOccupied = spinnerStatus.getSelectedItemPosition() == 1;
        
        // Validate capacity based on dorm rules
        String dormName = selectedDorm.getName();
        if ((dormName.equals("P16") || dormName.equals("P22")) && capacity > 2) {
            Toast.makeText(context, "Caminul " + dormName + " permite maxim 2 persoane pe camera.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Validate room type matches capacity
        if (("DOUBLE".equals(roomType) && capacity > 2) || 
            ("QUAD".equals(roomType) && capacity > 4)) {
            Toast.makeText(context, "Capacitatea nu corespunde tipului de camera selectat.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create or update room with all required fields
        Room newRoom;
        if (room == null) {
            newRoom = new Room(0L, dormId, roomName, capacity, isOccupied);
        } else {
            newRoom = new Room(room.getId(), dormId, roomName, capacity, isOccupied);
        }
        
        // Set additional fields
        newRoom.setRoomType(roomType);
        newRoom.setGenderPolicy(genderPolicy);
        newRoom.setDormName(selectedDorm.getName());
        
        if (onRoomSaveListener != null) {
            onRoomSaveListener.onRoomSave(newRoom);
        }
        
        dismiss();
    }
}
