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
    
    public RoommatesAdapter() {
        super(DIFF_CALLBACK);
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
                   oldItem.isCurrentUser() == newItem.isCurrentUser();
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
        holder.bind(getItem(position));
    }
    
    static class RoommateViewHolder extends RecyclerView.ViewHolder {
        private final ItemRoommateBinding binding;
        
        public RoommateViewHolder(@NonNull ItemRoommateBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(RoomAssignmentDetailsDto.RoommateDto roommate) {
            binding.textStudentName.setText(roommate.getStudentName());
            binding.textStudentEmail.setText(roommate.getStudentEmail());
            binding.textAssignedFrom.setText("Cazat din: " + roommate.getAssignedFrom().format(DATE_FORMATTER));
            
            if (roommate.isCurrentUser()) {
                binding.textCurrentUser.setVisibility(android.view.View.VISIBLE);
                binding.cardView.setStrokeColor(0xFF2196F3); // Blue border for current user
                binding.cardView.setStrokeWidth(2);
            } else {
                binding.textCurrentUser.setVisibility(android.view.View.GONE);
                binding.cardView.setStrokeWidth(0);
            }
        }
    }
}
