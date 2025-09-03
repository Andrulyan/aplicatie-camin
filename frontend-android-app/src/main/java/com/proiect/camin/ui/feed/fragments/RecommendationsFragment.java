package com.proiect.camin.ui.feed.fragments;

import android.content.Intent;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecommendationsFragment extends Fragment implements RecommendationsAdapter.OnRecommendationClickListener {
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
        adapter.setOnRecommendationClickListener(this);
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
    public void onEventRecommendationClick(RecommendationDto recommendation) {
        // Join/Show interest in event
        Long eventId = recommendation.getItemId();
        showJoinEventDialog(eventId, recommendation.getTitle());
    }

    @Override
    public void onThreadRecommendationClick(RecommendationDto recommendation) {
        // Open thread detail - for now show a toast with thread info
        Toast.makeText(getContext(), 
            "Deschidere thread: " + recommendation.getTitle() + "\nScore: " + String.format("%.2f", recommendation.getScore()),
            Toast.LENGTH_LONG).show();
        
        // TODO: Implement thread detail activity
        Log.d(TAG, "Thread click - ID: " + recommendation.getItemId() + ", Title: " + recommendation.getTitle());
    }

    @Override
    public void onRoommateRecommendationClick(RecommendationDto recommendation) {
        // Show roommate profile/compatibility details
        showRoommateCompatibilityDialog(recommendation);
    }
    
    private void showJoinEventDialog(Long eventId, String eventTitle) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Participa la eveniment")
            .setMessage("Vrei sa te inscrii la evenimentul: " + eventTitle + "?")
            .setPositiveButton("DA - Particip", (dialog, which) -> {
                joinEvent(eventId, "GOING");
            })
            .setNeutralButton("INTERESAT", (dialog, which) -> {
                joinEvent(eventId, "INTERESTED");
            })
            .setNegativeButton("ANULEAZA", null)
            .show();
    }
    
    private void joinEvent(Long eventId, String status) {
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("status", status);
        
        Call<Void> call = feedApi.signupForEvent(eventId, statusMap);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    String message = status.equals("GOING") ? "Te-ai inscris la eveniment!" : "Ai marcat evenimentul ca fiind de interes!";
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Eroare la inscriere: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "Failed to join event", t);
                Toast.makeText(getContext(), "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void showRoommateCompatibilityDialog(RecommendationDto recommendation) {
        StringBuilder details = new StringBuilder();
        details.append("Coleg recomandat: ").append(recommendation.getTitle()).append("\n\n");
        details.append("Compatibilitate: ").append(String.format("%.1f%%", recommendation.getScore() * 100)).append("\n\n");
        details.append("Detalii compatibilitate:\n");
        
        for (Map.Entry<String, Object> entry : recommendation.getReasons().entrySet()) {
            if (!"type".equals(entry.getKey()) && entry.getValue() != null) {
                String key = entry.getKey();
                Object value = entry.getValue();
                
                // Format compatibility details nicely
                switch (key) {
                    case "compatibilityScore":
                        details.append("• Score total: ").append(String.format("%.2f", value)).append("\n");
                        break;
                    case "cleanlinessDiff":
                        details.append("• Diferenta curatenie: ").append(value).append("\n");
                        break;
                    case "quietHoursDiff":
                        details.append("• Diferenta ore liniste: ").append(value).append("\n");
                        break;
                    case "sociabilityDiff":
                        details.append("• Diferenta sociabilitate: ").append(value).append("\n");
                        break;
                    default:
                        details.append("• ").append(key).append(": ").append(value).append("\n");
                }
            }
        }
        
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Detalii coleg recomandat")
            .setMessage(details.toString())
            .setPositiveButton("CONTACT", (dialog, which) -> {
                Toast.makeText(getContext(), "Functionalitate contact in dezvoltare", Toast.LENGTH_SHORT).show();
                // TODO: Implement contact functionality
            })
            .setNegativeButton("INCHIDE", null)
            .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
