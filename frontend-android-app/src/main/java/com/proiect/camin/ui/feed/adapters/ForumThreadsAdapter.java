package com.proiect.camin.ui.feed.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.databinding.ItemForumThreadBinding;
import com.proiect.camin.model.dto.ForumThreadDto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ForumThreadsAdapter extends RecyclerView.Adapter<ForumThreadsAdapter.ThreadViewHolder> {
    private List<ForumThreadDto> threads;
    private OnThreadClickListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

    public interface OnThreadClickListener {
        void onThreadClick(ForumThreadDto thread);
    }

    public ForumThreadsAdapter(List<ForumThreadDto> threads, OnThreadClickListener listener) {
        this.threads = threads;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ThreadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemForumThreadBinding binding = ItemForumThreadBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new ThreadViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ThreadViewHolder holder, int position) {
        holder.bind(threads.get(position));
    }

    @Override
    public int getItemCount() {
        return threads.size();
    }

    public void updateData(List<ForumThreadDto> newThreads) {
        this.threads = newThreads;
        notifyDataSetChanged();
    }

    class ThreadViewHolder extends RecyclerView.ViewHolder {
        private ItemForumThreadBinding binding;

        public ThreadViewHolder(@NonNull ItemForumThreadBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ForumThreadDto thread) {
            binding.threadTitle.setText(thread.getTitle());
            binding.authorName.setText(thread.getAuthorName());
            
            // Post count
            int count = thread.getPostCount() != null ? thread.getPostCount() : 0;
            binding.postCount.setText(count + (count == 1 ? " postare" : " postari"));

            // Date formatting
            try {
                if (thread.getUpdatedAt() != null) {
                    // Simple date display - could be improved with relative time
                    binding.createdAt.setText(formatRelativeTime(thread.getUpdatedAt()));
                }
            } catch (Exception e) {
                binding.createdAt.setText("");
            }

            // Visual indicators
            if (thread.getPin() != null && thread.getPin()) {
                binding.pinnedIndicator.setVisibility(View.VISIBLE);
            } else {
                binding.pinnedIndicator.setVisibility(View.GONE);
            }

            if (thread.getIsLocked() != null && thread.getIsLocked()) {
                binding.lockedIndicator.setVisibility(View.VISIBLE);
            } else {
                binding.lockedIndicator.setVisibility(View.GONE);
            }

            // Click listener
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onThreadClick(thread);
                }
            });
        }

        private String formatRelativeTime(String dateTime) {
            try {
                // Simple implementation - could be improved
                return "recent";
            } catch (Exception e) {
                return "";
            }
        }
    }
}
