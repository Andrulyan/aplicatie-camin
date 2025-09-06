package com.proiect.camin.ui.admin.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.textfield.TextInputEditText;

import com.proiect.camin.R;
import com.proiect.camin.model.dto.HousingRequestDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.adapter.HousingRequestViewAdapter;
import com.proiect.camin.ui.admin.dialog.HousingRequestDetailsDialog;

import java.util.ArrayList;
import java.util.List;

public class HousingRequestsManagementFragment extends Fragment {
    
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private View emptyView;
    private TextInputEditText etSearch;
    private HousingRequestViewAdapter adapter;
    private AdminService adminService;
    
    private List<HousingRequestDto> allRequests = new ArrayList<>();
    private List<HousingRequestDto> filteredRequests = new ArrayList<>();
    private String currentSearchQuery = "";
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_housing_requests_management, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupAdapter();
        loadHousingRequests();
    }
    
    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        emptyView = view.findViewById(R.id.emptyView);
        etSearch = view.findViewById(R.id.etSearch);
        
        adminService = new AdminService(getContext());
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        swipeRefresh.setOnRefreshListener(this::loadHousingRequests);
        
        // Setup search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                currentSearchQuery = s.toString().trim();
                filterRequests();
            }
        });
    }
    
    private void setupAdapter() {
        adapter = new HousingRequestViewAdapter(new ArrayList<>(), this::onRequestClick);
        recyclerView.setAdapter(adapter);
    }
    
    private void loadHousingRequests() {
        swipeRefresh.setRefreshing(true);
        
        android.util.Log.d("HousingRequests", "🚀 Starting to load housing requests...");
        
        // Try to load ALL housing requests using the admin dashboard endpoint
        adminService.getAllHousingRequests(0, 10000, new AdminService.AdminCallback<PageResponse<HousingRequestDto>>() {
            @Override
            public void onSuccess(PageResponse<HousingRequestDto> response) {
                android.util.Log.d("HousingRequests", "✅ SUCCESS! Got response: " + response);
                android.util.Log.d("HousingRequests", "📊 Total elements: " + (response != null ? response.getTotalElements() : "null"));
                android.util.Log.d("HousingRequests", "📦 Content size: " + (response != null && response.getContent() != null ? response.getContent().size() : "null/empty"));
                
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        
                        android.util.Log.d("HousingRequests", "🔄 On UI Thread - updating data");
                        
                        // Store ALL housing requests for admin review
                        allRequests.clear();
                        if (response != null && response.getContent() != null) {
                            allRequests.addAll(response.getContent());
                            android.util.Log.d("HousingRequests", "📋 Added " + allRequests.size() + " requests to allRequests list");
                        }
                        
                        android.util.Log.d("HousingRequests", "🔍 Calling filterRequests()...");
                        filterRequests();
                        Toast.makeText(getContext(), 
                            "Încărcate " + allRequests.size() + " cereri de cazare", 
                            Toast.LENGTH_SHORT).show();
                    });
                } else {
                    android.util.Log.w("HousingRequests", "⚠️ getActivity() is null - cannot update UI");
                }
            }
            
            @Override
            public void onError(String error) {
                android.util.Log.e("HousingRequests", "❌ ERROR: " + error);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(getContext(), "Eroare la încărcarea cererilor: " + error, Toast.LENGTH_LONG).show();
                        
                        // Fallback: Show empty message with suggestion
                        updateEmptyState(true);
                    });
                } else {
                    android.util.Log.w("HousingRequests", "⚠️ getActivity() is null in onError");
                }
            }
        });
    }
    
    private void onRequestClick(HousingRequestDto request) {
        // Simply show request details
        viewRequestDetails(request);
    }
    
    private void filterRequests() {
        android.util.Log.d("HousingRequests", "🔍 filterRequests() called - allRequests.size()=" + allRequests.size() + ", currentSearchQuery='" + currentSearchQuery + "'");
        filteredRequests.clear();
        
        if (currentSearchQuery.isEmpty()) {
            filteredRequests.addAll(allRequests);
            android.util.Log.d("HousingRequests", "📝 No search query - added all " + allRequests.size() + " requests to filtered list");
        } else {
            String query = currentSearchQuery.toLowerCase();
            for (HousingRequestDto request : allRequests) {
                boolean matches = false;
                
                // Search by student name
                if (request.getStudentFullName() != null && 
                    request.getStudentFullName().toLowerCase().contains(query)) {
                    matches = true;
                }
                
                // Search by student email  
                if (request.getStudentEmail() != null && 
                    request.getStudentEmail().toLowerCase().contains(query)) {
                    matches = true;
                }
                
                // Search by dorm preferences
                if (request.getDormPref1() != null && 
                    request.getDormPref1().toLowerCase().contains(query)) {
                    matches = true;
                }
                
                if (matches) {
                    filteredRequests.add(request);
                }
            }
        }
        
        android.util.Log.d("HousingRequests", "📊 Final filteredRequests.size()=" + filteredRequests.size());
        android.util.Log.d("HousingRequests", "🔄 Calling adapter.updateData() with " + filteredRequests.size() + " items");
        adapter.updateData(filteredRequests);
        updateEmptyState(filteredRequests.isEmpty());
        android.util.Log.d("HousingRequests", "✅ filterRequests() complete - isEmpty=" + filteredRequests.isEmpty());
    }
    
    private void viewRequestDetails(HousingRequestDto request) {
        // Show detailed dialog with student info, preferences, etc.
        if (getActivity() != null) {
            HousingRequestDetailsDialog dialog = new HousingRequestDetailsDialog(getActivity(), request);
            dialog.show();
        }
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
