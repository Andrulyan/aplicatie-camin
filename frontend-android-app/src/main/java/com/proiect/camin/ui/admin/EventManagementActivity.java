package com.proiect.camin.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.chip.Chip;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.services.ConnectivityService;
import android.widget.TextView;
import android.widget.LinearLayout;

public class EventManagementActivity extends AppCompatActivity {
    private static final String TAG = "EventManagement";
    
    private TextView tvEventTitle;
    private TextView tvEventDescription;
    private TextView tvEventLocation;
    private TextView tvEventDateTime;
    private TextView tvEventOrganizer;
    private TextView tvEventParticipants;
    private Chip chipCurrentStatus;
    private MaterialButton btnApprove;
    private MaterialButton btnReject;
    private MaterialButton btnCancel;
    private CircularProgressIndicator progressIndicator;
    private LinearLayout contentLayout;
    private LinearLayout actionButtonsLayout;
    
    private AdminService adminService;
    private ConnectivityService connectivityService;
    private Long eventId;
    private EventDto currentEvent;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_management);
        
        // Get event ID from intent
        eventId = getIntent().getLongExtra("eventId", -1);
        if (eventId == -1) {
            Toast.makeText(this, "ID eveniment invalid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize services
        connectivityService = new ConnectivityService(this);
        adminService = connectivityService.getAdminService();
        
        setupToolbar();
        setupViews();
        loadEventDetails();
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestionare Eveniment #" + eventId);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    private void setupViews() {
        tvEventTitle = findViewById(R.id.tvEventTitle);
        tvEventDescription = findViewById(R.id.tvEventDescription);
        tvEventLocation = findViewById(R.id.tvEventLocation);
        tvEventDateTime = findViewById(R.id.tvEventDateTime);
        tvEventOrganizer = findViewById(R.id.tvEventOrganizer);
        tvEventParticipants = findViewById(R.id.tvEventParticipants);
        chipCurrentStatus = findViewById(R.id.chipCurrentStatus);
        btnApprove = findViewById(R.id.btnApprove);
        btnReject = findViewById(R.id.btnReject);
        btnCancel = findViewById(R.id.btnCancel);
        progressIndicator = findViewById(R.id.progressIndicator);
        contentLayout = findViewById(R.id.contentLayout);
        actionButtonsLayout = findViewById(R.id.actionButtonsLayout);
        
        // Setup button listeners
        btnApprove.setOnClickListener(v -> showConfirmationDialog("approve"));
        btnReject.setOnClickListener(v -> showConfirmationDialog("reject"));
        btnCancel.setOnClickListener(v -> showConfirmationDialog("cancel"));
    }
    
    private void loadEventDetails() {
        showLoading(true);
        
        adminService.getEventDetails(eventId, new AdminService.AdminCallback<EventDto>() {
            @Override
            public void onSuccess(EventDto event) {
                runOnUiThread(() -> {
                    currentEvent = event;
                    populateEventDetails(event);
                    showLoading(false);
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(EventManagementActivity.this, 
                        "Eroare la încărcarea evenimentului: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void populateEventDetails(EventDto event) {
        tvEventTitle.setText(event.getTitle());
        tvEventDescription.setText(event.getDescription());
        
        // Location with fallback
        if (event.getLocation() != null && !event.getLocation().isEmpty()) {
            tvEventLocation.setText("📍 " + event.getLocation());
            tvEventLocation.setVisibility(View.VISIBLE);
        } else {
            tvEventLocation.setVisibility(View.GONE);
        }
        
        // DateTime formatting
        String dateTimeStr = formatEventDateTime(event.getStartAt(), event.getEndAt());
        tvEventDateTime.setText("📅 " + dateTimeStr);
        
        // Organizer info - use createdBy ID for now since we don't have organizer name
        if (event.getCreatedBy() != null) {
            tvEventOrganizer.setText("👤 Organizat de: Student #" + event.getCreatedBy());
        } else {
            tvEventOrganizer.setText("👤 Organizat de: Student");
        }
        
        // Participants count - EventDto doesn't have this field, use capacity as fallback
        int participantCount = event.getCapacity() != null ? event.getCapacity() : 0;
        tvEventParticipants.setText("👥 Capacitate: " + participantCount + " locuri");
        
        // Status and action buttons - EventDto doesn't have status, assume PENDING for new events
        String eventStatus = "PENDING"; // Default status since EventDto doesn't have it
        updateStatusAndButtons(eventStatus);
    }
    
    private void updateStatusAndButtons(String status) {
        // Update status chip
        chipCurrentStatus.setText(getStatusDisplayName(status));
        setStatusChipColor(chipCurrentStatus, status);
        
        // Show/hide action buttons based on status
        boolean showActionButtons = "PENDING".equals(status) || "APPROVED".equals(status);
        actionButtonsLayout.setVisibility(showActionButtons ? View.VISIBLE : View.GONE);
        
        // Configure button visibility based on current status
        if ("PENDING".equals(status)) {
            btnApprove.setVisibility(View.VISIBLE);
            btnReject.setVisibility(View.VISIBLE);
            btnCancel.setVisibility(View.GONE);
        } else if ("APPROVED".equals(status)) {
            btnApprove.setVisibility(View.GONE);
            btnReject.setVisibility(View.GONE);
            btnCancel.setVisibility(View.VISIBLE);
        } else {
            // REJECTED, CANCELLED, COMPLETED
            btnApprove.setVisibility(View.GONE);
            btnReject.setVisibility(View.GONE);
            btnCancel.setVisibility(View.GONE);
        }
    }
    
    private void showConfirmationDialog(String action) {
        String title, message;
        switch (action) {
            case "approve":
                title = "Aprobare Eveniment";
                message = "Ești sigur că vrei să aprobi acest eveniment? Studenții vor fi notificați.";
                break;
            case "reject":
                title = "Respingere Eveniment";
                message = "Ești sigur că vrei să respingi acest eveniment? Organizatorul va fi notificat.";
                break;
            case "cancel":
                title = "Anulare Eveniment";
                message = "Ești sigur că vrei să anulezi acest eveniment? Participanții înregistrați vor fi notificați.";
                break;
            default:
                return;
        }
        
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Da", (dialog, which) -> updateEventStatus(action))
            .setNegativeButton("Nu", null)
            .show();
    }
    
    private void updateEventStatus(String action) {
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String newStatus;
        switch (action) {
            case "approve":
                newStatus = "APPROVED";
                break;
            case "reject":
                newStatus = "REJECTED";
                break;
            case "cancel":
                newStatus = "CANCELLED";
                break;
            default:
                return;
        }
        
        showLoading(true);
        
        adminService.updateEventStatus(eventId, newStatus, new AdminService.AdminCallback<EventDto>() {
            @Override
            public void onSuccess(EventDto updatedEvent) {
                runOnUiThread(() -> {
                    currentEvent = updatedEvent;
                    updateStatusAndButtons(newStatus);
                    showLoading(false);
                    
                    String successMessage;
                    switch (action) {
                        case "approve":
                            successMessage = "Eveniment aprobat cu succes!";
                            break;
                        case "reject":
                            successMessage = "Eveniment respins cu succes!";
                            break;
                        case "cancel":
                            successMessage = "Eveniment anulat cu succes!";
                            break;
                        default:
                            successMessage = "Status actualizat cu succes!";
                            break;
                    }
                    
                    Toast.makeText(EventManagementActivity.this, successMessage, Toast.LENGTH_SHORT).show();
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(EventManagementActivity.this, 
                        "Eroare la actualizarea evenimentului: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void showLoading(boolean show) {
        if (show) {
            progressIndicator.setVisibility(View.VISIBLE);
            contentLayout.setVisibility(View.GONE);
        } else {
            progressIndicator.setVisibility(View.GONE);
            contentLayout.setVisibility(View.VISIBLE);
        }
    }
    
    private String getStatusDisplayName(String status) {
        if (status == null) return "Necunoscut";
        
        switch (status) {
            case "PENDING": return "În așteptare";
            case "APPROVED": return "Aprobat";
            case "REJECTED": return "Respins";
            case "CANCELLED": return "Anulat";
            case "COMPLETED": return "Finalizat";
            default: return status;
        }
    }
    
    private void setStatusChipColor(Chip chip, String status) {
        int colorRes;
        switch (status) {
            case "PENDING":
                colorRes = android.R.color.holo_orange_light;
                break;
            case "APPROVED":
                colorRes = android.R.color.holo_green_light;
                break;
            case "REJECTED":
            case "CANCELLED":
                colorRes = android.R.color.holo_red_light;
                break;
            case "COMPLETED":
                colorRes = android.R.color.holo_blue_light;
                break;
            default:
                colorRes = android.R.color.darker_gray;
                break;
        }
        chip.setChipBackgroundColorResource(colorRes);
    }
    
    private String formatEventDateTime(String startAt, String endAt) {
        try {
            java.text.SimpleDateFormat inputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault());
            java.text.SimpleDateFormat outputDateFormat = new java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault());
            java.text.SimpleDateFormat outputTimeFormat = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault());
            
            java.util.Date startDate = inputFormat.parse(startAt);
            String result = outputDateFormat.format(startDate) + " la " + outputTimeFormat.format(startDate);
            
            if (endAt != null) {
                java.util.Date endDate = inputFormat.parse(endAt);
                result += " - " + outputTimeFormat.format(endDate);
            }
            
            return result;
        } catch (Exception e) {
            return startAt != null ? startAt : "";
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
