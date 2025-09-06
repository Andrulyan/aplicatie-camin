package com.proiect.camin.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.TicketDto;
import com.proiect.camin.model.dto.TicketCommentDto;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.services.ConnectivityService;
import android.widget.TextView;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.List;

public class TicketManagementActivity extends AppCompatActivity {
    private static final String TAG = "TicketManagement";
    
    private TextView tvTicketId;
    private TextView tvTicketTitle;
    private TextView tvTicketDescription;
    private TextView tvStudentInfo;
    private TextView tvCreatedAt;
    private Chip chipCurrentStatus;
    private ChipGroup chipGroupStatus;
    private RecyclerView recyclerViewComments;
    private TextInputEditText etCommentInput;
    private MaterialButton btnSendComment;
    private CircularProgressIndicator progressIndicator;
    private LinearLayout contentLayout;
    
    private AdminService adminService;
    private ConnectivityService connectivityService;
    private TicketCommentsAdapter commentsAdapter;
    private List<TicketCommentDto> comments;
    private Long ticketId;
    private TicketDto currentTicket;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_management);
        
        // Get ticket ID from intent
        ticketId = getIntent().getLongExtra("ticketId", -1);
        if (ticketId == -1) {
            Toast.makeText(this, "ID ticket invalid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize services
        connectivityService = new ConnectivityService(this);
        adminService = connectivityService.getAdminService();
        
        setupToolbar();
        setupViews();
        loadTicketDetails();
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestionare Ticket #" + ticketId);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    private void setupViews() {
        tvTicketId = findViewById(R.id.tvTicketId);
        tvTicketTitle = findViewById(R.id.tvTicketTitle);
        tvTicketDescription = findViewById(R.id.tvTicketDescription);
        tvStudentInfo = findViewById(R.id.tvStudentInfo);
        tvCreatedAt = findViewById(R.id.tvCreatedAt);
        chipCurrentStatus = findViewById(R.id.chipCurrentStatus);
        chipGroupStatus = findViewById(R.id.chipGroupStatus);
        recyclerViewComments = findViewById(R.id.recyclerViewComments);
        etCommentInput = findViewById(R.id.etCommentInput);
        btnSendComment = findViewById(R.id.btnSendComment);
        progressIndicator = findViewById(R.id.progressIndicator);
        contentLayout = findViewById(R.id.contentLayout);
        
        // Setup comments RecyclerView
        recyclerViewComments.setLayoutManager(new LinearLayoutManager(this));
        comments = new ArrayList<>();
        commentsAdapter = new TicketCommentsAdapter(comments);
        recyclerViewComments.setAdapter(commentsAdapter);
        
        // Setup status change listeners
        setupStatusChangeListeners();
        
        // Setup send comment button click  
        btnSendComment.setOnClickListener(v -> {
            String commentText = etCommentInput.getText().toString().trim();
            if (!commentText.isEmpty()) {
                addComment(commentText);
                etCommentInput.setText(""); // Clear input after sending
            } else {
                Toast.makeText(this, "Te rog introdu un comentariu", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupStatusChangeListeners() {
        chipGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == View.NO_ID || currentTicket == null) return;
            
            String newStatus = null;
            if (checkedId == R.id.chipStatusOpen) {
                newStatus = "OPEN";
            } else if (checkedId == R.id.chipStatusInProgress) {
                newStatus = "IN_PROGRESS";  
            } else if (checkedId == R.id.chipStatusResolved) {
                newStatus = "RESOLVED";
            } else if (checkedId == R.id.chipStatusClosed) {
                newStatus = "CLOSED";
            }
            
            if (newStatus != null && !newStatus.equals(currentTicket.getStatus())) {
                updateTicketStatus(newStatus);
            }
        });
    }
    
    private void loadTicketDetails() {
        showLoading(true);
        
        adminService.getTicketDetails(ticketId, new AdminService.AdminCallback<TicketDto>() {
            @Override
            public void onSuccess(TicketDto ticket) {
                runOnUiThread(() -> {
                    currentTicket = ticket;
                    populateTicketDetails(ticket);
                    loadTicketComments();
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(TicketManagementActivity.this, 
                        "Eroare la încărcarea ticket-ului: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void populateTicketDetails(TicketDto ticket) {
        tvTicketId.setText("#T" + ticket.getId());
        tvTicketTitle.setText(ticket.getTitle());
        tvTicketDescription.setText(ticket.getDescription());
        tvStudentInfo.setText(ticket.getStudentEmail() + " - " + ticket.getStudentName());
        tvCreatedAt.setText("Creat: " + formatDate(ticket.getCreatedAt()));
        
        // Update current status chip
        chipCurrentStatus.setText(getStatusDisplayName(ticket.getStatus()));
        setStatusChipColor(chipCurrentStatus, ticket.getStatus());
        
        // Select appropriate status in chip group
        selectStatusChip(ticket.getStatus());
        
        showLoading(false);
    }
    
    private void selectStatusChip(String status) {
        chipGroupStatus.clearCheck();
        switch (status) {
            case "OPEN":
                chipGroupStatus.check(R.id.chipStatusOpen);
                break;
            case "IN_PROGRESS":
                chipGroupStatus.check(R.id.chipStatusInProgress);
                break;
            case "RESOLVED":
                chipGroupStatus.check(R.id.chipStatusResolved);
                break;
            case "CLOSED":
                chipGroupStatus.check(R.id.chipStatusClosed);
                break;
        }
    }
    
    private void loadTicketComments() {
        adminService.getTicketComments(ticketId, new AdminService.AdminCallback<List<TicketCommentDto>>() {
            @Override
            public void onSuccess(List<TicketCommentDto> result) {
                runOnUiThread(() -> {
                    comments.clear();
                    if (result != null) {
                        comments.addAll(result);
                    }
                    commentsAdapter.notifyDataSetChanged();
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(TicketManagementActivity.this, 
                        "Eroare la încărcarea comentariilor: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void updateTicketStatus(String newStatus) {
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet", Toast.LENGTH_SHORT).show();
            return;
        }
        
        adminService.updateTicketStatus(ticketId, newStatus, new AdminService.AdminCallback<TicketDto>() {
            @Override
            public void onSuccess(TicketDto updatedTicket) {
                runOnUiThread(() -> {
                    currentTicket = updatedTicket;
                    chipCurrentStatus.setText(getStatusDisplayName(newStatus));
                    setStatusChipColor(chipCurrentStatus, newStatus);
                    Toast.makeText(TicketManagementActivity.this, 
                        "Status actualizat cu succes", Toast.LENGTH_SHORT).show();
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    // Reset to previous status
                    selectStatusChip(currentTicket.getStatus());
                    Toast.makeText(TicketManagementActivity.this, 
                        "Eroare la actualizarea statusului: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    
    private void addComment(String commentText) {
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet", Toast.LENGTH_SHORT).show();
            return;
        }
        
        adminService.addTicketComment(ticketId, commentText, new AdminService.AdminCallback<TicketCommentDto>() {
            @Override
            public void onSuccess(TicketCommentDto newComment) {
                runOnUiThread(() -> {
                    comments.add(newComment);
                    commentsAdapter.notifyItemInserted(comments.size() - 1);
                    recyclerViewComments.scrollToPosition(comments.size() - 1);
                    Toast.makeText(TicketManagementActivity.this, 
                        "Comentariu adăugat cu succes", Toast.LENGTH_SHORT).show();
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(TicketManagementActivity.this, 
                        "Eroare la adăugarea comentariului: " + error, Toast.LENGTH_LONG).show();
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
        switch (status) {
            case "OPEN": return "Deschis";
            case "IN_PROGRESS": return "În progres";
            case "RESOLVED": return "Rezolvat";
            case "CLOSED": return "Închis";
            default: return status;
        }
    }
    
    private void setStatusChipColor(Chip chip, String status) {
        int colorRes;
        switch (status) {
            case "OPEN":
                colorRes = android.R.color.holo_red_light;
                break;
            case "IN_PROGRESS":
                colorRes = android.R.color.holo_orange_light;
                break;
            case "RESOLVED":
                colorRes = android.R.color.holo_green_light;
                break;
            case "CLOSED":
                colorRes = android.R.color.darker_gray;
                break;
            default:
                colorRes = android.R.color.darker_gray;
                break;
        }
        chip.setChipBackgroundColorResource(colorRes);
    }
    
    private String formatDate(String dateTimeStr) {
        // Reuse the same logic as in LatestItemsAdapter
        try {
            java.text.SimpleDateFormat inputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault());
            java.text.SimpleDateFormat outputFormat = new java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault());
            java.util.Date date = inputFormat.parse(dateTimeStr);
            return outputFormat.format(date);
        } catch (java.text.ParseException e) {
            return dateTimeStr;
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
