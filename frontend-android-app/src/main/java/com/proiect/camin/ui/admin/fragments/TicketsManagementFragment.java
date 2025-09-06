package com.proiect.camin.ui.admin.fragments;

import android.content.Intent;
import android.os.Bundle;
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

import com.proiect.camin.R;
import com.proiect.camin.model.dto.TicketDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.TicketManagementActivity;
import com.proiect.camin.ui.admin.adapter.TicketsManagementAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketsManagementFragment extends Fragment {
    
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private View emptyView;
    private TicketsManagementAdapter adapter;
    private FeedApi feedApi;
    private AdminService adminService;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tickets_management, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupAdapter();
        loadTickets();
    }
    
    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        emptyView = view.findViewById(R.id.emptyView);
        
        feedApi = RetrofitProvider.getFeedApi(getContext());
        adminService = new AdminService(getContext());
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        swipeRefresh.setOnRefreshListener(this::loadTickets);
    }
    
    private void setupAdapter() {
        adapter = new TicketsManagementAdapter(new ArrayList<>(), this::onTicketAction);
        recyclerView.setAdapter(adapter);
    }
    
    private void loadTickets() {
        swipeRefresh.setRefreshing(true);
        
        // Load all tickets for admin management
        feedApi.getAllTickets().enqueue(new Callback<PageResponse<TicketDto>>() {
            @Override
            public void onResponse(Call<PageResponse<TicketDto>> call, Response<PageResponse<TicketDto>> response) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            List<TicketDto> tickets = response.body().getContent();
                            adapter.updateData(tickets);
                            updateEmptyState(tickets.isEmpty());
                        } else {
                            Toast.makeText(getContext(), "Eroare la încărcarea tichetelor", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
            
            @Override
            public void onFailure(Call<PageResponse<TicketDto>> call, Throwable t) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(getContext(), "Eroare de conexiune", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }
    
    private void onTicketAction(TicketDto ticket, String action) {
        switch (action) {
            case "manage":
                openTicketManagement(ticket);
                break;
            case "close":
                closeTicket(ticket);
                break;
            case "assign":
                assignTicket(ticket);
                break;
        }
    }
    
    private void openTicketManagement(TicketDto ticket) {
        Intent intent = new Intent(getContext(), TicketManagementActivity.class);
        intent.putExtra("ticketId", ticket.getId());
        startActivity(intent);
    }
    
    private void closeTicket(TicketDto ticket) {
        adminService.updateTicketStatus(ticket.getId(), "CLOSED", 
            new AdminService.AdminCallback<TicketDto>() {
                @Override
                public void onSuccess(TicketDto updatedTicket) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Tichet închis", Toast.LENGTH_SHORT).show();
                            loadTickets(); // Refresh list
                        });
                    }
                }
                
                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Eroare: " + error, Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
    }
    
    private void assignTicket(TicketDto ticket) {
        adminService.updateTicketStatus(ticket.getId(), "IN_PROGRESS",
            new AdminService.AdminCallback<TicketDto>() {
                @Override
                public void onSuccess(TicketDto updatedTicket) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Tichet preluat", Toast.LENGTH_SHORT).show();
                            loadTickets(); // Refresh list
                        });
                    }
                }
                
                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Eroare: " + error, Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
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
    
    @Override
    public void onResume() {
        super.onResume();
        // Refresh when returning from ticket management
        loadTickets();
    }
}
