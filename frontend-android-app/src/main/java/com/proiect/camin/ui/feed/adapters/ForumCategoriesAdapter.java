package com.proiect.camin.ui.feed.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.ForumCategoryDto;

import java.util.List;

public class ForumCategoriesAdapter extends RecyclerView.Adapter<ForumCategoriesAdapter.ViewHolder> {
    private List<ForumCategoryDto> categories;
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(ForumCategoryDto category);
    }

    public ForumCategoriesAdapter(List<ForumCategoryDto> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forum_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ForumCategoryDto category = categories.get(position);
        holder.tvName.setText(category.getName());
        holder.tvDescription.setText(category.getDescription());
        holder.tvLocked.setVisibility(Boolean.TRUE.equals(category.getIsLocked()) ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null && !Boolean.TRUE.equals(category.getIsLocked())) {
                listener.onCategoryClick(category);
            }
        });

        // Disable click for locked categories
        holder.itemView.setAlpha(Boolean.TRUE.equals(category.getIsLocked()) ? 0.5f : 1.0f);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public void updateData(List<ForumCategoryDto> newData) {
        categories.clear();
        categories.addAll(newData);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription, tvLocked;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvLocked = itemView.findViewById(R.id.tvLocked);
        }
    }
}
