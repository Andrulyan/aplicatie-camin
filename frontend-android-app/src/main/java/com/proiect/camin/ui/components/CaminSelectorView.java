package com.proiect.camin.ui.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import com.proiect.camin.R;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.services.ConnectivityService;
import com.proiect.camin.services.AdminService;
import java.util.ArrayList;
import java.util.List;

/**
 * Reusable component for selecting dormitories
 * Used in admin operations for Delete/Edit Room with dorm reference
 */
public class CaminSelectorView extends LinearLayout {
    private TextView tvLabel;
    private Spinner spinnerDorms;
    private List<Dorm> dorms;
    private OnDormSelectedListener listener;
    private ConnectivityService connectivityService;
    private AdminService adminService;
    
    public interface OnDormSelectedListener {
        void onDormSelected(Dorm dorm);
    }
    
    public CaminSelectorView(Context context) {
        super(context);
        init(context);
    }
    
    public CaminSelectorView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }
    
    public CaminSelectorView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }
    
    private void init(Context context) {
        setOrientation(VERTICAL);
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(context);
        
        // Inflate layout
        LayoutInflater.from(context).inflate(R.layout.view_camin_selector, this, true);
        
        tvLabel = findViewById(R.id.tvLabel);
        spinnerDorms = findViewById(R.id.spinnerDorms);
        
        // Initialize dorms list
        initializeDorms();
        
        // Setup spinner
        setupSpinner();
    }
    
    private void initializeDorms() {
        dorms = new ArrayList<>();
        
        // Check connectivity and load dorms from appropriate service
        if (connectivityService.isConnected() && connectivityService.isBackendAvailable()) {
            // Try to load from backend
            adminService = connectivityService.getAdminService();
            loadDormsFromService();
        } else {
            // Use local data
            loadLocalDorms();
        }
    }
    
    private void loadDormsFromService() {
        if (adminService != null) {
            adminService.getDorms(new AdminService.AdminCallback<List<Dorm>>() {
                @Override
                public void onSuccess(List<Dorm> result) {
                    dorms.clear();
                    dorms.addAll(result);
                    updateSpinner();
                }
                
                @Override
                public void onError(String error) {
                    // Fallback to local data
                    loadLocalDorms();
                }
            });
        } else {
            loadLocalDorms();
        }
    }
    
    private void loadLocalDorms() {
        // Initialize with local mock data
        dorms.clear();
        dorms.add(new Dorm(1L, "P3"));
        dorms.add(new Dorm(2L, "P5"));
        dorms.add(new Dorm(3L, "P6"));
        dorms.add(new Dorm(4L, "P22"));
        dorms.add(new Dorm(5L, "P16"));
        
        updateSpinner();
        
        // Show offline message
        if (getContext() != null) {
            Toast.makeText(getContext(), "Se folosesc datele locale pentru căminuri", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void updateSpinner() {
        if (spinnerDorms != null && dorms != null) {
            ArrayAdapter<Dorm> adapter = new ArrayAdapter<>(
                getContext(), 
                android.R.layout.simple_spinner_item, 
                dorms
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerDorms.setAdapter(adapter);
            
            // Set default selection
            if (!dorms.isEmpty()) {
                spinnerDorms.setSelection(0);
            }
        }
    }
    
    private void setupSpinner() {
        // Spinner will be set up after dorms are loaded
        if (!dorms.isEmpty()) {
            updateSpinner();
        }
    }
    
    public void setLabel(String label) {
        tvLabel.setText(label);
    }
    
    public void setOnDormSelectedListener(OnDormSelectedListener listener) {
        this.listener = listener;
        
        if (spinnerDorms != null) {
            spinnerDorms.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                    if (listener != null && position >= 0 && position < dorms.size()) {
                        listener.onDormSelected(dorms.get(position));
                    }
                }
                
                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            });
        }
    }
    
    public Dorm getSelectedDorm() {
        if (spinnerDorms != null) {
            int position = spinnerDorms.getSelectedItemPosition();
            if (position >= 0 && position < dorms.size()) {
                return dorms.get(position);
            }
        }
        return null;
    }
    
    public void setSelectedDorm(Dorm dorm) {
        if (dorm != null && dorms != null) {
            for (int i = 0; i < dorms.size(); i++) {
                if (dorms.get(i).getId().equals(dorm.getId())) {
                    if (spinnerDorms != null) {
                        spinnerDorms.setSelection(i);
                    }
                    break;
                }
            }
        }
    }
    
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (spinnerDorms != null) {
            spinnerDorms.setEnabled(enabled);
        }
    }
    
    public void refreshDorms() {
        // Refresh dorms list
        initializeDorms();
    }
}
