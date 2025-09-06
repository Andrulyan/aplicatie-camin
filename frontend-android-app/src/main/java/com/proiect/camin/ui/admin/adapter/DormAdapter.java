package com.proiect.camin.ui.admin.adapter;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.proiect.camin.R;
import com.proiect.camin.model.Dorm;
import java.util.List;

public class DormAdapter extends RecyclerView.Adapter<DormAdapter.DormViewHolder> {
    
    private List<Dorm> dorms;
    private OnDormClickListener onDormClickListener;
    private OnDormDeleteListener onDormDeleteListener;
    
    public interface OnDormClickListener {
        void onDormClick(Dorm dorm);
    }
    
    public interface OnDormDeleteListener {
        void onDormDelete(Dorm dorm);
    }
    
    public DormAdapter(List<Dorm> dorms, OnDormClickListener onDormClickListener, OnDormDeleteListener onDormDeleteListener) {
        this.dorms = dorms;
        this.onDormClickListener = onDormClickListener;
        this.onDormDeleteListener = onDormDeleteListener;
    }
    
    @NonNull
    @Override
    public DormViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_dorm, parent, false);
        return new DormViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull DormViewHolder holder, int position) {
        Dorm dorm = dorms.get(position);
        holder.bind(dorm);
    }
    
    @Override
    public int getItemCount() {
        return dorms.size();
    }
    
    class DormViewHolder extends RecyclerView.ViewHolder {
        private TextView tvDormName;
        private TextView tvDormId;
        private MaterialButton btnLocation;
        private MaterialButton btnPlan;
        private ImageButton btnEdit;
        private ImageButton btnDelete;
        
        public DormViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDormName = itemView.findViewById(R.id.tvDormName);
            tvDormId = itemView.findViewById(R.id.tvDormId);
            btnLocation = itemView.findViewById(R.id.btnLocation);
            btnPlan = itemView.findViewById(R.id.btnPlan);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
        
        public void bind(Dorm dorm) {
            tvDormName.setText(dorm.getName());
            
            // Enhanced display with address and location info (simplified version)
            StringBuilder details = new StringBuilder();
            details.append("ID: ").append(dorm.getId());
            
            if (dorm.getAddress() != null) {
                details.append("\n📍 ").append(dorm.getAddress());
            }
            
            if (dorm.getRoomsCount() != null) {
                details.append("\n🏠 ").append(dorm.getRoomsCount()).append(" camere");
            }
            
            tvDormId.setText(details.toString());
            
            // Handle location button
            if (dorm.getLatitude() != null && dorm.getLongitude() != null) {
                btnLocation.setVisibility(View.VISIBLE);
                btnLocation.setOnClickListener(v -> {
                    openLocationInMap(dorm.getLatitude(), dorm.getLongitude(), dorm.getName());
                });
            } else {
                btnLocation.setVisibility(View.GONE);
            }
            
            // Handle plan button
            if (dorm.getPlanLink() != null && !dorm.getPlanLink().isEmpty()) {
                btnPlan.setVisibility(View.VISIBLE);
                btnPlan.setOnClickListener(v -> {
                    openPlanLink(dorm.getPlanLink());
                });
            } else {
                btnPlan.setVisibility(View.GONE);
            }
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (onDormClickListener != null) {
                    onDormClickListener.onDormClick(dorm);
                }
            });
            
            btnEdit.setOnClickListener(v -> {
                if (onDormClickListener != null) {
                    onDormClickListener.onDormClick(dorm);
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                if (onDormDeleteListener != null) {
                    onDormDeleteListener.onDormDelete(dorm);
                }
            });
        }
        
        private void openLocationInMap(Double latitude, Double longitude, String dormName) {
            try {
                // Create Google Maps intent
                String uriString = "geo:" + latitude + "," + longitude + "?q=" + latitude + "," + longitude + "(" + dormName + ")";
                Uri gmmIntentUri = Uri.parse(uriString);
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                
                if (mapIntent.resolveActivity(itemView.getContext().getPackageManager()) != null) {
                    itemView.getContext().startActivity(mapIntent);
                } else {
                    // Fallback to browser
                    String browserUri = "https://www.google.com/maps?q=" + latitude + "," + longitude;
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(browserUri));
                    itemView.getContext().startActivity(browserIntent);
                }
            } catch (Exception e) {
                Toast.makeText(itemView.getContext(), "Nu s-a putut deschide locația: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
        
        private void openPlanLink(String planLink) {
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(planLink));
                itemView.getContext().startActivity(browserIntent);
            } catch (Exception e) {
                Toast.makeText(itemView.getContext(), "Nu s-a putut deschide planul: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}
