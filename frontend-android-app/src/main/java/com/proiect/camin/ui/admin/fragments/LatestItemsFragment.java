package com.proiect.camin.ui.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.ui.admin.LatestItemsAdapter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class LatestItemsFragment extends Fragment {
    private static final String ARG_ITEMS = "items";
    private static final String ARG_TYPE = "type";
    
    private List<?> items;
    private int itemType;
    private RecyclerView recyclerView;
    private LatestItemsAdapter adapter;
    
    public static LatestItemsFragment newInstance(List<?> items, int itemType) {
        LatestItemsFragment fragment = new LatestItemsFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ITEMS, (Serializable) items);
        args.putInt(ARG_TYPE, itemType);
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            items = (List<?>) getArguments().getSerializable(ARG_ITEMS);
            itemType = getArguments().getInt(ARG_TYPE);
        }
        
        if (items == null) {
            items = new ArrayList<>();
        }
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
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        adapter = new LatestItemsAdapter(getContext(), items, itemType);
        recyclerView.setAdapter(adapter);
        
        // Show empty state if no items
        View emptyView = view.findViewById(R.id.emptyView);
        if (items.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }
    
    public void updateData(List<?> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        if (adapter != null) {
            adapter.updateData(this.items);
            
            // Update empty state
            if (getView() != null) {
                View emptyView = getView().findViewById(R.id.emptyView);
                if (this.items.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    emptyView.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyView.setVisibility(View.GONE);
                }
            }
        }
    }
}
