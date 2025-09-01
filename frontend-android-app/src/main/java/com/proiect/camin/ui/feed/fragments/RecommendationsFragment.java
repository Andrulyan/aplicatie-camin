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

import com.proiect.camin.data.TokenStore;
import com.proiect.camin.databinding.FragmentRecommendationsBinding;
import com.proiect.camin.model.dto.RecommendationDto;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.ui.feed.adapters.RecommendationsAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecommendationsFragment extends Fragment {
    private static final String TAG = "RecommendationsFragment";
    private FragmentRecommendationsBinding binding;
    private RecommendationsAdapter adapter;
    private FeedApi feedApi;
    private TokenStore tokenStore;
    private boolean isLoading = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRecommendationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        feedApi = RetrofitProvider.getFeedApi(requireContext());
        tokenStore = TokenStore.getInstance(requireContext());
        setupRecyclerView();
        setupSwipeRefresh();
        loadRecommendations();
    }

    private void setupRecyclerView() {
        adapter = new RecommendationsAdapter(new ArrayList<>());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(this::loadRecommendations);
    }

    private void loadRecommendations() {
        if (isLoading) return;
        
        Long studentId = tokenStore.getUserId();
        if (studentId == null) {
            Toast.makeText(getContext(), "Eroare: utilizator neautentificat", Toast.LENGTH_SHORT).show();
            return;
        }

        isLoading = true;
        binding.progressBar.setVisibility(View.VISIBLE);

        // Load events recommendations
        loadEventRecommendations(studentId);
    }

    private void loadEventRecommendations(Long studentId) {
        Call<List<RecommendationDto>> call = feedApi.getEventRecommendations(studentId, 5);
        call.enqueue(new Callback<List<RecommendationDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<RecommendationDto>> call, @NonNull Response<List<RecommendationDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<RecommendationDto> eventRecs = response.body();
                    for (RecommendationDto rec : eventRecs) {
                        rec.getReasons().put("type", "event");
                    }
                    adapter.addSection("Evenimente recomandate", eventRecs);
                    
                    // Load thread recommendations
                    loadThreadRecommendations(studentId);
                } else {
                    Log.e(TAG, "Failed to load event recommendations: " + response.code());
                    loadThreadRecommendations(studentId);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<RecommendationDto>> call, @NonNull Throwable t) {
                Log.e(TAG, "Network error loading event recommendations", t);
                loadThreadRecommendations(studentId);
            }
        });
    }

    private void loadThreadRecommendations(Long studentId) {
        Call<List<RecommendationDto>> call = feedApi.getThreadRecommendations(studentId, 5);
        call.enqueue(new Callback<List<RecommendationDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<RecommendationDto>> call, @NonNull Response<List<RecommendationDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<RecommendationDto> threadRecs = response.body();
                    for (RecommendationDto rec : threadRecs) {
                        rec.getReasons().put("type", "thread");
                    }
                    adapter.addSection("Forum threads recomandate", threadRecs);
                }
                
                // Load roommate recommendations
                loadRoommateRecommendations(studentId);
            }

            @Override
            public void onFailure(@NonNull Call<List<RecommendationDto>> call, @NonNull Throwable t) {
                Log.e(TAG, "Network error loading thread recommendations", t);
                loadRoommateRecommendations(studentId);
            }
        });
    }

    private void loadRoommateRecommendations(Long studentId) {
        Call<List<RecommendationDto>> call = feedApi.getRoommateRecommendations(studentId, 3);
        call.enqueue(new Callback<List<RecommendationDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<RecommendationDto>> call, @NonNull Response<List<RecommendationDto>> response) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<RecommendationDto> roommateRecs = response.body();
                    for (RecommendationDto rec : roommateRecs) {
                        rec.getReasons().put("type", "roommate");
                    }
                    adapter.addSection("Colegi de camera potriviti", roommateRecs);
                } else {
                    Log.e(TAG, "Failed to load roommate recommendations: " + response.code());
                }

                if (adapter.getItemCount() == 0) {
                    Toast.makeText(getContext(), "Nu sunt recomandari disponibile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<RecommendationDto>> call, @NonNull Throwable t) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Network error loading roommate recommendations", t);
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
