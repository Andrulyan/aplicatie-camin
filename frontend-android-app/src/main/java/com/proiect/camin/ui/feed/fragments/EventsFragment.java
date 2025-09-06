package com.proiect.camin.ui.feed.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.proiect.camin.databinding.FragmentEventsBinding;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.model.dto.EventSignupReq;
import com.proiect.camin.model.dto.EventSuggestionRequest;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.ui.feed.adapters.EventsAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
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
        // Create dialog layout
        View dialogView = LayoutInflater.from(getContext()).inflate(com.proiect.camin.R.layout.dialog_suggest_event, null);
        
        EditText etTitle = dialogView.findViewById(com.proiect.camin.R.id.etTitle);
        EditText etDescription = dialogView.findViewById(com.proiect.camin.R.id.etDescription);
        EditText etLocation = dialogView.findViewById(com.proiect.camin.R.id.etLocation);
        EditText etCapacity = dialogView.findViewById(com.proiect.camin.R.id.etCapacity);
        EditText etTags = dialogView.findViewById(com.proiect.camin.R.id.etTags);
        Button btnStartDate = dialogView.findViewById(com.proiect.camin.R.id.btnStartDate);
        Button btnStartTime = dialogView.findViewById(com.proiect.camin.R.id.btnStartTime);
        Button btnEndDate = dialogView.findViewById(com.proiect.camin.R.id.btnEndDate);
        Button btnEndTime = dialogView.findViewById(com.proiect.camin.R.id.btnEndTime);
        
        // Calendar instances for date/time selection
        Calendar startCalendar = Calendar.getInstance();
        Calendar endCalendar = Calendar.getInstance();
        endCalendar.add(Calendar.HOUR, 2); // Default 2 hours later
        
        // Update button texts with current selection
        updateDateTimeButtons(btnStartDate, btnStartTime, startCalendar);
        updateDateTimeButtons(btnEndDate, btnEndTime, endCalendar);
        
        // Date/Time picker listeners
        btnStartDate.setOnClickListener(v -> showDatePicker(startCalendar, () -> {
            updateDateTimeButtons(btnStartDate, btnStartTime, startCalendar);
        }));
        
        btnStartTime.setOnClickListener(v -> showTimePicker(startCalendar, () -> {
            updateDateTimeButtons(btnStartDate, btnStartTime, startCalendar);
        }));
        
        btnEndDate.setOnClickListener(v -> showDatePicker(endCalendar, () -> {
            updateDateTimeButtons(btnEndDate, btnEndTime, endCalendar);
        }));
        
        btnEndTime.setOnClickListener(v -> showTimePicker(endCalendar, () -> {
            updateDateTimeButtons(btnEndDate, btnEndTime, endCalendar);
        }));
        
        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("💡 Propune un eveniment")
            .setView(dialogView)
            .setPositiveButton("Trimite propunerea", null) // Set to null initially
            .setNegativeButton("Anulează", null)
            .create();
        
        dialog.show();
        
        // Override positive button to prevent auto-dismiss
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            submitEventSuggestion(dialog, etTitle, etDescription, etLocation, etCapacity, etTags, startCalendar, endCalendar);
        });
    }
    
    private void updateDateTimeButtons(Button dateBtn, Button timeBtn, Calendar calendar) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        
        dateBtn.setText(dateFormat.format(calendar.getTime()));
        timeBtn.setText(timeFormat.format(calendar.getTime()));
    }
    
    private void showDatePicker(Calendar calendar, Runnable onDateSelected) {
        new DatePickerDialog(requireContext(),
            (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                onDateSelected.run();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }
    
    private void showTimePicker(Calendar calendar, Runnable onTimeSelected) {
        new TimePickerDialog(requireContext(),
            (view, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                onTimeSelected.run();
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true // 24-hour format
        ).show();
    }
    
    private void submitEventSuggestion(androidx.appcompat.app.AlertDialog dialog, EditText etTitle, EditText etDescription, 
                                     EditText etLocation, EditText etCapacity, EditText etTags, 
                                     Calendar startCalendar, Calendar endCalendar) {
        
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String capacityStr = etCapacity.getText().toString().trim();
        String tagsStr = etTags.getText().toString().trim();
        
        // Basic validation
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Titlul este obligatoriu");
            return;
        }
        
        if (startCalendar.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(getContext(), "❌ Data de început trebuie să fie în viitor", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (endCalendar.getTimeInMillis() <= startCalendar.getTimeInMillis()) {
            Toast.makeText(getContext(), "❌ Data de sfârșit trebuie să fie după începutul evenimentului", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Parse capacity
        Integer capacity = null;
        if (!TextUtils.isEmpty(capacityStr)) {
            try {
                capacity = Integer.parseInt(capacityStr);
                if (capacity <= 0) {
                    etCapacity.setError("Capacitatea trebuie să fie pozitivă");
                    return;
                }
            } catch (NumberFormatException e) {
                etCapacity.setError("Capacitatea trebuie să fie un număr valid");
                return;
            }
        }
        
        // Parse tags
        List<String> tags = new ArrayList<>();
        if (!TextUtils.isEmpty(tagsStr)) {
            String[] tagArray = tagsStr.split(",");
            for (String tag : tagArray) {
                String trimmedTag = tag.trim();
                if (!trimmedTag.isEmpty()) {
                    tags.add(trimmedTag);
                }
            }
        }
        
        // Format dates for API (ISO format)
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        String startAt = isoFormat.format(startCalendar.getTime());
        String endAt = isoFormat.format(endCalendar.getTime());
        
        // Create request object
        EventSuggestionRequest request = new EventSuggestionRequest(title, description, startAt, endAt, location, capacity, tags);
        
        // Show loading state
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setText("Se trimite...");
        
        // Submit to API
        Call<Map<String, Object>> call = feedApi.suggestEvent(request);
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, @NonNull Response<Map<String, Object>> response) {
                dialog.dismiss();
                
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "✅ Propunerea ta a fost trimisă spre aprobare!", Toast.LENGTH_LONG).show();
                    Log.i(TAG, "Event suggestion submitted successfully: " + title);
                } else {
                    Toast.makeText(getContext(), "❌ Nu s-a putut trimite propunerea. Încearcă din nou.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to submit event suggestion: " + response.code());
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                dialog.dismiss();
                Toast.makeText(getContext(), "🔌 Probleme de conexiune. Încearcă din nou.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Network error submitting event suggestion", t);
            }
        });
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
