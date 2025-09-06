package com.proiect.camin.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.TicketCommentDto;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TicketCommentsAdapter extends RecyclerView.Adapter<TicketCommentsAdapter.CommentViewHolder> {
    
    private List<TicketCommentDto> comments;
    
    public TicketCommentsAdapter(List<TicketCommentDto> comments) {
        this.comments = comments;
    }
    
    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_ticket_comment, parent, false);
        return new CommentViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        TicketCommentDto comment = comments.get(position);
        holder.bind(comment);
    }
    
    @Override
    public int getItemCount() {
        return comments != null ? comments.size() : 0;
    }
    
    static class CommentViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvAuthorName;
        private final TextView tvCommentText;
        private final TextView tvCreatedAt;
        
        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAuthorName = itemView.findViewById(R.id.tvAuthorName);
            tvCommentText = itemView.findViewById(R.id.tvCommentText);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
        }
        
        public void bind(TicketCommentDto comment) {
            tvAuthorName.setText(comment.getAuthorName() != null ? comment.getAuthorName() : "Admin");
            tvCommentText.setText(comment.getMessage());
            tvCreatedAt.setText(formatTimeAgo(comment.getCreatedAt()));
        }
        
        private String formatTimeAgo(String dateTimeStr) {
            if (dateTimeStr == null) return "";
            
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                Date date = inputFormat.parse(dateTimeStr);
                
                long diff = System.currentTimeMillis() - date.getTime();
                long minutes = diff / (60 * 1000);
                long hours = minutes / 60;
                long days = hours / 24;
                
                if (days > 0) {
                    return days + (days == 1 ? " zi în urmă" : " zile în urmă");
                } else if (hours > 0) {
                    return hours + (hours == 1 ? " oră în urmă" : " ore în urmă");
                } else if (minutes > 0) {
                    return minutes + (minutes == 1 ? " minut în urmă" : " minute în urmă");
                } else {
                    return "acum";
                }
            } catch (ParseException e) {
                return dateTimeStr;
            }
        }
    }
}
