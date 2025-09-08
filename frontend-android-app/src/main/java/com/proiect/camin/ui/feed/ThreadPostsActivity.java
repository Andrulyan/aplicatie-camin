package com.proiect.camin.ui.feed;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import com.proiect.camin.utils.MessageSendingHelper;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.proiect.camin.databinding.ActivityThreadPostsBinding;
import com.proiect.camin.model.dto.CreatePostReq;
import com.proiect.camin.model.dto.ForumPostDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.ui.feed.adapters.ForumPostsAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ThreadPostsActivity extends AppCompatActivity {
    private static final String TAG = "ThreadPostsActivity";
    private ActivityThreadPostsBinding binding;
    private ForumPostsAdapter adapter;
    private FeedApi feedApi;
    private long threadId;
    private String threadTitle;
    private boolean isLocked;
    private boolean isLoading = false;
    private int currentPage = 0;
    private static final int PAGE_SIZE = 50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityThreadPostsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        threadId = getIntent().getLongExtra("threadId", 0);
        threadTitle = getIntent().getStringExtra("threadTitle");
        isLocked = getIntent().getBooleanExtra("isLocked", false);

        setupToolbar();
        setupViews();
        loadPosts();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(threadTitle != null ? threadTitle : "Thread Posts");
        }
    }

    private void setupViews() {
        feedApi = RetrofitProvider.getFeedApi(this);
        
        // Setup RecyclerView
        adapter = new ForumPostsAdapter(new ArrayList<>());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
        
        // Setup SwipeRefresh
        binding.swipeRefresh.setOnRefreshListener(this::refreshPosts);
        
        // Setup reply section
        if (isLocked) {
            binding.replySection.setVisibility(View.GONE);
        } else {
            binding.sendButton.setOnClickListener(v -> sendReply());
        }
    }

    private void loadPosts() {
        if (isLoading) return;
        
        isLoading = true;
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyView.setVisibility(View.GONE);

        Call<PageResponse<ForumPostDto>> call = feedApi.getPostsInThread(threadId, currentPage, PAGE_SIZE);
        call.enqueue(new Callback<PageResponse<ForumPostDto>>() {
            @Override
            public void onResponse(@NonNull Call<PageResponse<ForumPostDto>> call, @NonNull Response<PageResponse<ForumPostDto>> response) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    PageResponse<ForumPostDto> pageResponse = response.body();
                    List<ForumPostDto> posts = pageResponse.getContent();
                    
                    if (posts != null && !posts.isEmpty()) {
                        adapter.updateData(posts);
                        binding.emptyView.setVisibility(View.GONE);
                        // Scroll to bottom to show latest posts
                        binding.recyclerView.scrollToPosition(posts.size() - 1);
                    } else {
                        binding.emptyView.setVisibility(View.VISIBLE);
                    }
                } else {
                    Log.e(TAG, "Failed to load posts: " + response.code());
                    Toast.makeText(ThreadPostsActivity.this, "Eroare la incarcarea postarilor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PageResponse<ForumPostDto>> call, @NonNull Throwable t) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Network error loading posts", t);
                Toast.makeText(ThreadPostsActivity.this, "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshPosts() {
        currentPage = 0;
        loadPosts();
    }

    private void sendReply() {
        String content = binding.replyText.getText().toString().trim();
        
        if (TextUtils.isEmpty(content)) {
            Toast.makeText(this, "Introduceti continutul postarrii", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.sendButton.setEnabled(false);
        
        CreatePostReq request = new CreatePostReq(threadId, content);
        Call<ForumPostDto> call = feedApi.createPost(threadId, request);
        
        call.enqueue(new Callback<ForumPostDto>() {
            @Override
            public void onResponse(@NonNull Call<ForumPostDto> call, @NonNull Response<ForumPostDto> response) {
                binding.sendButton.setEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    // Clear the reply text
                    binding.replyText.setText("");
                    
                    // Add the new post to the list
                    adapter.addPost(response.body());
                    
                    // Scroll to the new post
                    binding.recyclerView.scrollToPosition(adapter.getItemCount() - 1);
                    
                    Toast.makeText(ThreadPostsActivity.this, "Postare trimisa cu succes", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "Failed to create post: " + response.code());
                    String errorMsg = "HTTP " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        Log.w(TAG, "Could not read error body", e);
                    }
                    MessageSendingHelper.showSendingError(ThreadPostsActivity.this, errorMsg, () -> sendReply());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ForumPostDto> call, @NonNull Throwable t) {
                binding.sendButton.setEnabled(true);
                Log.e(TAG, "Network error creating post", t);
                MessageSendingHelper.showSendingError(ThreadPostsActivity.this, t.getMessage(), () -> sendReply());
            }
        });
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
