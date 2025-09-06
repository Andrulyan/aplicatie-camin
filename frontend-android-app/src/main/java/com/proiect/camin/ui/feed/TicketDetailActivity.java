package com.proiect.camin.ui.feed;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import com.proiect.camin.utils.MessageSendingHelper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityTicketDetailBinding;
import com.proiect.camin.model.dto.CreateCommentReq;
import com.proiect.camin.model.dto.TicketAttachmentDto;
import com.proiect.camin.model.dto.TicketCommentDto;
import com.proiect.camin.model.dto.TicketDto;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketDetailActivity extends AppCompatActivity implements AttachmentAdapter.OnAttachmentClickListener {
    private static final String TAG = "TicketDetailActivity";
    public static final String EXTRA_TICKET_ID = "ticket_id";
    
    private ActivityTicketDetailBinding binding;
    private FeedApi feedApi;
    private CommentAdapter commentAdapter;
    private AttachmentAdapter attachmentAdapter;
    private Long ticketId;
    private TicketDto currentTicket;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTicketDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        feedApi = RetrofitProvider.getFeedApi(this);
        ticketId = getIntent().getLongExtra(EXTRA_TICKET_ID, -1);
        
        if (ticketId == -1) {
            Toast.makeText(this, "ID tichet invalid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupToolbar();
        setupRecyclerViews();
        setupCommentInput();
        
        loadTicketDetail();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Detalii tichet");
        }
    }

    private void setupRecyclerViews() {
        // Comments
        commentAdapter = new CommentAdapter();
        binding.recyclerViewComments.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewComments.setAdapter(commentAdapter);
        
        // Attachments
        attachmentAdapter = new AttachmentAdapter();
        attachmentAdapter.setOnAttachmentClickListener(this);
        binding.recyclerViewAttachments.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewAttachments.setAdapter(attachmentAdapter);
    }

    private void setupCommentInput() {
        binding.btnSendComment.setOnClickListener(v -> sendComment());
    }

    private void loadTicketDetail() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        Call<TicketDto> call = feedApi.getTicketById(ticketId);
        call.enqueue(new Callback<TicketDto>() {
            @Override
            public void onResponse(Call<TicketDto> call, Response<TicketDto> response) {
                binding.progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    currentTicket = response.body();
                    displayTicketDetails(currentTicket);
                } else {
                    Log.e(TAG, "Failed to load ticket: " + response.code());
                    Toast.makeText(TicketDetailActivity.this, "Eroare la incarcarea tichetului", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<TicketDto> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Network error loading ticket", t);
                Toast.makeText(TicketDetailActivity.this, "Eroare de conexiune", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void displayTicketDetails(TicketDto ticket) {
        // Header info
        binding.tvTicketTitle.setText(ticket.getTitle());
        binding.tvTicketDescription.setText(ticket.getDescription());
        binding.tvTicketId.setText("ID: " + ticket.getId());
        
        // Status chip
        setStatusChip(ticket.getStatus());
        
        // Category and priority chips
        setCategoryChip(ticket.getCategory());
        setPriorityChip(ticket.getPriority());
        
        // Created date
        setCreatedDate(ticket.getCreatedAt());
        
        // Comments
        if (ticket.getComments() != null && !ticket.getComments().isEmpty()) {
            commentAdapter.setComments(ticket.getComments());
            binding.tvNoComments.setVisibility(View.GONE);
        } else {
            binding.tvNoComments.setVisibility(View.VISIBLE);
        }
        
        // Attachments
        if (ticket.getAttachments() != null && !ticket.getAttachments().isEmpty()) {
            attachmentAdapter.setAttachments(ticket.getAttachments());
            binding.cardAttachments.setVisibility(View.VISIBLE);
        } else {
            binding.cardAttachments.setVisibility(View.GONE);
        }
    }

    private void setStatusChip(String status) {
        binding.chipStatus.setText(status);
        
        int backgroundColorRes, textColorRes;
        switch (status != null ? status.toUpperCase() : "OPEN") {
            case "OPEN":
                backgroundColorRes = R.color.chip_open_background;
                textColorRes = R.color.chip_open_text;
                break;
            case "IN_PROGRESS":
                backgroundColorRes = R.color.chip_in_progress_background;
                textColorRes = R.color.chip_in_progress_text;
                break;
            case "RESOLVED":
                backgroundColorRes = R.color.chip_resolved_background;
                textColorRes = R.color.chip_resolved_text;
                break;
            case "REJECTED":
                backgroundColorRes = R.color.chip_rejected_background;
                textColorRes = R.color.chip_rejected_text;
                break;
            default:
                backgroundColorRes = R.color.chip_open_background;
                textColorRes = R.color.chip_open_text;
        }
        
        binding.chipStatus.setChipBackgroundColorResource(backgroundColorRes);
        binding.chipStatus.setTextColor(ContextCompat.getColor(this, textColorRes));
    }

    private void setCategoryChip(String category) {
        String displayCategory = getCategoryDisplayName(category);
        binding.chipCategory.setText(displayCategory);
        binding.chipCategory.setChipBackgroundColorResource(R.color.chip_category_background);
        binding.chipCategory.setTextColor(ContextCompat.getColor(this, R.color.chip_category_text));
    }

    private void setPriorityChip(String priority) {
        String displayPriority = priority != null ? priority : "MEDIUM";
        binding.chipPriority.setText(displayPriority);
        
        int backgroundColorRes = R.color.chip_priority_background;
        int textColorRes = R.color.chip_priority_text;
        
        switch (displayPriority.toUpperCase()) {
            case "HIGH":
            case "URGENT":
                backgroundColorRes = R.color.chip_rejected_background;
                textColorRes = R.color.chip_rejected_text;
                break;
            case "LOW":
                backgroundColorRes = R.color.chip_resolved_background;
                textColorRes = R.color.chip_resolved_text;
                break;
        }
        
        binding.chipPriority.setChipBackgroundColorResource(backgroundColorRes);
        binding.chipPriority.setTextColor(ContextCompat.getColor(this, textColorRes));
    }

    private String getCategoryDisplayName(String category) {
        if (category == null) return "ALTE";
        
        switch (category.toUpperCase()) {
            case "TECHNICAL":
            case "MAINTENANCE":
                return "MENTENANTA";
            case "CLEANING":
                return "CURATENIE";
            case "SECURITY":
                return "SECURITATE";
            case "NOISE":
                return "ZGOMOT";
            case "OTHER":
                return "ALTE";
            default:
                return category;
        }
    }

    private void setCreatedDate(String createdAt) {
        if (createdAt == null || createdAt.isEmpty()) {
            binding.tvCreatedAt.setText("Data necunoscuta");
            return;
        }

        try {
            String dateOnly = createdAt.split("T")[0];
            binding.tvCreatedAt.setText(dateOnly);
        } catch (Exception e) {
            binding.tvCreatedAt.setText(createdAt);
        }
    }

    private void sendComment() {
        String message = binding.etComment.getText().toString().trim();
        
        if (message.isEmpty()) {
            binding.etComment.setError("Introdu un mesaj");
            return;
        }

        CreateCommentReq request = new CreateCommentReq(message);
        binding.btnSendComment.setEnabled(false);

        Call<TicketCommentDto> call = feedApi.addComment(ticketId, request);
        call.enqueue(new Callback<TicketCommentDto>() {
            @Override
            public void onResponse(Call<TicketCommentDto> call, Response<TicketCommentDto> response) {
                binding.btnSendComment.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    commentAdapter.addComment(response.body());
                    binding.etComment.setText("");
                    binding.tvNoComments.setVisibility(View.GONE);
                    Toast.makeText(TicketDetailActivity.this, "Comentariu adaugat cu succes", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "Failed to add comment: " + response.code());
                    String errorMsg = "HTTP " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        Log.w(TAG, "Could not read error body", e);
                    }
                    MessageSendingHelper.showSendingError(TicketDetailActivity.this, errorMsg, () -> sendComment());
                }
            }

            @Override
            public void onFailure(Call<TicketCommentDto> call, Throwable t) {
                binding.btnSendComment.setEnabled(true);
                Log.e(TAG, "Network error adding comment", t);
                MessageSendingHelper.showSendingError(TicketDetailActivity.this, t.getMessage(), () -> sendComment());
            }
        });
    }

    @Override
    public void onAttachmentDownload(TicketAttachmentDto attachment) {
        downloadAttachment(attachment);
    }
    
    private void downloadAttachment(TicketAttachmentDto attachment) {
        Toast.makeText(this, "📥 Descarc " + attachment.getFilename() + "...", Toast.LENGTH_SHORT).show();
        
        Call<ResponseBody> call = feedApi.downloadAttachment(ticketId, attachment.getId());
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        saveAttachmentToDownloads(response.body(), attachment.getFilename());
                        Toast.makeText(TicketDetailActivity.this, "✅ " + attachment.getFilename() + " descărcat!", Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        Log.e(TAG, "Error saving attachment", e);
                        Toast.makeText(TicketDetailActivity.this, "❌ Eroare salvare fișier", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Failed to download attachment: " + response.code());
                    Toast.makeText(TicketDetailActivity.this, "❌ Eroare descărcare fișier", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Network error downloading attachment", t);
                Toast.makeText(TicketDetailActivity.this, "❌ Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void saveAttachmentToDownloads(ResponseBody responseBody, String filename) throws IOException {
        File downloadsDir = getExternalFilesDir("Downloads");
        if (downloadsDir != null && !downloadsDir.exists()) {
            downloadsDir.mkdirs();
        }
        
        File file = new File(downloadsDir, filename);
        
        try (InputStream inputStream = responseBody.byteStream();
             FileOutputStream outputStream = new FileOutputStream(file)) {
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
        }
        
        Log.d(TAG, "Attachment saved to: " + file.getAbsolutePath());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
