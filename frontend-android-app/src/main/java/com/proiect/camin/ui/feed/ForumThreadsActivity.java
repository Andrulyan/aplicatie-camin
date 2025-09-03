package com.proiect.camin.ui.feed;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.proiect.camin.databinding.ActivityForumThreadsBinding;
import com.proiect.camin.model.dto.ForumThreadDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.ui.feed.adapters.ForumThreadsAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForumThreadsActivity extends AppCompatActivity implements ForumThreadsAdapter.OnThreadClickListener {
    private static final String TAG = "ForumThreadsActivity";
    private ActivityForumThreadsBinding binding;
    private ForumThreadsAdapter adapter;
    private FeedApi feedApi;
    private long categoryId;
    private String categoryName;
    private boolean isLoading = false;
    private int currentPage = 0;
    private static final int PAGE_SIZE = 20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForumThreadsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryId = getIntent().getLongExtra("categoryId", 0);
        categoryName = getIntent().getStringExtra("categoryName");

        setupToolbar(categoryName);
        setupViews();
        loadThreads();
    }

    private void setupToolbar(String categoryName) {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(categoryName != null ? categoryName : "Forum Threads");
        }
    }

    private void setupViews() {
        feedApi = RetrofitProvider.getFeedApi(this);
        
        // Setup RecyclerView
        adapter = new ForumThreadsAdapter(new ArrayList<>(), this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
        
        // Setup SwipeRefresh
        binding.swipeRefresh.setOnRefreshListener(this::refreshThreads);
        
        // Setup FAB
        binding.fab.setOnClickListener(v -> openCreateThread());
    }

    private void loadThreads() {
        if (isLoading) return;
        
        isLoading = true;
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyView.setVisibility(View.GONE);

        Call<PageResponse<ForumThreadDto>> call = feedApi.getThreadsInCategory(categoryId, currentPage, PAGE_SIZE);
        call.enqueue(new Callback<PageResponse<ForumThreadDto>>() {
            @Override
            public void onResponse(@NonNull Call<PageResponse<ForumThreadDto>> call, @NonNull Response<PageResponse<ForumThreadDto>> response) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    PageResponse<ForumThreadDto> pageResponse = response.body();
                    List<ForumThreadDto> threads = pageResponse.getContent();
                    
                    if (threads != null && !threads.isEmpty()) {
                        adapter.updateData(threads);
                        binding.emptyView.setVisibility(View.GONE);
                    } else {
                        binding.emptyView.setVisibility(View.VISIBLE);
                    }
                } else {
                    Log.e(TAG, "Failed to load threads: " + response.code());
                    Toast.makeText(ForumThreadsActivity.this, "Eroare la incarcarea thread-urilor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PageResponse<ForumThreadDto>> call, @NonNull Throwable t) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Network error loading threads", t);
                Toast.makeText(ForumThreadsActivity.this, "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshThreads() {
        currentPage = 0;
        loadThreads();
    }

    private void openCreateThread() {
        Intent intent = new Intent(this, CreateThreadActivity.class);
        intent.putExtra("categoryId", categoryId);
        intent.putExtra("categoryName", categoryName);
        startActivityForResult(intent, 1001);
    }

    @Override
    public void onThreadClick(ForumThreadDto thread) {
        Intent intent = new Intent(this, ThreadPostsActivity.class);
        intent.putExtra("threadId", thread.getId());
        intent.putExtra("threadTitle", thread.getTitle());
        intent.putExtra("isLocked", thread.getIsLocked() != null ? thread.getIsLocked() : false);
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            // Thread created, refresh list
            refreshThreads();
        }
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
