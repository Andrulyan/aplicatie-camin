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
import androidx.annotation.NonNull;
import com.proiect.camin.R;
import com.proiect.camin.model.Room;

public class AddEditRoomDialog extends Dialog {
    
    private Context context;
    private Room room;
    private OnRoomSaveListener onRoomSaveListener;
    
    private EditText etRoomName;
    private Spinner spinnerDorm;
    private Spinner spinnerCapacity;
    private Spinner spinnerStatus;
    
    public interface OnRoomSaveListener {
        void onRoomSave(Room room);
    }
    
    public AddEditRoomDialog(@NonNull Context context, Room room, OnRoomSaveListener listener) {
        super(context);
        this.context = context;
        this.room = room;
        this.onRoomSaveListener = listener;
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
        spinnerStatus = findViewById(R.id.spinnerStatus);
        
        // Setup dorm spinner
        String[] dorms = {"P3", "P5", "P6", "P22", "P16"};
        ArrayAdapter<String> dormAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, dorms);
        dormAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDorm.setAdapter(dormAdapter);
        
        // Setup capacity spinner
        String[] capacities = {"1 persoana", "2 persoane", "3 persoane", "4 persoane"};
        ArrayAdapter<String> capacityAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, capacities);
        capacityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCapacity.setAdapter(capacityAdapter);
        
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
            
            // Set dorm spinner based on dormId
            if (room.getDormId() == 1L) spinnerDorm.setSelection(0); // P3
            else if (room.getDormId() == 2L) spinnerDorm.setSelection(1); // P5
            else if (room.getDormId() == 3L) spinnerDorm.setSelection(2); // P6
            else if (room.getDormId() == 4L) spinnerDorm.setSelection(3); // P22
            else if (room.getDormId() == 5L) spinnerDorm.setSelection(4); // P16
            
            // Set capacity spinner
            spinnerCapacity.setSelection(room.getCapacity() - 1);
            
            // Set status spinner
            spinnerStatus.setSelection(room.isOccupied() ? 1 : 0);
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
        
        // Get selected values
        int dormPosition = spinnerDorm.getSelectedItemPosition();
        int capacity = spinnerCapacity.getSelectedItemPosition() + 1;
        boolean isOccupied = spinnerStatus.getSelectedItemPosition() == 1;
        
        // Map dorm position to dormId
        Long dormId = (long) (dormPosition + 1);
        
        // Create or update room
        Room newRoom;
        if (room == null) {
            newRoom = new Room(0L, dormId, roomName, capacity, isOccupied);
        } else {
            newRoom = new Room(room.getId(), dormId, roomName, capacity, isOccupied);
        }
        
        if (onRoomSaveListener != null) {
            onRoomSaveListener.onRoomSave(newRoom);
        }
        
        dismiss();
    }
}
