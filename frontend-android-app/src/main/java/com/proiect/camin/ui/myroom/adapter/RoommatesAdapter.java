package com.proiect.camin.ui.myroom.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.databinding.ItemRoommateBinding;
import com.proiect.camin.ui.myroom.RoomAssignmentDetailsDto;

import java.time.format.DateTimeFormatter;

public class RoommatesAdapter extends ListAdapter<RoomAssignmentDetailsDto.RoommateDto, RoommatesAdapter.RoommateViewHolder> {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    public interface OnMessageClickListener {
        void onMessageClick(RoomAssignmentDetailsDto.RoommateDto roommate);
    }
    
    private OnMessageClickListener messageClickListener;
    
    public RoommatesAdapter() {
        super(DIFF_CALLBACK);
    }
    
    public RoommatesAdapter(OnMessageClickListener messageClickListener) {
        super(DIFF_CALLBACK);
        this.messageClickListener = messageClickListener;
    }
    
    public void setOnMessageClickListener(OnMessageClickListener listener) {
        this.messageClickListener = listener;
    }
    
    private static final DiffUtil.ItemCallback<RoomAssignmentDetailsDto.RoommateDto> DIFF_CALLBACK = 
            new DiffUtil.ItemCallback<RoomAssignmentDetailsDto.RoommateDto>() {
        @Override
        public boolean areItemsTheSame(@NonNull RoomAssignmentDetailsDto.RoommateDto oldItem, 
                                      @NonNull RoomAssignmentDetailsDto.RoommateDto newItem) {
            return oldItem.getStudentId().equals(newItem.getStudentId());
        }
        
        @Override
        public boolean areContentsTheSame(@NonNull RoomAssignmentDetailsDto.RoommateDto oldItem, 
                                         @NonNull RoomAssignmentDetailsDto.RoommateDto newItem) {
            return oldItem.getStudentName().equals(newItem.getStudentName()) &&
                   oldItem.getStudentEmail().equals(newItem.getStudentEmail()) &&
                   oldItem.getAssignedFrom().equals(newItem.getAssignedFrom()) &&
                   oldItem.isCurrentUser() == newItem.isCurrentUser() &&
                   equals(oldItem.getFaculty(), newItem.getFaculty()) &&
                   equals(oldItem.getStudyLevel(), newItem.getStudyLevel()) &&
                   equals(oldItem.getYear(), newItem.getYear());
        }
        
        private boolean equals(Object a, Object b) {
            return (a == b) || (a != null && a.equals(b));
        }
    };
    
    @NonNull
    @Override
    public RoommateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRoommateBinding binding = ItemRoommateBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RoommateViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull RoommateViewHolder holder, int position) {
        holder.bind(getItem(position), messageClickListener);
    }
    
    static class RoommateViewHolder extends RecyclerView.ViewHolder {
        private final ItemRoommateBinding binding;
        
        public RoommateViewHolder(@NonNull ItemRoommateBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(RoomAssignmentDetailsDto.RoommateDto roommate, OnMessageClickListener messageClickListener) {
            binding.textStudentName.setText(roommate.getStudentName());
            binding.textStudentEmail.setText(roommate.getStudentEmail());
            
            // Display faculty, study level, and year
            StringBuilder studentInfo = new StringBuilder();
            if (roommate.getFaculty() != null && !roommate.getFaculty().isEmpty()) {
                studentInfo.append(roommate.getFaculty());
            }
            if (roommate.getStudyLevel() != null && roommate.getYear() != null) {
                if (studentInfo.length() > 0) studentInfo.append(" • ");
                studentInfo.append(roommate.getStudyLevel()).append(roommate.getYear());
            }
            
            if (studentInfo.length() > 0) {
                binding.textStudentInfo.setText(studentInfo.toString());
                binding.textStudentInfo.setVisibility(android.view.View.VISIBLE);
            } else {
                binding.textStudentInfo.setVisibility(android.view.View.GONE);
            }
            
            binding.textAssignedFrom.setText("Cazat din: " + roommate.getAssignedFrom().format(DATE_FORMATTER));
            
            if (roommate.isCurrentUser()) {
                binding.textCurrentUser.setVisibility(android.view.View.VISIBLE);
                binding.cardView.setStrokeColor(0xFF2196F3); // Blue border for current user
                binding.cardView.setStrokeWidth(2);
                binding.btnMessage.setVisibility(android.view.View.GONE); // Hide message button for self
            } else {
                binding.textCurrentUser.setVisibility(android.view.View.GONE);
                binding.cardView.setStrokeWidth(0);
                binding.btnMessage.setVisibility(android.view.View.VISIBLE); // Show message button for roommates
            }
            
            // Set click listener for message button
            binding.btnMessage.setOnClickListener(v -> {
                if (messageClickListener != null) {
                    messageClickListener.onMessageClick(roommate);
                }
            });
        }
    }
}
