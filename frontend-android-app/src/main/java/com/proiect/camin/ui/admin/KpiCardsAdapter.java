package com.proiect.camin.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import java.text.DecimalFormat;
import java.util.List;

public class KpiCardsAdapter extends RecyclerView.Adapter<KpiCardsAdapter.KpiViewHolder> {
    private List<KpiCard> kpiCards;
    
    public KpiCardsAdapter(List<KpiCard> kpiCards) {
        this.kpiCards = kpiCards;
    }
    
    @NonNull
    @Override
    public KpiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_kpi_card, parent, false);
        return new KpiViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull KpiViewHolder holder, int position) {
        KpiCard kpi = kpiCards.get(position);
        holder.bind(kpi);
    }
    
    @Override
    public int getItemCount() {
        return kpiCards.size();
    }
    
    public void updateData(List<KpiCard> newKpiCards) {
        this.kpiCards = newKpiCards;
        notifyDataSetChanged();
    }
    
    static class KpiViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivIcon;
        private final TextView tvTitle;
        private final TextView tvValue;
        private final TextView tvSubtitle;
        private final TextView tvChange;
        private final DecimalFormat decimalFormat;
        
        public KpiViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvValue = itemView.findViewById(R.id.tvValue);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvChange = itemView.findViewById(R.id.tvChange);
            decimalFormat = new DecimalFormat("#,###");
        }
        
        public void bind(KpiCard kpi) {
            ivIcon.setImageResource(kpi.getIconResId());
            tvTitle.setText(kpi.getTitle());
            tvValue.setText(formatValue(kpi.getValue()));
            
            if (kpi.getSubtitle() != null && !kpi.getSubtitle().isEmpty()) {
                tvSubtitle.setText(kpi.getSubtitle());
                tvSubtitle.setVisibility(View.VISIBLE);
            } else {
                tvSubtitle.setVisibility(View.GONE);
            }
            
            if (kpi.getChange() != null && !kpi.getChange().isEmpty()) {
                tvChange.setText(kpi.getChange());
                tvChange.setVisibility(View.VISIBLE);
            } else {
                tvChange.setVisibility(View.GONE);
            }
        }
        
        private String formatValue(String value) {
            try {
                // Try to format as number if it's numeric
                if (value.matches("\\d+")) {
                    long num = Long.parseLong(value);
                    return decimalFormat.format(num);
                } else if (value.matches("\\d+\\.\\d+")) {
                    double num = Double.parseDouble(value);
                    if (value.contains("%")) {
                        return String.format("%.1f%%", num);
                    } else {
                        return decimalFormat.format(num);
                    }
                }
            } catch (NumberFormatException e) {
                // Return as is if not numeric
            }
            return value;
        }
    }
    
    public static class KpiCard {
        private final String title;
        private final String value;
        private final String subtitle;
        private final String change;
        private final int iconResId;
        
        public KpiCard(String title, String value, String subtitle, String change, int iconResId) {
            this.title = title;
            this.value = value;
            this.subtitle = subtitle;
            this.change = change;
            this.iconResId = iconResId;
        }
        
        public String getTitle() { return title; }
        public String getValue() { return value; }
        public String getSubtitle() { return subtitle; }
        public String getChange() { return change; }
        public int getIconResId() { return iconResId; }
    }
}
