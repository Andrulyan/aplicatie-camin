package com.proiect.camin.ui.feed;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ActivityReportIssueBinding;
import com.proiect.camin.model.dto.CreateTicketReq;
import com.proiect.camin.model.dto.TicketAttachmentDto;
import com.proiect.camin.model.dto.TicketDto;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportIssueActivity extends AppCompatActivity {
    private static final String TAG = "ReportIssueActivity";
    private static final int MAX_ATTACHMENTS = 3;
    
    private ActivityReportIssueBinding binding;
    private FeedApi feedApi;
    
    // Attachments handling
    private List<Uri> selectedAttachments = new ArrayList<>();
    private AttachmentPreviewAdapter attachmentAdapter;
    private Uri currentPhotoUri;
    
    // Activity Result Launchers
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReportIssueBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        feedApi = RetrofitProvider.getFeedApi(this);
        
        initializeLaunchers();
        setupToolbar();
        setupCategorySpinner();
        setupButtons();
        setupAttachments();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Raporteaza problema");
        }
    }

    private void setupCategorySpinner() {
        String[] categories = {
            "Selecteaza categoria...",
            "Probleme tehnice",
            "Curatenie",
            "Mentenanta",
            "Securitate",
            "Zgomot",
            "Alte probleme"
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(adapter);
    }

    private void setupButtons() {
        binding.btnSubmit.setOnClickListener(v -> submitTicket());
        binding.btnViewMyTickets.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyTicketsActivity.class);
            startActivity(intent);
        });
        
        binding.btnCamera.setOnClickListener(v -> openCamera());
        binding.btnGallery.setOnClickListener(v -> openGallery());
    }

    private void submitTicket() {
        String category = getSelectedCategory();
        String title = binding.etTitle.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();

        // Validation
        if (category == null) {
            Toast.makeText(this, "Selecteaza o categorie", Toast.LENGTH_SHORT).show();
            return;
        }

        if (title.isEmpty()) {
            binding.etTitle.setError("Titlul este obligatoriu");
            return;
        }

        if (description.isEmpty()) {
            binding.etDescription.setError("Descrierea este obligatorie");
            return;
        }

        // Create ticket request
        CreateTicketReq request = new CreateTicketReq(category, title, description, null, null);

        binding.btnSubmit.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        Call<TicketDto> call = feedApi.createTicket(request);
        call.enqueue(new Callback<TicketDto>() {
            @Override
            public void onResponse(Call<TicketDto> call, Response<TicketDto> response) {
                binding.btnSubmit.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    TicketDto ticket = response.body();
                    Toast.makeText(ReportIssueActivity.this, "✅ Tichet creat cu succes!", Toast.LENGTH_SHORT).show();
                    
                    // Upload attachments if any
                    if (!selectedAttachments.isEmpty()) {
                        uploadAttachments(ticket.getId());
                    } else {
                        clearForm();
                    }
                } else {
                    Log.e(TAG, "Failed to create ticket: " + response.code());
                    Toast.makeText(ReportIssueActivity.this, "❌ Eroare la crearea tichetului", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TicketDto> call, Throwable t) {
                binding.btnSubmit.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Network error creating ticket", t);
                Toast.makeText(ReportIssueActivity.this, "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getSelectedCategory() {
        int position = binding.spinnerCategory.getSelectedItemPosition();
        if (position == 0) return null; // "Selecteaza categoria..."
        
        // Map display names to backend enum values
        String[] categories = {"", "MAINTENANCE", "CLEANING", "MAINTENANCE", "SECURITY", "NOISE", "OTHER"};
        return categories[position];
    }

    private void clearForm() {
        binding.spinnerCategory.setSelection(0);
        binding.etTitle.setText("");
        binding.etDescription.setText("");
        selectedAttachments.clear();
        attachmentAdapter.notifyDataSetChanged();
        updateAttachmentsVisibility();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    // =========================== ATTACHMENT HANDLING ===========================
    
    private void initializeLaunchers() {
        // Permission launcher
        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                openCamera();
            } else {
                Toast.makeText(this, "📷 Permisiune camera necesară", Toast.LENGTH_SHORT).show();
            }
        });
        
        // Camera launcher
        cameraLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && currentPhotoUri != null) {
                addAttachment(currentPhotoUri);
            }
        });
        
        // Gallery launcher
        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri selectedUri = result.getData().getData();
                if (selectedUri != null) {
                    addAttachment(selectedUri);
                }
            }
        });
    }
    
    private void setupAttachments() {
        attachmentAdapter = new AttachmentPreviewAdapter(selectedAttachments, this::removeAttachment);
        binding.recyclerViewAttachments.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.recyclerViewAttachments.setAdapter(attachmentAdapter);
    }
    
    private void openCamera() {
        if (selectedAttachments.size() >= MAX_ATTACHMENTS) {
            Toast.makeText(this, "📷 Maxim " + MAX_ATTACHMENTS + " imagini", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Check camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.CAMERA);
            return;
        }
        
        // Create file for camera image
        try {
            File photoFile = createImageFile();
            currentPhotoUri = FileProvider.getUriForFile(this, "com.proiect.camin.fileprovider", photoFile);
            
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri);
            
            if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                cameraLauncher.launch(cameraIntent);
            } else {
                Toast.makeText(this, "📷 Camera indisponibilă", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException ex) {
            Log.e(TAG, "Error creating photo file", ex);
            Toast.makeText(this, "❌ Eroare camera", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void openGallery() {
        if (selectedAttachments.size() >= MAX_ATTACHMENTS) {
            Toast.makeText(this, "🖼️ Maxim " + MAX_ATTACHMENTS + " imagini", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryIntent.setType("image/*");
        
        if (galleryIntent.resolveActivity(getPackageManager()) != null) {
            galleryLauncher.launch(galleryIntent);
        } else {
            Toast.makeText(this, "🖼️ Galerie indisponibilă", Toast.LENGTH_SHORT).show();
        }
    }
    
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir("Pictures");
        
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }
        
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }
    
    private void addAttachment(Uri uri) {
        if (selectedAttachments.size() < MAX_ATTACHMENTS && !selectedAttachments.contains(uri)) {
            selectedAttachments.add(uri);
            attachmentAdapter.notifyItemInserted(selectedAttachments.size() - 1);
            updateAttachmentsVisibility();
            Toast.makeText(this, "✅ Imagine adăugată (" + selectedAttachments.size() + "/" + MAX_ATTACHMENTS + ")", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void removeAttachment(int position) {
        if (position >= 0 && position < selectedAttachments.size()) {
            selectedAttachments.remove(position);
            attachmentAdapter.notifyItemRemoved(position);
            updateAttachmentsVisibility();
            Toast.makeText(this, "🗑️ Imagine ștearsă", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void updateAttachmentsVisibility() {
        binding.recyclerViewAttachments.setVisibility(selectedAttachments.isEmpty() ? View.GONE : View.VISIBLE);
    }
    
    private void uploadAttachments(Long ticketId) {
        Toast.makeText(this, "📤 Uploadez imagini...", Toast.LENGTH_SHORT).show();
        uploadNextAttachment(ticketId, 0);
    }
    
    private void uploadNextAttachment(Long ticketId, int index) {
        if (index >= selectedAttachments.size()) {
            // All uploads completed
            Toast.makeText(this, "✅ Toate imaginile încărcate!", Toast.LENGTH_SHORT).show();
            clearForm();
            return;
        }
        
        Uri uri = selectedAttachments.get(index);
        
        try {
            File file = uriToFile(uri);
            if (file == null) {
                Log.e(TAG, "Failed to convert URI to file: " + uri);
                uploadNextAttachment(ticketId, index + 1);
                return;
            }
            
            RequestBody requestBody = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part part = MultipartBody.Part.createFormData("file", file.getName(), requestBody);
            
            Call<TicketAttachmentDto> call = feedApi.uploadAttachment(ticketId, part);
            call.enqueue(new Callback<TicketAttachmentDto>() {
                @Override
                public void onResponse(Call<TicketAttachmentDto> call, Response<TicketAttachmentDto> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Attachment " + (index + 1) + " uploaded successfully");
                        uploadNextAttachment(ticketId, index + 1);
                    } else {
                        Log.e(TAG, "Failed to upload attachment " + (index + 1) + ": " + response.code());
                        Toast.makeText(ReportIssueActivity.this, "⚠️ Imaginea " + (index + 1) + " nu s-a încărcat", Toast.LENGTH_SHORT).show();
                        uploadNextAttachment(ticketId, index + 1);
                    }
                }
                
                @Override
                public void onFailure(Call<TicketAttachmentDto> call, Throwable t) {
                    Log.e(TAG, "Network error uploading attachment " + (index + 1), t);
                    Toast.makeText(ReportIssueActivity.this, "❌ Eroare upload imaginea " + (index + 1), Toast.LENGTH_SHORT).show();
                    uploadNextAttachment(ticketId, index + 1);
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "Error preparing attachment for upload", e);
            uploadNextAttachment(ticketId, index + 1);
        }
    }
    
    private File uriToFile(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            
            File tempFile = File.createTempFile("upload", ".jpg", getCacheDir());
            FileOutputStream outputStream = new FileOutputStream(tempFile);
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            
            inputStream.close();
            outputStream.close();
            
            return tempFile;
        } catch (IOException e) {
            Log.e(TAG, "Error converting URI to file", e);
            return null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
