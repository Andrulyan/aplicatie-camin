package com.proiect.camin.ui.feed;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.databinding.ActivityMyTicketsBinding;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.model.dto.TicketDto;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyTicketsActivity extends AppCompatActivity {
    private static final String TAG = "MyTicketsActivity";
    private ActivityMyTicketsBinding binding;
    private FeedApi feedApi;
    private TicketAdapter ticketAdapter;
    
    private int currentPage = 0;
    private boolean isLoading = false;
    private boolean hasMorePages = true;
    private static final int PAGE_SIZE = 20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyTicketsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        feedApi = RetrofitProvider.getFeedApi(this);
        
        setupToolbar();
        setupRecyclerView();
        setupSwipeRefresh();
        
        loadTickets(true);
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Tichetele mele");
        }
    }

    private void setupRecyclerView() {
        ticketAdapter = new TicketAdapter();
        ticketAdapter.setOnTicketClickListener(this::onTicketClick);
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        binding.recyclerViewTickets.setLayoutManager(layoutManager);
        binding.recyclerViewTickets.setAdapter(ticketAdapter);
        
        // Add scroll listener for pagination
        binding.recyclerViewTickets.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                
                if (!isLoading && hasMorePages) {
                    LinearLayoutManager manager = (LinearLayoutManager) recyclerView.getLayoutManager();
                    if (manager != null) {
                        int visibleItemCount = manager.getChildCount();
                        int totalItemCount = manager.getItemCount();
                        int firstVisibleItemPosition = manager.findFirstVisibleItemPosition();
                        
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 5) {
                            loadTickets(false);
                        }
                    }
                }
            }
        });
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            currentPage = 0;
            hasMorePages = true;
            loadTickets(true);
        });
    }

    private void loadTickets(boolean isRefresh) {
        if (isLoading) return;
        
        isLoading = true;
        
        if (isRefresh) {
            currentPage = 0;
            binding.progressBar.setVisibility(View.VISIBLE);
        }

        Call<PageResponse<TicketDto>> call = feedApi.getMyTickets(currentPage, PAGE_SIZE);
        call.enqueue(new Callback<PageResponse<TicketDto>>() {
            @Override
            public void onResponse(Call<PageResponse<TicketDto>> call, Response<PageResponse<TicketDto>> response) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    PageResponse<TicketDto> pageResponse = response.body();
                    
                    if (isRefresh) {
                        ticketAdapter.setTickets(pageResponse.getContent());
                        currentPage = 0;
                    } else {
                        ticketAdapter.addTickets(pageResponse.getContent());
                    }
                    
                    currentPage++;
                    hasMorePages = !pageResponse.isLast();
                    
                    // Show/hide empty state
                    if (pageResponse.getContent().isEmpty() && currentPage == 1) {
                        binding.tvEmptyState.setVisibility(View.VISIBLE);
                        binding.recyclerViewTickets.setVisibility(View.GONE);
                    } else {
                        binding.tvEmptyState.setVisibility(View.GONE);
                        binding.recyclerViewTickets.setVisibility(View.VISIBLE);
                    }
                    
                } else {
                    Log.e(TAG, "Failed to load tickets: " + response.code());
                    Toast.makeText(MyTicketsActivity.this, "Eroare la incarcarea tichetelor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PageResponse<TicketDto>> call, Throwable t) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                
                Log.e(TAG, "Network error loading tickets", t);
                Toast.makeText(MyTicketsActivity.this, "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onTicketClick(TicketDto ticket) {
        Intent intent = new Intent(this, TicketDetailActivity.class);
        intent.putExtra(TicketDetailActivity.EXTRA_TICKET_ID, ticket.getId());
        startActivity(intent);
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
