package com.proiect.camin.ui.feed;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.proiect.camin.databinding.ActivityCreateThreadBinding;
import com.proiect.camin.model.dto.CreatePostReq;
import com.proiect.camin.model.dto.CreateThreadReq;
import com.proiect.camin.model.dto.ForumPostDto;
import com.proiect.camin.model.dto.ForumThreadDto;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateThreadActivity extends AppCompatActivity {
    private static final String TAG = "CreateThreadActivity";
    private ActivityCreateThreadBinding binding;
    private FeedApi feedApi;
    private long categoryId;
    private String categoryName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateThreadBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryId = getIntent().getLongExtra("categoryId", 0);
        categoryName = getIntent().getStringExtra("categoryName");

        setupToolbar();
        setupViews();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Thread nou in " + (categoryName != null ? categoryName : "Forum"));
        }
    }

    private void setupViews() {
        feedApi = RetrofitProvider.getFeedApi(this);
        
        binding.cancelButton.setOnClickListener(v -> finish());
        binding.createButton.setOnClickListener(v -> createThread());
    }

    private void createThread() {
        String title = binding.titleText.getText().toString().trim();
        String content = binding.contentText.getText().toString().trim();
        
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Introduceti titlul thread-ului", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.createButton.setEnabled(false);
        binding.cancelButton.setEnabled(false);
        
        CreateThreadReq request = new CreateThreadReq(title);
        Call<ForumThreadDto> call = feedApi.createThread(categoryId, request);
        
        call.enqueue(new Callback<ForumThreadDto>() {
            @Override
            public void onResponse(@NonNull Call<ForumThreadDto> call, @NonNull Response<ForumThreadDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ForumThreadDto thread = response.body();
                    
                    // If there's content, create the first post
                    if (!TextUtils.isEmpty(content)) {
                        createFirstPost(thread.getId(), content);
                    } else {
                        // No initial content, just finish successfully
                        finishSuccessfully();
                    }
                } else {
                    binding.createButton.setEnabled(true);
                    binding.cancelButton.setEnabled(true);
                    Log.e(TAG, "Failed to create thread: " + response.code());
                    Toast.makeText(CreateThreadActivity.this, "Eroare la crearea thread-ului", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ForumThreadDto> call, @NonNull Throwable t) {
                binding.createButton.setEnabled(true);
                binding.cancelButton.setEnabled(true);
                Log.e(TAG, "Network error creating thread", t);
                Toast.makeText(CreateThreadActivity.this, "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createFirstPost(Long threadId, String content) {
        CreatePostReq request = new CreatePostReq(threadId, content);
        Call<ForumPostDto> call = feedApi.createPost(threadId, request);
        
        call.enqueue(new Callback<ForumPostDto>() {
            @Override
            public void onResponse(@NonNull Call<ForumPostDto> call, @NonNull Response<ForumPostDto> response) {
                if (response.isSuccessful()) {
                    finishSuccessfully();
                } else {
                    // Thread was created but first post failed - still consider it success
                    Log.w(TAG, "Thread created but first post failed: " + response.code());
                    finishSuccessfully();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ForumPostDto> call, @NonNull Throwable t) {
                // Thread was created but first post failed - still consider it success
                Log.w(TAG, "Thread created but first post failed due to network error", t);
                finishSuccessfully();
            }
        });
    }

    private void finishSuccessfully() {
        Toast.makeText(this, "Thread creat cu succes", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
