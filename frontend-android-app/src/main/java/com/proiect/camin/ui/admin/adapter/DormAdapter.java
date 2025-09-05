package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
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
        private ImageButton btnEdit;
        private ImageButton btnDelete;
        
        public DormViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDormName = itemView.findViewById(R.id.tvDormName);
            tvDormId = itemView.findViewById(R.id.tvDormId);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
        
        public void bind(Dorm dorm) {
            tvDormName.setText(dorm.getName());
            
            // Enhanced display with address and location info (full version)
            StringBuilder details = new StringBuilder();
            details.append("ID: ").append(dorm.getId());
            
            if (dorm.getAddress() != null) {
                details.append("\n📍 ").append(dorm.getAddress());
            }
            
            if (dorm.getLatitude() != null && dorm.getLongitude() != null) {
                details.append("\n🌍 ").append(String.format("%.4f, %.4f", dorm.getLatitude(), dorm.getLongitude()));
            }
            
            if (dorm.getRoomsCount() != null) {
                details.append("\n🏠 ").append(dorm.getRoomsCount()).append(" camere");
            }
            
            if (dorm.getPlanLink() != null) {
                details.append("\n🗺️ Plan disponibil");
            }
            
            tvDormId.setText(details.toString());
            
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
    }
}
