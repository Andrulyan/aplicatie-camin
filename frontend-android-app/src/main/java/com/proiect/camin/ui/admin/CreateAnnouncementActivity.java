package com.proiect.camin.ui.admin;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.proiect.camin.R;
// import com.proiect.camin.databinding.ActivityCreateAnnouncementBinding;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import androidx.appcompat.widget.Toolbar;
import com.proiect.camin.model.dto.AnnouncementDto;
import com.proiect.camin.model.dto.AnnouncementCreateDto;
import com.proiect.camin.services.AdminService;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CreateAnnouncementActivity extends AppCompatActivity {
    private static final String TAG = "CreateAnnouncementActivity";
    
    // Private UI components
    private Toolbar toolbar;
    private EditText etTitle;
    private EditText etBody;
    private Spinner spinnerAudience;
    private Button btnSelectPublishDate;
    private Button btnSelectExpiryDate;
    private Button btnClearExpiry;
    private Button btnCreateAnnouncement;
    private ProgressBar progressBar;
    
    private AdminService adminService;
    private Date publishedDateTime;
    private Date expiresDateTime;
    private Long editAnnouncementId = null;
    private boolean isEditMode = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_announcement);
        
        try {
            initViews();
            adminService = new AdminService(this);
            
            // Check if we're in edit mode
            isEditMode = getIntent().getBooleanExtra("is_edit", false);
            if (isEditMode) {
                editAnnouncementId = getIntent().getLongExtra("announcement_id", -1L);
            }
            
            setupToolbar();
            setupViews();
            
            // Populate fields if editing
            if (isEditMode) {
                populateFieldsForEdit();
            } else {
                // Set default publish time to now
                publishedDateTime = new Date();
                updatePublishDateButton();
            }
        } catch (Exception e) {
            android.util.Log.e(TAG, "Error in onCreate", e);
            Toast.makeText(this, "Eroare la inițializarea activității", Toast.LENGTH_LONG).show();
            finish();
        }
    }
    
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etTitle = findViewById(R.id.etTitle);
        etBody = findViewById(R.id.etBody);
        spinnerAudience = findViewById(R.id.spinnerAudience);
        btnSelectPublishDate = findViewById(R.id.btnSelectPublishDate);
        btnSelectExpiryDate = findViewById(R.id.btnSelectExpiryDate);
        btnClearExpiry = findViewById(R.id.btnClearExpiry);
        btnCreateAnnouncement = findViewById(R.id.btnCreateAnnouncement);
        progressBar = findViewById(R.id.progressBar);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode ? "Editează Anunț" : "Creează Anunț");
        }
    }
    
    private void setupViews() {
        btnSelectPublishDate.setOnClickListener(v -> selectPublishDateTime());
        btnSelectExpiryDate.setOnClickListener(v -> selectExpiryDateTime());
        btnClearExpiry.setOnClickListener(v -> clearExpiryDate());
        btnCreateAnnouncement.setOnClickListener(v -> createAnnouncement());
        
        // Setup audience spinner
        setupAudienceSpinner();
    }
    
    private void setupAudienceSpinner() {
        String[] audienceOptions = {"TOȚI", "STUDENȚI", "DORM", "AN_1", "AN_2", "AN_3", "AN_4"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, audienceOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAudience.setAdapter(adapter);
    }
    
    private void selectPublishDateTime() {
        Calendar calendar = Calendar.getInstance();
        if (publishedDateTime != null) {
            calendar.setTime(publishedDateTime);
        }
        
        DatePickerDialog dateDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                TimePickerDialog timeDialog = new TimePickerDialog(
                    this,
                    (timeView, hourOfDay, minute) -> {
                        Calendar cal = Calendar.getInstance();
                        cal.set(year, month, dayOfMonth, hourOfDay, minute);
                        publishedDateTime = cal.getTime();
                        updatePublishDateButton();
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                );
                timeDialog.show();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        dateDialog.show();
    }
    
    private void selectExpiryDateTime() {
        Calendar calendar = Calendar.getInstance();
        if (expiresDateTime != null) {
            calendar.setTime(expiresDateTime);
        } else {
            // Default to 1 month from now
            calendar.add(Calendar.MONTH, 1);
        }
        
        DatePickerDialog dateDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                TimePickerDialog timeDialog = new TimePickerDialog(
                    this,
                    (timeView, hourOfDay, minute) -> {
                        Calendar cal = Calendar.getInstance();
                        cal.set(year, month, dayOfMonth, hourOfDay, minute);
                        expiresDateTime = cal.getTime();
                        updateExpiryDateButton();
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                );
                timeDialog.show();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        dateDialog.show();
    }
    
    private void clearExpiryDate() {
        expiresDateTime = null;
        btnSelectExpiryDate.setText("Selectează data de expirare (Opțional)");
        btnClearExpiry.setVisibility(View.GONE);
    }
    
    private void updatePublishDateButton() {
        if (publishedDateTime != null) {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            btnSelectPublishDate.setText("Publicat la: " + format.format(publishedDateTime));
        }
    }
    
    private void updateExpiryDateButton() {
        if (expiresDateTime != null) {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            btnSelectExpiryDate.setText("Expiră la: " + format.format(expiresDateTime));
            btnClearExpiry.setVisibility(View.VISIBLE);
        }
    }
    
    private void createAnnouncement() {
        String title = etTitle.getText().toString().trim();
        String body = etBody.getText().toString().trim();
        String audience = spinnerAudience.getSelectedItem().toString();
        
        // Validation
        if (title.isEmpty()) {
            etTitle.setError("Titlul este obligatoriu");
            return;
        }
        
        if (body.isEmpty()) {
            etBody.setError("Conținutul este obligatoriu");
            return;
        }
        
        if (publishedDateTime == null) {
            Toast.makeText(this, "Selectează data de publicare", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showLoading(true);
        
        // Convert Date to ISO string format expected by backend
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        
        AnnouncementCreateDto announcementCreate = new AnnouncementCreateDto();
        announcementCreate.setTitle(title);
        announcementCreate.setBody(body);
        announcementCreate.setPublishedAt(isoFormat.format(publishedDateTime));
        announcementCreate.setExpiresAt(expiresDateTime != null ? isoFormat.format(expiresDateTime) : null);
        announcementCreate.setAudience(audience.equals("TOȚI") ? "ALL" : audience);
        
        if (isEditMode) {
            // Update existing announcement
            adminService.updateAnnouncement(editAnnouncementId, announcementCreate, new AdminService.AdminCallback<AnnouncementDto>() {
                @Override
                public void onSuccess(AnnouncementDto result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(CreateAnnouncementActivity.this, "Anunț actualizat cu succes!", Toast.LENGTH_LONG).show();
                        finish();
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        showError("Eroare la actualizarea anunțului: " + error);
                    });
                }
            });
        } else {
            // Create new announcement
            adminService.createAnnouncement(announcementCreate, new AdminService.AdminCallback<AnnouncementDto>() {
                @Override
                public void onSuccess(AnnouncementDto result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(CreateAnnouncementActivity.this, "Anunț creat cu succes!", Toast.LENGTH_LONG).show();
                        finish();
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        showError("Eroare la crearea anunțului: " + error);
                    });
                }
            });
        }
    }
    
    private void populateFieldsForEdit() {
        // Get data from intent
        String title = getIntent().getStringExtra("announcement_title");
        String body = getIntent().getStringExtra("announcement_body");
        String publishedAt = getIntent().getStringExtra("announcement_published_at");
        String expiresAt = getIntent().getStringExtra("announcement_expires_at");
        String audience = getIntent().getStringExtra("announcement_audience");
        
        // Populate fields
        if (title != null) etTitle.setText(title);
        if (body != null) etBody.setText(body);
        
        // TODO: Parse and set dates from publishedAt/expiresAt strings
        // For now, just show them in the date buttons
        if (publishedAt != null) btnSelectPublishDate.setText("Publicat: " + publishedAt);
        if (expiresAt != null && !expiresAt.isEmpty()) {
            btnSelectExpiryDate.setText("Expiră: " + expiresAt);
            btnClearExpiry.setVisibility(View.VISIBLE);
        }
        
        // Set audience
        if (audience != null) {
            String displayAudience = audience.equals("ALL") ? "TOȚI" : audience;
            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerAudience.getAdapter();
            int position = adapter.getPosition(displayAudience);
            if (position >= 0) {
                spinnerAudience.setSelection(position);
            }
        }
        
        // Change button text
        btnCreateAnnouncement.setText("Salvează Modificări");
    }
    
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnCreateAnnouncement.setEnabled(!show);
        btnSelectPublishDate.setEnabled(!show);
        btnSelectExpiryDate.setEnabled(!show);
        btnClearExpiry.setEnabled(!show);
        
        etTitle.setEnabled(!show);
        etBody.setEnabled(!show);
        spinnerAudience.setEnabled(!show);
    }
    
    private void showError(String error) {
        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
