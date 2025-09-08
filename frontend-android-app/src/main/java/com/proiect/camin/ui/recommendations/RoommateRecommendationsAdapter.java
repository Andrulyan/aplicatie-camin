package com.proiect.camin.ui.recommendations;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.RecommendationDto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoommateRecommendationsAdapter extends RecyclerView.Adapter<RoommateRecommendationsAdapter.ViewHolder> {

    public interface OnRoommateActionListener {
        void onViewDetails(RecommendationDto recommendation);
        void onConfirmRoommate(RecommendationDto recommendation);
    }

    private List<RecommendationDto> recommendations;
    private OnRoommateActionListener listener;
    private Context context;
    
    // Multi-select state
    private boolean isMultiSelectMode = false;
    private Set<Long> selectedIds = new HashSet<>();

    public RoommateRecommendationsAdapter(OnRoommateActionListener listener) {
        this.recommendations = new ArrayList<>();
        this.listener = listener;
    }

    public void setRecommendations(List<RecommendationDto> recommendations) {
        this.recommendations = recommendations;
        notifyDataSetChanged();
    }
    
    public void setMultiSelectMode(boolean isMultiSelectMode, Set<Long> selectedIds) {
        this.isMultiSelectMode = isMultiSelectMode;
        this.selectedIds = selectedIds != null ? new HashSet<>(selectedIds) : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        this.context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_roommate_recommendation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecommendationDto recommendation = recommendations.get(position);
        Map<String, Object> reasons = recommendation.getReasons();

        // Set student name
        holder.tvStudentName.setText(recommendation.getTitle());

        // Set compatibility score
        int scorePercentage = (int) (recommendation.getScore() * 100);
        holder.tvCompatibilityScore.setText(scorePercentage + "%");
        holder.progressCompatibility.setProgress(scorePercentage);

        // Color-code the score based on compatibility
        int scoreColor;
        if (scorePercentage >= 80) {
            scoreColor = ContextCompat.getColor(context, R.color.success_color);
        } else if (scorePercentage >= 60) {
            scoreColor = ContextCompat.getColor(context, R.color.warning_color);
        } else {
            scoreColor = ContextCompat.getColor(context, R.color.error_color);
        }
        holder.progressCompatibility.setProgressTintList(
                android.content.res.ColorStateList.valueOf(scoreColor));

        // Set dorm overlap information
        setupDormInfo(holder, reasons);

        // Set top weighted reasons
        setupTopReasons(holder, reasons);

        // Handle multi-select vs single-select mode
        if (isMultiSelectMode) {
            // Multi-select mode - show selection state
            boolean isSelected = selectedIds.contains(recommendation.getItemId());
            
            // Change button text to show selection state
            holder.btnConfirmRoommate.setText(isSelected ? "✓ Selectat" : "Selectează");
            holder.btnConfirmRoommate.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(context, 
                                    isSelected ? R.color.success_color : R.color.primary_color)));
        } else {
            // Single-select mode - show normal confirm button
            holder.btnConfirmRoommate.setText("Confirma colegul");
            holder.btnConfirmRoommate.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(context, R.color.primary_color)));
        }

        // Set button listeners
        holder.btnViewDetails.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewDetails(recommendation);
            }
        });

        holder.btnConfirmRoommate.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConfirmRoommate(recommendation);
            }
        });
    }

    private void setupDormInfo(ViewHolder holder, Map<String, Object> reasons) {
        Object dormMessage = reasons.get("dormMessage");
        Object dormCoincide = reasons.get("dormPreferencesCoincide");

        if (dormMessage != null) {
            holder.tvDormMessage.setText(dormMessage.toString());
            
            // Set icon based on whether dorm preferences coincide
            if (Boolean.TRUE.equals(dormCoincide)) {
                holder.ivDormIcon.setImageResource(R.drawable.ic_check_24);
                holder.ivDormIcon.setColorFilter(
                        ContextCompat.getColor(context, R.color.success_color));
            } else {
                holder.ivDormIcon.setImageResource(R.drawable.ic_close_24);
                holder.ivDormIcon.setColorFilter(
                        ContextCompat.getColor(context, R.color.warning_color));
            }
        } else {
            holder.tvDormMessage.setText("Informații cămin indisponibile");
            holder.ivDormIcon.setImageResource(R.drawable.ic_info_24);
        }
    }

    @SuppressWarnings("unchecked")
    private void setupTopReasons(ViewHolder holder, Map<String, Object> reasons) {
        StringBuilder reasonsText = new StringBuilder();
        
        // 🎯 PRIORITY 1: Use user-friendly explanations (MUCH BETTER UX)
        Object userFriendlyObj = reasons.get("userFriendlyExplanations");
        if (userFriendlyObj instanceof List) {
            List<String> userFriendlyExplanations = (List<String>) userFriendlyObj;
            
            // Show up to 3 user-friendly explanations for card view
            int count = 0;
            for (String explanation : userFriendlyExplanations) {
                if (count >= 3) break; // Limit for card UI
                reasonsText.append("• ").append(explanation).append("\n");
                count++;
            }
        }
        
        // 🔄 PRIORITY 2: Fallback to meaningful descriptions (NO MORE AMBIGUOUS NUMBERS)
        if (reasonsText.length() == 0) {
            addUserFriendlyReason(reasonsText, reasons, "cleanliness", "Curățenie", "🧹");
            addUserFriendlyReason(reasonsText, reasons, "quietHours", "Ore liniște", "🤫");
            addUserFriendlyReason(reasonsText, reasons, "sociability", "Sociabilitate", "👥");
            addUserFriendlyReason(reasonsText, reasons, "bedtime", "Ora de culcare", "😴");
            addUserFriendlyReason(reasonsText, reasons, "smoker", "Fumător", "🚭");
        }

        if (reasonsText.length() > 0) {
            // Remove the last newline
            reasonsText.setLength(reasonsText.length() - 1);
            holder.tvTopReasons.setText(reasonsText.toString());
        } else {
            holder.tvTopReasons.setText("Factori de compatibilitate indisponibili");
        }
    }

    /**
     * 🎯 Add user-friendly compatibility reason (NO MORE AMBIGUOUS NUMBERS!)
     */
    private void addUserFriendlyReason(StringBuilder reasonsText, Map<String, Object> reasons, 
                                     String factorKey, String factorName, String emoji) {
        String impactKey = factorKey + "WeightedImpact";
        Object impactObj = reasons.get(impactKey);
        if (impactObj instanceof Number) {
            double impact = ((Number) impactObj).doubleValue();
            
            // Convert numeric impact to user-friendly message
            String compatibility;
            if (impact < 5.0) {
                compatibility = "Compatibilitate foarte bună";
            } else if (impact < 15.0) {
                compatibility = "Compatibilitate bună";
            } else if (impact < 25.0) {
                compatibility = "Compatibilitate moderată";
            } else {
                compatibility = "Diferențe în preferințe";
            }
            
            reasonsText.append("• ").append(emoji).append(" ").append(factorName)
                    .append(": ").append(compatibility).append("\n");
        }
    }

    private String formatFactorName(String factor) {
        switch (factor) {
            case "cleanliness": return "Curățenie";
            case "quietHours": return "Ore liniște";
            case "sociability": return "Sociabilitate";
            case "bedtime": return "Ora de culcare";
            case "acUsage": return "Utilizare AC";
            case "smoker": return "Fumător";
            default: return factor;
        }
    }

    @Override
    public int getItemCount() {
        return recommendations.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName;
        TextView tvCompatibilityScore;
        ProgressBar progressCompatibility;
        ImageView ivDormIcon;
        TextView tvDormMessage;
        TextView tvReasonsLabel;
        TextView tvTopReasons;
        MaterialButton btnViewDetails;
        MaterialButton btnConfirmRoommate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvCompatibilityScore = itemView.findViewById(R.id.tvCompatibilityScore);
            progressCompatibility = itemView.findViewById(R.id.progressCompatibility);
            ivDormIcon = itemView.findViewById(R.id.ivDormIcon);
            tvDormMessage = itemView.findViewById(R.id.tvDormMessage);
            tvReasonsLabel = itemView.findViewById(R.id.tvReasonsLabel);
            tvTopReasons = itemView.findViewById(R.id.tvTopReasons);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
            btnConfirmRoommate = itemView.findViewById(R.id.btnConfirmRoommate);
        }
    }
}
