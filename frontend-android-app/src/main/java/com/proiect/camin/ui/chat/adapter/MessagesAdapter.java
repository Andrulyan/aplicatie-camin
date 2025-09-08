package com.proiect.camin.ui.chat.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.databinding.ItemMessageBinding;
import com.proiect.camin.model.MessageDto;

import java.time.format.DateTimeFormatter;

public class MessagesAdapter extends ListAdapter<MessageDto, MessagesAdapter.MessageViewHolder> {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public MessagesAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<MessageDto> DIFF_CALLBACK = new DiffUtil.ItemCallback<MessageDto>() {
        @Override
        public boolean areItemsTheSame(@NonNull MessageDto oldItem, @NonNull MessageDto newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull MessageDto oldItem, @NonNull MessageDto newItem) {
            return oldItem.getContent().equals(newItem.getContent()) &&
                   oldItem.getIsRead().equals(newItem.getIsRead()) &&
                   oldItem.getIsEdited().equals(newItem.getIsEdited()) &&
                   oldItem.getIsSentByCurrentUser().equals(newItem.getIsSentByCurrentUser());
        }
    };

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMessageBinding binding = ItemMessageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MessageViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        private final ItemMessageBinding binding;

        public MessageViewHolder(@NonNull ItemMessageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MessageDto message) {
            // Hide all layouts first
            binding.sentMessageLayout.setVisibility(View.GONE);
            binding.receivedMessageLayout.setVisibility(View.GONE);
            binding.systemMessageLayout.setVisibility(View.GONE);

            if (message.getType() == MessageDto.MessageType.NOTIFICATION || 
                message.getType() == MessageDto.MessageType.ANNOUNCEMENT) {
                // System message
                bindSystemMessage(message);
            } else if (message.isSentByCurrentUser()) {
                // Sent message (current user)
                bindSentMessage(message);
            } else {
                // Received message (other user)
                bindReceivedMessage(message);
            }
        }

        private void bindSentMessage(MessageDto message) {
            binding.sentMessageLayout.setVisibility(View.VISIBLE);
            
            binding.sentMessageContent.setText(message.getContent());
            
            // Format time
            String timeText = formatTime(message);
            binding.sentMessageTime.setText(timeText);
            
            // Show edited label if message was edited
            if (message.isEdited()) {
                binding.sentMessageEditedLabel.setVisibility(View.VISIBLE);
            } else {
                binding.sentMessageEditedLabel.setVisibility(View.GONE);
            }
            
            // Show read status (checkmark)
            if (message.isRead()) {
                binding.sentMessageReadIcon.setVisibility(View.VISIBLE);
            } else {
                binding.sentMessageReadIcon.setVisibility(View.GONE);
            }
        }

        private void bindReceivedMessage(MessageDto message) {
            binding.receivedMessageLayout.setVisibility(View.VISIBLE);
            
            // Show sender name
            binding.receivedMessageSender.setText(message.getSenderName());
            binding.receivedMessageContent.setText(message.getContent());
            
            // Format time
            String timeText = formatTime(message);
            binding.receivedMessageTime.setText(timeText);
            
            // Show edited label if message was edited
            if (message.isEdited()) {
                binding.receivedMessageEditedLabel.setVisibility(View.VISIBLE);
            } else {
                binding.receivedMessageEditedLabel.setVisibility(View.GONE);
            }
        }

        private void bindSystemMessage(MessageDto message) {
            binding.systemMessageLayout.setVisibility(View.VISIBLE);
            binding.systemMessageContent.setText(message.getContent());
        }

        private String formatTime(MessageDto message) {
            if (message.getSentAt() == null) {
                return "";
            }
            
            // Use timeAgo if available, otherwise format time
            if (message.getTimeAgo() != null && !message.getTimeAgo().isEmpty()) {
                return message.getTimeAgo();
            }
            
            // Check if message was sent today
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.LocalDateTime messageTime = message.getSentAt();
            
            if (messageTime.toLocalDate().equals(now.toLocalDate())) {
                // Same day - show only time
                return messageTime.format(TIME_FORMATTER);
            } else {
                // Different day - show date and time
                return messageTime.format(DATE_TIME_FORMATTER);
            }
        }
    }
}
