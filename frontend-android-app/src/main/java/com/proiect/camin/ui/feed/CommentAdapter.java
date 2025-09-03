package com.proiect.camin.ui.feed;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ItemCommentBinding;
import com.proiect.camin.model.dto.TicketCommentDto;

import java.util.ArrayList;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private List<TicketCommentDto> comments = new ArrayList<>();

    public void setComments(List<TicketCommentDto> comments) {
        this.comments = comments != null ? comments : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void addComment(TicketCommentDto comment) {
        if (comment != null) {
            comments.add(comment);
            notifyItemInserted(comments.size() - 1);
        }
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCommentBinding binding = ItemCommentBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new CommentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        TicketCommentDto comment = comments.get(position);
        holder.bind(comment);
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    class CommentViewHolder extends RecyclerView.ViewHolder {
        private final ItemCommentBinding binding;

        public CommentViewHolder(ItemCommentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(TicketCommentDto comment) {
            binding.tvAuthorName.setText(comment.getAuthorName() != null ? comment.getAuthorName() : comment.getAuthorEmail());
            binding.tvCommentMessage.setText(comment.getMessage());
            
            // Set role chip
            String role = comment.getAuthorRole() != null ? comment.getAuthorRole() : "STUDENT";
            binding.chipAuthorRole.setText(role);
            
            int roleColorBg, roleColorText;
            if ("ADMIN".equals(role)) {
                roleColorBg = R.color.chip_rejected_background;
                roleColorText = R.color.chip_rejected_text;
            } else {
                roleColorBg = R.color.chip_category_background;
                roleColorText = R.color.chip_category_text;
            }
            
            binding.chipAuthorRole.setChipBackgroundColorResource(roleColorBg);
            binding.chipAuthorRole.setTextColor(ContextCompat.getColor(binding.getRoot().getContext(), roleColorText));

            // Format and set date
            setCommentDate(comment.getCreatedAt());
        }

        private void setCommentDate(String createdAt) {
            if (createdAt == null || createdAt.isEmpty()) {
                binding.tvCommentDate.setText("Data necunoscuta");
                return;
            }

            try {
                // Simple format - just show date part
                String dateOnly = createdAt.split("T")[0];
                binding.tvCommentDate.setText(dateOnly);
            } catch (Exception e) {
                binding.tvCommentDate.setText(createdAt);
            }
        }
    }
}
