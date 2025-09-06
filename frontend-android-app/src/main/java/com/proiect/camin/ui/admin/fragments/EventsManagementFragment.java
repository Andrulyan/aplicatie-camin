package com.proiect.camin.ui.admin.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.EventDto;
import com.proiect.camin.model.dto.EventSuggestionDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.adapter.EventsAdminAdapter;
import com.proiect.camin.ui.admin.adapter.EventSuggestionsAdminAdapter;
import com.proiect.camin.ui.admin.CreateEventActivity;

import android.content.Intent;
import java.util.ArrayList;
import java.util.List;

public class EventsManagementFragment extends Fragment {
    
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView recyclerView;
    private LinearLayout emptyView;
    private MaterialButton btnToggleView, btnAddEvent;
    private TextInputEditText etSearch;
    
    private AdminService adminService;
    private EventsAdminAdapter eventsAdapter;
    private EventSuggestionsAdminAdapter suggestionsAdapter;
    
    private boolean showingSuggestions = true; // Start with suggestions (moderation)
    private String currentSearchQuery = "";
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_events_management, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupAdapters();
        setupListeners();
        updateButtonStates();
        loadData();
    }
    
    private void initViews(View view) {
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        recyclerView = view.findViewById(R.id.recyclerView);
        emptyView = view.findViewById(R.id.emptyView);
        btnToggleView = view.findViewById(R.id.btnToggleView);
        btnAddEvent = view.findViewById(R.id.btnAddEvent);
        etSearch = view.findViewById(R.id.etSearch);
        
        adminService = new AdminService(getContext());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }
    
    private void setupAdapters() {
        eventsAdapter = new EventsAdminAdapter(new ArrayList<>(), this::onEventAction);
        suggestionsAdapter = new EventSuggestionsAdminAdapter(new ArrayList<>(), this::onSuggestionAction);
        
        // Start with suggestions view
        recyclerView.setAdapter(suggestionsAdapter);
    }
    
    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadData);
        
        btnToggleView.setOnClickListener(v -> {
            showingSuggestions = !showingSuggestions;
            updateButtonStates();
            switchAdapter();
            loadData();
        });
        
        btnAddEvent.setOnClickListener(v -> showAddEventDialog());
        
        // Search functionality
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            currentSearchQuery = etSearch.getText().toString().trim();
            loadData();
            return true;
        });
    }
    
    private void updateButtonStates() {
        if (showingSuggestions) {
            btnToggleView.setText("Afișează Evenimente");
            btnToggleView.setIcon(getContext().getDrawable(R.drawable.ic_event));
            btnAddEvent.setVisibility(View.GONE);
        } else {
            btnToggleView.setText("Afișează Propuneri");
            btnToggleView.setIcon(getContext().getDrawable(R.drawable.ic_assignment));
            btnAddEvent.setVisibility(View.VISIBLE);
        }
    }
    
    private void switchAdapter() {
        if (showingSuggestions) {
            recyclerView.setAdapter(suggestionsAdapter);
        } else {
            recyclerView.setAdapter(eventsAdapter);
        }
    }
    
    private void loadData() {
        swipeRefresh.setRefreshing(true);
        
        if (showingSuggestions) {
            loadSuggestions();
        } else {
            loadEvents();
        }
    }
    
    private void loadSuggestions() {
        adminService.getEventSuggestions(0, 50, "PENDING", new AdminService.AdminCallback<PageResponse<EventSuggestionDto>>() {
            @Override
            public void onSuccess(PageResponse<EventSuggestionDto> response) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        suggestionsAdapter.updateData(response.getContent());
                        updateEmptyState(response.getContent().isEmpty());
                    });
                }
            }
            
            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(getContext(), "Eroare la încărcarea propunerilor: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }
    
    private void loadEvents() {
        adminService.getAllEvents(0, 50, new AdminService.AdminCallback<PageResponse<EventDto>>() {
            @Override
            public void onSuccess(PageResponse<EventDto> response) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        eventsAdapter.updateData(response.getContent());
                        updateEmptyState(response.getContent().isEmpty());
                    });
                }
            }
            
            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(getContext(), "Eroare la încărcarea evenimentelor: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }
    
    private void onSuggestionAction(EventSuggestionDto suggestion, String action) {
        switch (action) {
            case "approve":
                approveSuggestion(suggestion);
                break;
            case "reject":
                rejectSuggestion(suggestion);
                break;
            case "view_details":
                viewSuggestionDetails(suggestion);
                break;
        }
    }
    
    private void onEventAction(EventDto event, String action) {
        switch (action) {
            case "edit":
                editEvent(event);
                break;
            case "delete":
                deleteEvent(event);
                break;
            case "view_details":
                viewEventDetails(event);
                break;
        }
    }
    
    private void approveSuggestion(EventSuggestionDto suggestion) {
        showApprovalDialog(suggestion, true);
    }
    
    private void rejectSuggestion(EventSuggestionDto suggestion) {
        showApprovalDialog(suggestion, false);
    }
    
    private void showApprovalDialog(EventSuggestionDto suggestion, boolean isApproval) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(isApproval ? "Aprobare propunere" : "Respingere propunere");
        builder.setMessage("Sunteți sigur că doriți să " + 
                          (isApproval ? "aprobați" : "respingeți") + 
                          " propunerea \"" + suggestion.getTitle() + "\"?");
        
        builder.setPositiveButton(isApproval ? "Aproba" : "Respinge", (dialog, which) -> {
            processSuggestion(suggestion.getId(), isApproval ? "APPROVED" : "REJECTED", "");
        });
        builder.setNegativeButton("Anulează", null);
        builder.show();
    }
    
    private void processSuggestion(Long suggestionId, String decision, String reason) {
        adminService.processEventSuggestion(suggestionId, decision, reason, new AdminService.AdminCallback<EventSuggestionDto>() {
            @Override
            public void onSuccess(EventSuggestionDto processedSuggestion) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Propunere procesată cu succes", Toast.LENGTH_SHORT).show();
                        loadData(); // Refresh the list
                    });
                }
            }
            
            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Eroare la procesarea propunerii: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
    }
    
    private void viewSuggestionDetails(EventSuggestionDto suggestion) {
        // TODO: Implement suggestion details dialog
        Toast.makeText(getContext(), "Detalii propunere: " + suggestion.getTitle(), Toast.LENGTH_SHORT).show();
    }
    
    private void editEvent(EventDto event) {
        Intent intent = new Intent(getContext(), CreateEventActivity.class);
        intent.putExtra("event_id", event.getId());
        intent.putExtra("event_title", event.getTitle());
        intent.putExtra("event_description", event.getDescription());
        intent.putExtra("event_location", event.getLocation());
        intent.putExtra("event_start_time", event.getStartAt());
        intent.putExtra("event_end_time", event.getEndAt());
        intent.putExtra("event_capacity", event.getCapacity());
        if (event.getTags() != null) {
            intent.putStringArrayListExtra("event_tags", new java.util.ArrayList<>(event.getTags()));
        }
        intent.putExtra("is_edit", true);
        startActivity(intent);
    }
    
    private void deleteEvent(EventDto event) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Ștergere eveniment");
        builder.setMessage("Sunteți sigur că doriți să ștergeți evenimentul \"" + event.getTitle() + "\"?");
        
        builder.setPositiveButton("Șterge", (dialog, which) -> {
            adminService.deleteEvent(event.getId(), new AdminService.AdminCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Eveniment șters cu succes", Toast.LENGTH_SHORT).show();
                            loadData(); // Refresh the list
                        });
                    }
                }
                
                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Eroare la ștergerea evenimentului: " + error, Toast.LENGTH_LONG).show();
                        });
                    }
                }
            });
        });
        builder.setNegativeButton("Anulează", null);
        builder.show();
    }
    
    private void viewEventDetails(EventDto event) {
        // TODO: Implement event details dialog
        Toast.makeText(getContext(), "Detalii eveniment: " + event.getTitle(), Toast.LENGTH_SHORT).show();
    }
    
    private void showAddEventDialog() {
        Intent intent = new Intent(getContext(), CreateEventActivity.class);
        startActivity(intent);
    }
    
    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }
}
