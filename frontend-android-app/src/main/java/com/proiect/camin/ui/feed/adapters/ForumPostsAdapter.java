package com.proiect.camin.ui.feed.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.databinding.ItemForumPostBinding;
import com.proiect.camin.model.dto.ForumPostDto;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ForumPostsAdapter extends RecyclerView.Adapter<ForumPostsAdapter.PostViewHolder> {
    private List<ForumPostDto> posts;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

    public ForumPostsAdapter(List<ForumPostDto> posts) {
        this.posts = posts;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemForumPostBinding binding = ItemForumPostBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new PostViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.bind(posts.get(position));
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    public void updateData(List<ForumPostDto> newPosts) {
        this.posts = newPosts;
        notifyDataSetChanged();
    }

    public void addPost(ForumPostDto post) {
        posts.add(post);
        notifyItemInserted(posts.size() - 1);
    }

    class PostViewHolder extends RecyclerView.ViewHolder {
        private ItemForumPostBinding binding;

        public PostViewHolder(@NonNull ItemForumPostBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ForumPostDto post) {
            binding.authorName.setText(post.getAuthorName());
            binding.postContent.setText(post.getContent());

            // Date formatting
            try {
                if (post.getCreatedAt() != null) {
                    binding.createdAt.setText(formatRelativeTime(post.getCreatedAt()));
                }
            } catch (Exception e) {
                binding.createdAt.setText("");
            }
        }

        private String formatRelativeTime(String dateTime) {
            try {
                // Simple implementation - could be improved with relative time calculation
                return "recent";
            } catch (Exception e) {
                return "";
            }
        }
    }
}
