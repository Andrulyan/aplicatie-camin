package com.proiect.camin.ui.feed.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.proiect.camin.databinding.FragmentEventsBinding;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.model.dto.EventSignupReq;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.ui.feed.adapters.EventsAdapter;

import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventsFragment extends Fragment implements EventsAdapter.OnEventActionListener {
    private static final String TAG = "EventsFragment";
    private FragmentEventsBinding binding;
    private EventsAdapter adapter;
    private FeedApi feedApi;
    private int currentPage = 0;
    private boolean isLoading = false;
    private boolean isSignupInProgress = false;
    
    // Polling mechanism (30-45 seconds random interval)
    private Handler pollHandler = new Handler(Looper.getMainLooper());
    private Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            if (isAdded() && !isLoading) {
                Log.d(TAG, "Auto-refreshing events (30-45s poll)");
                refreshData();
            }
            // Random interval between 30-45 seconds
            int randomInterval = 30000 + (int) (Math.random() * 15000); // 30000-45000ms
            pollHandler.postDelayed(this, randomInterval);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEventsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        feedApi = RetrofitProvider.getFeedApi(requireContext());
        setupRecyclerView();
        setupSwipeRefresh();
        setupSuggestEventButton();
        loadEvents();
        startPolling();
    }

    private void setupRecyclerView() {
        adapter = new EventsAdapter(new ArrayList<>(), this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);
    }

    private void refreshData() {
        currentPage = 0;
        loadEvents();
    }

    private void loadEvents() {
        if (isLoading) return;
        
        isLoading = true;
        binding.progressBar.setVisibility(View.VISIBLE);

        Call<PageResponse<EventDto>> call = feedApi.getEvents(currentPage, 20);
        call.enqueue(new Callback<PageResponse<EventDto>>() {
            @Override
            public void onResponse(@NonNull Call<PageResponse<EventDto>> call, @NonNull Response<PageResponse<EventDto>> response) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    PageResponse<EventDto> pageResponse = response.body();
                    if (currentPage == 0) {
                        adapter.updateData(pageResponse.getContent());
                    } else {
                        adapter.addData(pageResponse.getContent());
                    }
                    currentPage++;
                    updateLastUpdateTimestamp();
                } else {
                    Log.e(TAG, "Failed to load events: " + response.code());
                    Toast.makeText(getContext(), "❌ Nu se pot încărca evenimentele", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PageResponse<EventDto>> call, @NonNull Throwable t) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Network error loading events", t);
                Toast.makeText(getContext(), "🔌 Probleme de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEventSignup(EventDto event, String status) {
        // Prevent multiple simultaneous requests
        if (isSignupInProgress) {
            Toast.makeText(getContext(), "⏳ Actualizăm...", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Store original status for rollback
        String originalStatus = event.getUserSignupStatus();
        
        // Set loading state
        isSignupInProgress = true;
        adapter.setEventLoading(event.getId(), true);
        
        // Optimistic UI update
        event.setUserSignupStatus(status);
        adapter.notifyDataSetChanged();
        
        EventSignupReq request = new EventSignupReq(status);
        Call<Void> call = feedApi.signupForEvent(event.getId(), request);
        
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                isSignupInProgress = false;
                adapter.setEventLoading(event.getId(), false);
                
                if (response.isSuccessful()) {
                    // Re-fetch server state to ensure consistency
                    refreshEventFromServer(event.getId());
                    Toast.makeText(getContext(), "✅ " + status + " confirmat!", Toast.LENGTH_SHORT).show();
                } else {
                    // Rollback optimistic update on failure
                    event.setUserSignupStatus(originalStatus);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(getContext(), "❌ Nu s-a putut actualiza", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                isSignupInProgress = false;
                adapter.setEventLoading(event.getId(), false);
                
                // Rollback optimistic update on failure
                event.setUserSignupStatus(originalStatus);
                adapter.notifyDataSetChanged();
                
                Log.e(TAG, "Error updating event signup", t);
                Toast.makeText(getContext(), "🔌 Conexiune întreruptă", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void refreshEventFromServer(Long eventId) {
        // Re-fetch single event from server to sync state
        Call<EventDto> call = feedApi.getEvent(eventId);
        call.enqueue(new Callback<EventDto>() {
            @Override
            public void onResponse(@NonNull Call<EventDto> call, @NonNull Response<EventDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    EventDto serverEvent = response.body();
                    adapter.updateSingleEvent(serverEvent);
                    Log.d(TAG, "Event " + eventId + " synced from server: " + serverEvent.getUserSignupStatus());
                }
            }

            @Override
            public void onFailure(@NonNull Call<EventDto> call, @NonNull Throwable t) {
                Log.w(TAG, "Failed to sync event " + eventId + " from server", t);
            }
        });
    }

    private void setupSuggestEventButton() {
        binding.btnSuggestEvent.setOnClickListener(v -> {
            showSuggestEventDialog();
        });
    }

    private void showSuggestEventDialog() {
        Toast.makeText(getContext(), "💡 Propune Eveniment - în curând!", Toast.LENGTH_SHORT).show();
        // TODO: Implement event suggestion dialog
    }

    private void startPolling() {
        int initialDelay = 30000 + (int) (Math.random() * 15000); // 30-45s initial delay
        pollHandler.postDelayed(pollRunnable, initialDelay);
        Log.d(TAG, "Started 30-45s polling for events");
    }

    private void stopPolling() {
        pollHandler.removeCallbacks(pollRunnable);
        Log.d(TAG, "Stopped events polling");
    }

    private void updateLastUpdateTimestamp() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        String currentTime = timeFormat.format(new Date());
        binding.tvLastUpdate.setText("Ultima actualizare: " + currentTime);
        binding.tvLastUpdate.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopPolling(); // Clean up polling when fragment is destroyed
        binding = null;
    }
}
