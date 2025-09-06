package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.ForumThreadDto;

import java.util.List;

public class ForumThreadsAdminAdapter extends RecyclerView.Adapter<ForumThreadsAdminAdapter.ThreadViewHolder> {
    
    private List<ForumThreadDto> threads;
    private OnThreadActionListener listener;
    
    public interface OnThreadActionListener {
        void onViewPosts(ForumThreadDto thread);
        void onBanAuthor(ForumThreadDto thread);
        void onDeleteThread(ForumThreadDto thread);
    }
    
    public ForumThreadsAdminAdapter(List<ForumThreadDto> threads, OnThreadActionListener listener) {
        this.threads = threads;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ThreadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forum_thread_admin, parent, false);
        return new ThreadViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ThreadViewHolder holder, int position) {
        ForumThreadDto thread = threads.get(position);
        holder.bind(thread);
    }
    
    @Override
    public int getItemCount() {
        return threads != null ? threads.size() : 0;
    }
    
    public void updateData(List<ForumThreadDto> newThreads) {
        this.threads = newThreads;
        notifyDataSetChanged();
    }
    
    class ThreadViewHolder extends RecyclerView.ViewHolder {
        private TextView tvThreadTitle;
        private TextView tvThreadAuthor;
        private TextView tvThreadMeta;
        private Chip chipLocked;
        private MaterialButton btnViewPosts;
        private MaterialButton btnBanAuthor;
        private MaterialButton btnDeleteThread;
        
        ThreadViewHolder(@NonNull View itemView) {
            super(itemView);
            tvThreadTitle = itemView.findViewById(R.id.tvThreadTitle);
            tvThreadAuthor = itemView.findViewById(R.id.tvThreadAuthor);
            tvThreadMeta = itemView.findViewById(R.id.tvThreadMeta);
            chipLocked = itemView.findViewById(R.id.chipLocked);
            btnViewPosts = itemView.findViewById(R.id.btnViewPosts);
            btnBanAuthor = itemView.findViewById(R.id.btnBanAuthor);
            btnDeleteThread = itemView.findViewById(R.id.btnDeleteThread);
            
            btnViewPosts.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onViewPosts(threads.get(position));
                    }
                }
            });
            
            btnBanAuthor.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onBanAuthor(threads.get(position));
                    }
                }
            });
            
            btnDeleteThread.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onDeleteThread(threads.get(position));
                    }
                }
            });
        }
        
        void bind(ForumThreadDto thread) {
            tvThreadTitle.setText(thread.getTitle());
            tvThreadAuthor.setText("De: " + thread.getAuthorName() + " (ID: " + thread.getAuthorId() + ")");
            
            String meta = "Posturi: " + thread.getPostCount() + " • Creat: " + formatDate(thread.getCreatedAt());
            tvThreadMeta.setText(meta);
            
            // Show locked status if locked
            if (Boolean.TRUE.equals(thread.getIsLocked())) {
                chipLocked.setVisibility(View.VISIBLE);
            } else {
                chipLocked.setVisibility(View.GONE);
            }
        }
        
        private String formatDate(String dateTime) {
            if (dateTime == null || dateTime.isEmpty()) {
                return "Data necunoscută";
            }
            // Simple date formatting - in a real app you'd use proper date formatting
            try {
                return dateTime.substring(0, 10); // Just the date part "2024-12-05"
            } catch (Exception e) {
                return "Data necunoscută";
            }
        }
    }
}
