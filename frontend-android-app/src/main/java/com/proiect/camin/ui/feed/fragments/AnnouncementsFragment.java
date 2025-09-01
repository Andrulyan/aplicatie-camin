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

import com.proiect.camin.databinding.FragmentAnnouncementsBinding;
import com.proiect.camin.model.dto.AnnouncementDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.ui.feed.adapters.AnnouncementsAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnnouncementsFragment extends Fragment {
    private static final String TAG = "AnnouncementsFragment";
    private FragmentAnnouncementsBinding binding;
    private AnnouncementsAdapter adapter;
    private FeedApi feedApi;
    private int currentPage = 0;
    private boolean isLoading = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAnnouncementsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        feedApi = RetrofitProvider.getFeedApi(requireContext());
        setupRecyclerView();
        setupSwipeRefresh();
        loadAnnouncements();
    }

    private void setupRecyclerView() {
        adapter = new AnnouncementsAdapter(new ArrayList<>());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);
    }

    private void refreshData() {
        currentPage = 0;
        loadAnnouncements();
    }

    private void loadAnnouncements() {
        if (isLoading) return;
        
        isLoading = true;
        binding.progressBar.setVisibility(View.VISIBLE);

        Call<PageResponse<AnnouncementDto>> call = feedApi.getAnnouncements(currentPage, 20);
        call.enqueue(new Callback<PageResponse<AnnouncementDto>>() {
            @Override
            public void onResponse(@NonNull Call<PageResponse<AnnouncementDto>> call, @NonNull Response<PageResponse<AnnouncementDto>> response) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    PageResponse<AnnouncementDto> pageResponse = response.body();
                    if (currentPage == 0) {
                        adapter.updateData(pageResponse.getContent());
                    } else {
                        adapter.addData(pageResponse.getContent());
                    }
                    currentPage++;
                } else {
                    Log.e(TAG, "Failed to load announcements: " + response.code());
                    Toast.makeText(getContext(), "Eroare la incarcarea anunturilor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PageResponse<AnnouncementDto>> call, @NonNull Throwable t) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Network error loading announcements", t);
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
