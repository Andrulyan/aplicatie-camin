package com.proiect.camin.ui.admin.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.CheckBox;
import androidx.annotation.NonNull;
import com.proiect.camin.R;
import com.proiect.camin.model.Dorm;

public class AddEditDormDialog extends Dialog {
    
    private Context context;
    private Dorm dorm;
    private OnDormSaveListener onDormSaveListener;
    
    private EditText etDormName;
    private EditText etAddress;
    private EditText etRoomsCount;
    private EditText etTotalBeds;
    private EditText etPlanLink;
    private EditText etLatitude;
    private EditText etLongitude;
    
    public interface OnDormSaveListener {
        void onDormSave(Dorm dorm);
    }
    
    public AddEditDormDialog(@NonNull Context context, Dorm dorm, OnDormSaveListener listener) {
        super(context);
        this.context = context;
        this.dorm = dorm;
        this.onDormSaveListener = listener;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_add_edit_dorm);
        
        setupViews();
        populateFields();
        setupListeners();
    }
    
    private void setupViews() {
        etDormName = findViewById(R.id.etDormName);
        etAddress = findViewById(R.id.etAddress);
        etRoomsCount = findViewById(R.id.etRoomsCount);
        etTotalBeds = findViewById(R.id.etTotalBeds);
        etPlanLink = findViewById(R.id.etPlanLink);
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        
        // Set dialog title
        TextView tvTitle = findViewById(R.id.tvTitle);
        if (dorm == null) {
            tvTitle.setText("Adaugă Cămin Nou");
        } else {
            tvTitle.setText("Editează Cămin");
        }
    }
    
    private void populateFields() {
        if (dorm != null) {
            etDormName.setText(dorm.getName());
            
            if (dorm.getAddress() != null) {
                etAddress.setText(dorm.getAddress());
            }
            
            if (dorm.getRoomsCount() != null) {
                etRoomsCount.setText(String.valueOf(dorm.getRoomsCount()));
            }
            
            if (dorm.getTotalBeds() != null) {
                etTotalBeds.setText(String.valueOf(dorm.getTotalBeds()));
            }
            
            if (dorm.getPlanLink() != null) {
                etPlanLink.setText(dorm.getPlanLink());
            }
            
            if (dorm.getLatitude() != null) {
                etLatitude.setText(String.valueOf(dorm.getLatitude()));
            }
            
            if (dorm.getLongitude() != null) {
                etLongitude.setText(String.valueOf(dorm.getLongitude()));
            }
        }
    }
    
    private void setupListeners() {
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);
        
        btnSave.setOnClickListener(v -> saveDorm());
        btnCancel.setOnClickListener(v -> dismiss());
        
        // Add long click on save button to access extended options 
        btnSave.setOnLongClickListener(v -> {
            showExtendedOptions();
            return true;
        });
    }
    
    private void saveDorm() {
        String dormName = etDormName.getText().toString().trim();
        
        // Validation
        if (dormName.isEmpty()) {
            etDormName.setError("Numele caminului este obligatoriu");
            return;
        }
        
        // Create or update dorm with all fields
        Dorm newDorm = new Dorm();
        newDorm.setId(dorm != null ? dorm.getId() : 0L);
        newDorm.setName(dormName);
        newDorm.setDormCode(dormName.toUpperCase()); // Auto-generate from name
        
        // Get values from form fields
        String address = etAddress.getText().toString().trim();
        String planLink = etPlanLink.getText().toString().trim();
        String roomsCountStr = etRoomsCount.getText().toString().trim();
        String totalBedsStr = etTotalBeds.getText().toString().trim();
        String latitudeStr = etLatitude.getText().toString().trim();
        String longitudeStr = etLongitude.getText().toString().trim();
        
        // Set address (default if empty)
        newDorm.setAddress(address.isEmpty() ? "Splaiul Independentei 290, Regie, Sector 6, Bucuresti" : address);
        
        // Set plan link (default if empty)
        newDorm.setPlanLink(planLink.isEmpty() ? "https://drive.google.com/drive/folders/1qAl9k6rsRygE0t6Hg0kctOQZX3LzvLIX" : planLink);
        
        // Parse and set numeric fields
        try {
            if (!roomsCountStr.isEmpty()) {
                newDorm.setRoomsCount(Integer.parseInt(roomsCountStr));
                newDorm.setTotalRooms(Integer.parseInt(roomsCountStr)); // Set both for compatibility
            }
        } catch (NumberFormatException e) {
            etRoomsCount.setError("Numărul de camere trebuie să fie un număr valid");
            return;
        }
        
        try {
            if (!totalBedsStr.isEmpty()) {
                newDorm.setTotalBeds(Integer.parseInt(totalBedsStr));
            }
        } catch (NumberFormatException e) {
            etTotalBeds.setError("Totalul de paturi trebuie să fie un număr valid");
            return;
        }
        
        try {
            if (!latitudeStr.isEmpty()) {
                newDorm.setLatitude(Double.parseDouble(latitudeStr));
            }
        } catch (NumberFormatException e) {
            etLatitude.setError("Latitudinea trebuie să fie un număr valid");
            return;
        }
        
        try {
            if (!longitudeStr.isEmpty()) {
                newDorm.setLongitude(Double.parseDouble(longitudeStr));
            }
        } catch (NumberFormatException e) {
            etLongitude.setError("Longitudinea trebuie să fie un număr valid");
            return;
        }
        
        // Copy remaining fields from existing dorm if updating
        if (dorm != null) {
            newDorm.setHasSharedKitchen(dorm.getHasSharedKitchen());
            newDorm.setBedsOccupied(dorm.getBedsOccupied());
            newDorm.setAvailableBeds(dorm.getAvailableBeds());
            newDorm.setCreatedAt(dorm.getCreatedAt());
            newDorm.setUpdatedAt(dorm.getUpdatedAt());
        }
        
        newDorm.setActive(true); // Always active for new/edited dorms
        
        if (onDormSaveListener != null) {
            onDormSaveListener.onDormSave(newDorm);
        }
        
        dismiss();
    }
    
    private void showExtendedOptions() {
        String currentPlanLink = dorm != null && dorm.getPlanLink() != null ? 
            dorm.getPlanLink() : "https://drive.google.com/drive/folders/1qAl9k6rsRygE0t6Hg0kctOQZX3LzvLIX";
        
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);
        builder.setTitle("Opțiuni avansate pentru " + etDormName.getText().toString());
        builder.setMessage("Plan disponibil la:\\n" + currentPlanLink);
        
        builder.setPositiveButton("Deschide Plan", (dialog, which) -> {
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentPlanLink));
                context.startActivity(browserIntent);
            } catch (Exception e) {
                Toast.makeText(context, "Nu s-a putut deschide link-ul: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        
        builder.setNegativeButton("Închide", null);
        builder.show();
    }
}
