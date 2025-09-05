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
    // Additional fields handled programmatically to avoid layout changes
    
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
        
        // Create or update dorm with basic info
        Dorm newDorm = new Dorm();
        newDorm.setId(dorm != null ? dorm.getId() : 0L);
        newDorm.setName(dormName);
        
        // Set default values for new fields
        if (dorm == null) {
            newDorm.setDormCode(dormName.toUpperCase()); // Default dormCode to name
            newDorm.setAddress("Splaiul Independentei 290, Regie, Sector 6, Bucuresti");
            newDorm.setPlanLink("https://drive.google.com/drive/folders/1qAl9k6rsRygE0t6Hg0kctOQZX3LzvLIX");
            newDorm.setActive(true);
        } else {
            // Copy existing fields if updating
            newDorm.setDormCode(dorm.getDormCode() != null ? dorm.getDormCode() : dormName.toUpperCase());
            newDorm.setAddress(dorm.getAddress());
            newDorm.setLatitude(dorm.getLatitude());
            newDorm.setLongitude(dorm.getLongitude());
            newDorm.setRoomsCount(dorm.getRoomsCount());
            newDorm.setPlanLink(dorm.getPlanLink());
            newDorm.setHasSharedKitchen(dorm.getHasSharedKitchen());
            newDorm.setActive(dorm.getActive());
            newDorm.setTotalRooms(dorm.getTotalRooms());
            newDorm.setTotalBeds(dorm.getTotalBeds());
            newDorm.setBedsOccupied(dorm.getBedsOccupied());
            newDorm.setAvailableBeds(dorm.getAvailableBeds());
            newDorm.setCreatedAt(dorm.getCreatedAt());
            newDorm.setUpdatedAt(dorm.getUpdatedAt());
        }
        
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
