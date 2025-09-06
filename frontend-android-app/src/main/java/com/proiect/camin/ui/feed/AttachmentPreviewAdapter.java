package com.proiect.camin.ui.feed;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.proiect.camin.R;

import java.util.List;

public class AttachmentPreviewAdapter extends RecyclerView.Adapter<AttachmentPreviewAdapter.ViewHolder> {
    
    private List<Uri> attachments;
    private OnRemoveClickListener removeListener;
    
    public interface OnRemoveClickListener {
        void onRemove(int position);
    }
    
    public AttachmentPreviewAdapter(List<Uri> attachments, OnRemoveClickListener removeListener) {
        this.attachments = attachments;
        this.removeListener = removeListener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_attachment_preview, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Uri uri = attachments.get(position);
        
        // Load image with Glide
        Glide.with(holder.itemView.getContext())
                .load(uri)
                .centerCrop()
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_error)
                .into(holder.imageView);
        
        // Remove button click
        holder.removeButton.setOnClickListener(v -> {
            if (removeListener != null) {
                removeListener.onRemove(position);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return attachments.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ImageView removeButton;
        
        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.ivPreview);
            removeButton = itemView.findViewById(R.id.ivRemove);
        }
    }
}
