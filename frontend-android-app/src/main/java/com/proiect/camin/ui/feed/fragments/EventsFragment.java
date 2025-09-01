package com.proiect.camin.ui.feed.fragments;

import android.os.Bundle;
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
        loadEvents();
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
                } else {
                    Log.e(TAG, "Failed to load events: " + response.code());
                    Toast.makeText(getContext(), "Eroare la incarcarea evenimentelor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PageResponse<EventDto>> call, @NonNull Throwable t) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Network error loading events", t);
                Toast.makeText(getContext(), "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEventSignup(EventDto event, String status) {
        EventSignupReq request = new EventSignupReq(status);
        Call<Void> call = feedApi.signupForEvent(event.getId(), request);
        
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    event.setUserSignupStatus(status);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(getContext(), "Status actualizat: " + status, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Eroare la actualizarea statusului", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "Error updating event signup", t);
                Toast.makeText(getContext(), "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
