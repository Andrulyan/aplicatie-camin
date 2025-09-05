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
import com.proiect.camin.ui.recommendations.RoommateRecommendationsActivity;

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
        Call<List<RecommendationDto>> call = feedApi.getRoommateRecommendations(studentId, 3, 2); // Default to pairs in feed view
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
        showEventDetailsDialog(recommendation);
    }

    @Override
    public void onThreadRecommendationClick(RecommendationDto recommendation) {
        showThreadDetailsDialog(recommendation);
    }

    @Override
    public void onRoommateRecommendationClick(RecommendationDto recommendation) {
        // Navigate to detailed roommate recommendations screen
        Intent intent = RoommateRecommendationsActivity.getIntent(requireContext());
        startActivity(intent);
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
        details.append("Compatibilitate: ").append(String.format("%.1f%%", recommendation.getScore() * 100)).append("\n");
        details.append("Scor = similaritate ponderata a preferintelor tale; >0.7 = compatibilitate mare.\n\n");
        details.append("Detalii compatibilitate:\n");
        
        for (Map.Entry<String, Object> entry : recommendation.getReasons().entrySet()) {
            if (!"type".equals(entry.getKey()) && entry.getValue() != null) {
                String key = entry.getKey();
                Object value = entry.getValue();
                
                // Format compatibility details with weighted information
                switch (key) {
                    case "compatibilityScore":
                        details.append("• Score total: ").append(String.format("%.2f", value)).append("\n");
                        break;
                    case "cleanlinessDiff":
                        Object cleanWeight = recommendation.getReasons().get("cleanlinessWeight");
                        Object cleanImpact = recommendation.getReasons().get("cleanlinessWeightedImpact");
                        details.append("• Curatenie: diferenta ").append(value)
                               .append(", importanta ").append(String.format("%.1f", cleanWeight))
                               .append(", impact ").append(String.format("%.1f", cleanImpact)).append("\n");
                        break;
                    case "quietHoursDiff":
                        Object quietWeight = recommendation.getReasons().get("quietHoursWeight");
                        Object quietImpact = recommendation.getReasons().get("quietHoursWeightedImpact");
                        details.append("• Ore liniste: diferenta ").append(value)
                               .append(", importanta ").append(String.format("%.1f", quietWeight))
                               .append(", impact ").append(String.format("%.1f", quietImpact)).append("\n");
                        break;
                    case "sociabilityDiff":
                        Object socialWeight = recommendation.getReasons().get("sociabilityWeight");
                        Object socialImpact = recommendation.getReasons().get("sociabilityWeightedImpact");
                        details.append("• Sociabilitate: diferenta ").append(value)
                               .append(", importanta ").append(String.format("%.1f", socialWeight))
                               .append(", impact ").append(String.format("%.1f", socialImpact)).append("\n");
                        break;
                    case "bedtimeDiff":
                        Object bedWeight = recommendation.getReasons().get("bedtimeWeight");
                        Object bedImpact = recommendation.getReasons().get("bedtimeWeightedImpact");
                        details.append("• Ora culcare: diferenta ").append(value)
                               .append(" (").append(getBedtimeCategoryFromDiff(((Number) value).intValue())).append(")")
                               .append(", importanta ").append(String.format("%.1f", bedWeight))
                               .append(", impact ").append(String.format("%.1f", bedImpact)).append("\n");
                        break;
                    case "acUsageDiff":
                        Object acWeight = recommendation.getReasons().get("acUsageWeight");
                        Object acImpact = recommendation.getReasons().get("acUsageWeightedImpact");
                        details.append("• Aer conditionat: diferenta ").append(value)
                               .append(", importanta ").append(String.format("%.1f", acWeight))
                               .append(", impact ").append(String.format("%.1f", acImpact)).append("\n");
                        break;
                    case "smokerMatch":
                        Object smokerWeight = recommendation.getReasons().get("smokerWeight");
                        Object smokerPenalty = recommendation.getReasons().get("smokerWeightedPenalty");
                        details.append("• Fumator: ").append(value.equals(true) ? "compatibil" : "incompatibil")
                               .append(", importanta ").append(String.format("%.1f", smokerWeight));
                        if (smokerPenalty != null) {
                            details.append(", penalizare ").append(String.format("%.1f", smokerPenalty));
                        }
                        details.append("\n");
                        break;
                    // Skip individual weight and impact fields as they're shown above
                    case "cleanlinessWeight":
                    case "cleanlinessWeightedImpact":
                    case "quietHoursWeight":
                    case "quietHoursWeightedImpact":
                    case "sociabilityWeight":
                    case "sociabilityWeightedImpact":
                    case "bedtimeWeight":
                    case "bedtimeWeightedImpact":
                    case "acUsageWeight":
                    case "acUsageWeightedImpact":
                    case "smokerWeight":
                    case "smokerWeightedPenalty":
                        // Skip - already displayed with main fields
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
    
    private void showEventDetailsDialog(RecommendationDto recommendation) {
        StringBuilder details = new StringBuilder();
        details.append("Eveniment recomandat: ").append(recommendation.getTitle()).append("\n\n");
        details.append("Score compatibilitate: ").append(String.format("%.1f%%", recommendation.getScore() * 100)).append("\n\n");
        details.append("Pe baza preferintelor tale:\n");
        
        Object fromPreferences = recommendation.getReasons().get("fromPreferences");
        if (fromPreferences instanceof Map) {
            Map<String, Object> prefs = (Map<String, Object>) fromPreferences;
            
            displayWeightedPreference(details, "Sociabilitate", 
                prefs.get("sociability"), prefs.get("sociabilityWeight"), prefs.get("socialWeightedScore"));
            displayWeightedPreference(details, "Ore liniste", 
                prefs.get("quietHours"), prefs.get("quietHoursWeight"), prefs.get("quietWeightedScore"));
            displayWeightedPreference(details, "Curatenie", 
                prefs.get("cleanliness"), prefs.get("cleanlinessWeight"), prefs.get("cleanWeightedScore"));
            displayWeightedPreference(details, "Program culcare", 
                prefs.get("bedtime"), prefs.get("bedtimeWeight"), prefs.get("bedtimeWeightedScore"));
                
            Boolean smoker = (Boolean) prefs.get("smoker");
            if (smoker != null) {
                details.append("• Fumator: ").append(smoker ? "Da" : "Nu")
                       .append(", importanta ").append(String.format("%.1f", getDoubleValue(prefs.get("smokerWeight")))).append("\n");
            }
        }
        
        details.append("\nFactori suplimentari:\n");
        Object popularity = recommendation.getReasons().get("popularity");
        Object recency = recommendation.getReasons().get("recency");
        if (popularity != null) {
            details.append("• Popularitate: ").append(String.format("%.1f%%", getDoubleValue(popularity) * 100)).append("\n");
        }
        if (recency != null) {
            details.append("• Recentete: ").append(String.format("%.1f%%", getDoubleValue(recency) * 100)).append("\n");
        }
        
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Detalii eveniment recomandat")
            .setMessage(details.toString())
            .setPositiveButton("PARTICIPA", (dialog, which) -> {
                Long eventId = recommendation.getItemId();
                showJoinEventDialog(eventId, recommendation.getTitle());
            })
            .setNegativeButton("INCHIDE", null)
            .show();
    }
    
    private void showThreadDetailsDialog(RecommendationDto recommendation) {
        StringBuilder details = new StringBuilder();
        details.append("Thread forum recomandat: ").append(recommendation.getTitle()).append("\n\n");
        details.append("Score compatibilitate: ").append(String.format("%.1f%%", recommendation.getScore() * 100)).append("\n\n");
        details.append("Pe baza preferintelor tale:\n");
        
        Object fromPreferences = recommendation.getReasons().get("fromPreferences");
        if (fromPreferences instanceof Map) {
            Map<String, Object> prefs = (Map<String, Object>) fromPreferences;
            
            displayWeightedPreference(details, "Sociabilitate", 
                prefs.get("sociability"), prefs.get("sociabilityWeight"), prefs.get("socialWeightedScore"));
            displayWeightedPreference(details, "Ore liniste", 
                prefs.get("quietHours"), prefs.get("quietHoursWeight"), prefs.get("quietWeightedScore"));
            displayWeightedPreference(details, "Curatenie", 
                prefs.get("cleanliness"), prefs.get("cleanlinessWeight"), prefs.get("cleanWeightedScore"));
            displayWeightedPreference(details, "Program culcare", 
                prefs.get("bedtime"), prefs.get("bedtimeWeight"), prefs.get("bedtimeWeightedScore"));
                
            Boolean smoker = (Boolean) prefs.get("smoker");
            if (smoker != null) {
                details.append("• Fumator: ").append(smoker ? "Da" : "Nu")
                       .append(", importanta ").append(String.format("%.1f", getDoubleValue(prefs.get("smokerWeight")))).append("\n");
            }
        }
        
        Object recency = recommendation.getReasons().get("recency");
        if (recency != null) {
            details.append("\n• Recentete: ").append(String.format("%.1f%%", getDoubleValue(recency) * 100)).append("\n");
        }
        
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Detalii thread forum")
            .setMessage(details.toString())
            .setPositiveButton("DESCHIDE THREAD", (dialog, which) -> {
                // TODO: Implement thread detail activity
                Toast.makeText(getContext(), "Deschidere thread: " + recommendation.getTitle(), Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("INCHIDE", null)
            .show();
    }
    
    private void displayWeightedPreference(StringBuilder details, String prefName, Object value, Object weight, Object weightedScore) {
        if (value != null && weight != null) {
            String displayValue = value.toString();
            
            // Convert bedtime numeric value to category for better readability
            if ("Program culcare".equals(prefName) && value instanceof Number) {
                int bedtimeVal = ((Number) value).intValue();
                if (bedtimeVal <= 3) {
                    displayValue = "Devreme (21-22)";
                } else if (bedtimeVal <= 6) {
                    displayValue = "Normal (22:30-23:30)";
                } else if (bedtimeVal <= 9) {
                    displayValue = "Târziu (00-01)";
                } else {
                    displayValue = "Foarte târziu (01+)";
                }
            }
            
            details.append("• ").append(prefName).append(": ").append(displayValue)
                   .append(", importanta ").append(String.format("%.1f", getDoubleValue(weight)));
            if (weightedScore != null) {
                details.append(", scor ponderat ").append(String.format("%.1f", getDoubleValue(weightedScore)));
            }
            details.append("\n");
        }
    }
    
    private Double getDoubleValue(Object value) {
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * Returns a descriptive text for bedtime difference
     */
    private String getBedtimeCategoryFromDiff(int diff) {
        if (diff == 0) {
            return "identic program";
        } else if (diff <= 2) {
            return "program similar";
        } else if (diff <= 4) {
            return "program moderat diferit";
        } else {
            return "program foarte diferit";
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
