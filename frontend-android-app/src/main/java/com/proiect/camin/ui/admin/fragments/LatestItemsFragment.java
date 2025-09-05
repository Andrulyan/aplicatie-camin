package com.proiect.camin.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.ui.admin.AdminDashboardViewModel;
import com.proiect.camin.ui.admin.LatestItemsAdapter;
import java.util.ArrayList;
import java.util.List;

public class LatestItemsFragment extends Fragment {
    private static final String ARG_TYPE = "type";
    
    private int itemType;
    private RecyclerView recyclerView;
    private LatestItemsAdapter adapter;
    private View emptyView;
    private AdminDashboardViewModel viewModel;
    
    public static LatestItemsFragment newInstance(int itemType) {
        LatestItemsFragment fragment = new LatestItemsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TYPE, itemType);
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            itemType = getArguments().getInt(ARG_TYPE);
        }
        
        // Get shared ViewModel from parent Activity
        viewModel = new ViewModelProvider(requireActivity()).get(AdminDashboardViewModel.class);
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_latest_items, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        emptyView = view.findViewById(R.id.emptyView);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        // Initialize adapter with empty list
        adapter = new LatestItemsAdapter(getContext(), new ArrayList<>(), itemType);
        recyclerView.setAdapter(adapter);
        
        // Observe the appropriate LiveData based on fragment type
        observeData();
        
        // Initially show empty state until data loads
        updateEmptyState(new ArrayList<>());
    }
    
    private void observeData() {
        switch (itemType) {
            case LatestItemsAdapter.REQUEST_TYPE:
                viewModel.getLatestRequests().observe(getViewLifecycleOwner(), this::updateData);
                break;
            case LatestItemsAdapter.TICKET_TYPE:
                viewModel.getLatestTickets().observe(getViewLifecycleOwner(), this::updateData);
                break;
            case LatestItemsAdapter.PAYMENT_TYPE:
                viewModel.getLatestPayments().observe(getViewLifecycleOwner(), this::updateData);
                break;
            case LatestItemsAdapter.EVENT_TYPE:
                viewModel.getLatestEvents().observe(getViewLifecycleOwner(), this::updateData);
                break;
            default:
                // Default to empty list for unknown types
                updateData(new ArrayList<>());
                break;
        }
    }
    
    private void updateData(List<?> newItems) {
        if (adapter != null && newItems != null) {
            adapter.updateData(newItems);
            updateEmptyState(newItems);
        }
    }
    
    private void updateEmptyState(List<?> items) {
        if (recyclerView != null && emptyView != null) {
            if (items == null || items.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
            }
        }
    }
}
