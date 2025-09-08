package com.proiect.camin.ui.feed.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.RecommendationDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RecommendationsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    public interface OnRecommendationClickListener {
        void onEventRecommendationClick(RecommendationDto recommendation);
        void onThreadRecommendationClick(RecommendationDto recommendation);
        void onRoommateRecommendationClick(RecommendationDto recommendation);
    }
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Object> items;
    private OnRecommendationClickListener clickListener;

    public RecommendationsAdapter(List<RecommendationDto> recommendations) {
        this.items = new ArrayList<>();
    }
    
    public void setOnRecommendationClickListener(OnRecommendationClickListener listener) {
        this.clickListener = listener;
    }

    public void addSection(String sectionTitle, List<RecommendationDto> recommendations) {
        if (!recommendations.isEmpty()) {
            items.add(sectionTitle);
            items.addAll(recommendations);
            notifyDataSetChanged();
        }
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recommendation_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recommendation, parent, false);
            return new ItemViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.tvSectionTitle.setText((String) items.get(position));
        } else if (holder instanceof ItemViewHolder) {
            ItemViewHolder itemHolder = (ItemViewHolder) holder;
            RecommendationDto recommendation = (RecommendationDto) items.get(position);
            
            itemHolder.tvTitle.setText(recommendation.getTitle());
            itemHolder.tvScore.setText(String.format(Locale.getDefault(), "Score: %.2f", recommendation.getScore()));
            
            // Display type badge
            Object type = recommendation.getReasons().get("type");
            if (type != null) {
                String typeStr = type.toString();
                String badge = "📅"; // Default
                switch (typeStr) {
                    case "event":
                        badge = "📅 Eveniment";
                        break;
                    case "thread":
                        badge = "💬 Forum";
                        break;
                    case "roommate":
                        badge = "👥 Coleg";
                        break;
                }
                itemHolder.tvType.setText(badge);
                itemHolder.tvType.setVisibility(View.VISIBLE);
            } else {
                itemHolder.tvType.setVisibility(View.GONE);
            }

            // Display reasons summary with focus on weighted impacts for roommates
            StringBuilder reasonsText = new StringBuilder();
            boolean isRoommate = "roommate".equals(type != null ? type.toString() : "");
            
            if (isRoommate) {
                // For roommates, show clear user-friendly explanations instead of ambiguous numbers
                Object userFriendlyExplanations = recommendation.getReasons().get("userFriendlyExplanations");
                if (userFriendlyExplanations instanceof List) {
                    List<String> explanations = (List<String>) userFriendlyExplanations;
                    // Show top 2 explanations in adapter view
                    for (int i = 0; i < Math.min(2, explanations.size()); i++) {
                        reasonsText.append(explanations.get(i));
                        if (i < Math.min(2, explanations.size()) - 1) {
                            reasonsText.append(" • ");
                        }
                    }
                } else {
                    // Fallback to old logic if new explanations not available
                    Double cleanImpact = getDoubleValue(recommendation.getReasons().get("cleanlinessWeightedImpact"));
                    Double quietImpact = getDoubleValue(recommendation.getReasons().get("quietHoursWeightedImpact"));
                    Boolean smokerMatch = (Boolean) recommendation.getReasons().get("smokerMatch");
                    
                    if (cleanImpact != null && cleanImpact > 5.0) {
                        reasonsText.append("Diferențe importante la curățenie ");
                    }
                    if (quietImpact != null && quietImpact > 5.0) {
                        reasonsText.append("Diferențe la ore de liniște ");
                    }
                    if (smokerMatch != null) {
                        reasonsText.append(smokerMatch ? "Amândoi fumători/nefumători " : "Incompatibil la fumat ");
                    }
                }
                
                // Add dorm intersection info
                Object dormMessage = recommendation.getReasons().get("dormMessage");
                if (dormMessage != null && !reasonsText.toString().isEmpty()) {
                    reasonsText.append(" • ");
                }
                if (dormMessage != null) {
                    reasonsText.append(dormMessage.toString());
                }
            } else {
                // For events/forums, show weighted preference information
                Object fromPreferences = recommendation.getReasons().get("fromPreferences");
                if (fromPreferences instanceof Map) {
                    Map<String, Object> prefs = (Map<String, Object>) fromPreferences;
                    
                    Double socialWeighted = getDoubleValue(prefs.get("socialWeightedScore"));
                    Double quietWeighted = getDoubleValue(prefs.get("quietWeightedScore"));
                    Double cleanWeighted = getDoubleValue(prefs.get("cleanWeightedScore"));
                    Double bedtimeWeighted = getDoubleValue(prefs.get("bedtimeWeightedScore"));
                    
                    if (socialWeighted != null && socialWeighted > 1.2) {
                        reasonsText.append("Social: ").append(String.format("%.1f", socialWeighted)).append(" ");
                    }
                    if (quietWeighted != null && quietWeighted > 1.2) {
                        reasonsText.append("Studiu: ").append(String.format("%.1f", quietWeighted)).append(" ");
                    }
                    if (cleanWeighted != null && cleanWeighted > 1.0) {
                        reasonsText.append("Organizat: ").append(String.format("%.1f", cleanWeighted)).append(" ");
                    }
                    if (bedtimeWeighted != null && bedtimeWeighted > 0.8) {
                        reasonsText.append("Program: ").append(String.format("%.1f", bedtimeWeighted)).append(" ");
                    }
                }
                
                // Show other key info
                Object popularity = recommendation.getReasons().get("popularity");
                Object recency = recommendation.getReasons().get("recency");
                if (popularity != null) {
                    reasonsText.append("Popular: ").append(String.format("%.1f", getDoubleValue(popularity))).append(" ");
                }
                if (recency != null) {
                    reasonsText.append("Recent: ").append(String.format("%.1f", getDoubleValue(recency))).append(" ");
                }
            }
            
            if (reasonsText.length() > 0) {
                itemHolder.tvReasons.setText(reasonsText.toString().trim());
                itemHolder.tvReasons.setVisibility(View.VISIBLE);
            } else {
                itemHolder.tvReasons.setVisibility(View.GONE);
            }
            
            // Set click listener based on recommendation type
            Object clickType = recommendation.getReasons().get("type");
            if (clickType != null && clickListener != null) {
                String typeStr = clickType.toString();
                itemHolder.itemView.setOnClickListener(v -> {
                    switch (typeStr) {
                        case "event":
                            clickListener.onEventRecommendationClick(recommendation);
                            break;
                        case "thread":
                            clickListener.onThreadRecommendationClick(recommendation);
                            break;
                        case "roommate":
                            clickListener.onRoommateRecommendationClick(recommendation);
                            break;
                    }
                });
                
                // Add visual feedback
                itemHolder.itemView.setClickable(true);
                itemHolder.itemView.setFocusable(true);
            }
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvSectionTitle;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSectionTitle = itemView.findViewById(R.id.tvSectionTitle);
        }
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvScore, tvType, tvReasons;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvType = itemView.findViewById(R.id.tvType);
            tvReasons = itemView.findViewById(R.id.tvReasons);
        }
    }

    /**
     * Helper method to safely convert Object to Double
     */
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
}
