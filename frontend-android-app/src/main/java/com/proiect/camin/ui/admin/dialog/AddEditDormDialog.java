package com.proiect.camin.ui.admin.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.proiect.camin.R;
import com.proiect.camin.model.Dorm;

public class AddEditDormDialog extends Dialog {
    
    private Context context;
    private Dorm dorm;
    private OnDormSaveListener onDormSaveListener;
    
    private EditText etDormName;
    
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
            tvTitle.setText("Adauga Camin Nou");
        } else {
            tvTitle.setText("Editeaza Camin");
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
    }
    
    private void saveDorm() {
        String dormName = etDormName.getText().toString().trim();
        
        // Validation
        if (dormName.isEmpty()) {
            etDormName.setError("Numele caminului este obligatoriu");
            return;
        }
        
        // Create or update dorm
        Dorm newDorm;
        if (dorm == null) {
            newDorm = new Dorm(0L, dormName);
        } else {
            newDorm = new Dorm(dorm.getId(), dormName);
        }
        
        if (onDormSaveListener != null) {
            onDormSaveListener.onDormSave(newDorm);
        }
        
        dismiss();
    }
}
