package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.ForumPostDto;

import java.util.List;

public class ForumPostsAdminAdapter extends RecyclerView.Adapter<ForumPostsAdminAdapter.PostViewHolder> {
    
    private List<ForumPostDto> posts;
    private OnPostActionListener listener;
    
    public interface OnPostActionListener {
        void onBanAuthor(ForumPostDto post);
        void onDeletePost(ForumPostDto post);
    }
    
    public ForumPostsAdminAdapter(List<ForumPostDto> posts, OnPostActionListener listener) {
        this.posts = posts;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forum_post_admin, parent, false);
        return new PostViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        ForumPostDto post = posts.get(position);
        holder.bind(post);
    }
    
    @Override
    public int getItemCount() {
        return posts != null ? posts.size() : 0;
    }
    
    public void updateData(List<ForumPostDto> newPosts) {
        this.posts = newPosts;
        notifyDataSetChanged();
    }
    
    class PostViewHolder extends RecyclerView.ViewHolder {
        private TextView tvPostThread;
        private TextView tvPostContent;
        private TextView tvPostAuthor;
        private MaterialButton btnBanAuthor;
        private MaterialButton btnDeletePost;
        
        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPostThread = itemView.findViewById(R.id.tvPostThread);
            tvPostContent = itemView.findViewById(R.id.tvPostContent);
            tvPostAuthor = itemView.findViewById(R.id.tvPostAuthor);
            btnBanAuthor = itemView.findViewById(R.id.btnBanAuthor);
            btnDeletePost = itemView.findViewById(R.id.btnDeletePost);
            
            btnBanAuthor.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onBanAuthor(posts.get(position));
                    }
                }
            });
            
            btnDeletePost.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onDeletePost(posts.get(position));
                    }
                }
            });
        }
        
        void bind(ForumPostDto post) {
            tvPostThread.setText("În: Thread ID " + post.getThreadId());
            tvPostContent.setText(post.getContent());
            
            String authorInfo = "De: " + post.getAuthorName() + " (ID: " + post.getAuthorId() + ") • " + formatDate(post.getCreatedAt());
            tvPostAuthor.setText(authorInfo);
        }
        
        private String formatDate(String dateTime) {
            if (dateTime == null || dateTime.isEmpty()) {
                return "Data necunoscută";
            }
            // Simple date formatting - in a real app you'd use proper date formatting
            try {
                return dateTime.substring(0, 16).replace("T", " "); // "2024-12-05 14:30"
            } catch (Exception e) {
                return "Data necunoscută";
            }
        }
    }
}
