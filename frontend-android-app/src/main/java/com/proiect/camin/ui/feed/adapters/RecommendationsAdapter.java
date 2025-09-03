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

            // Display reasons summary
            StringBuilder reasonsText = new StringBuilder();
            for (String key : recommendation.getReasons().keySet()) {
                if (!"type".equals(key)) {
                    Object value = recommendation.getReasons().get(key);
                    if (value != null) {
                        reasonsText.append(key).append(": ").append(value).append(" ");
                    }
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
}
