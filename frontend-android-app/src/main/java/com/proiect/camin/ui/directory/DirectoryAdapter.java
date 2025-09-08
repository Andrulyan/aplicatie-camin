package com.proiect.camin.ui.directory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.proiect.camin.R;
import com.proiect.camin.databinding.ItemStudentDirectoryBinding;
import com.proiect.camin.model.dto.StudentDirectoryDto;

import java.util.List;

public class DirectoryAdapter extends RecyclerView.Adapter<DirectoryAdapter.StudentViewHolder> {
    
    private List<StudentDirectoryDto> students;
    private OnStudentClickListener listener;
    private OnMessageClickListener messageClickListener;
    
    public interface OnStudentClickListener {
        void onStudentClick(StudentDirectoryDto student);
    }
    
    public interface OnMessageClickListener {
        void onMessageClick(StudentDirectoryDto student);
    }
    
    public DirectoryAdapter(List<StudentDirectoryDto> students) {
        this.students = students;
    }
    
    public void setOnStudentClickListener(OnStudentClickListener listener) {
        this.listener = listener;
    }
    
    public void setOnMessageClickListener(OnMessageClickListener listener) {
        this.messageClickListener = listener;
    }
    
    public void setStudents(List<StudentDirectoryDto> students) {
        this.students = students;
        notifyDataSetChanged();
    }
    
    public void addStudents(List<StudentDirectoryDto> newStudents) {
        int startPosition = students.size();
        students.addAll(newStudents);
        notifyItemRangeInserted(startPosition, newStudents.size());
    }
    
    public void clearStudents() {
        int size = students.size();
        students.clear();
        notifyItemRangeRemoved(0, size);
    }
    
    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudentDirectoryBinding binding = ItemStudentDirectoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StudentViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        StudentDirectoryDto student = students.get(position);
        holder.bind(student, messageClickListener);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onStudentClick(student);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return students.size();
    }
    
    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private final ItemStudentDirectoryBinding binding;
        
        public StudentViewHolder(@NonNull ItemStudentDirectoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        public void bind(StudentDirectoryDto student, OnMessageClickListener messageClickListener) {
            binding.tvStudentName.setText(student.getFullName());
            
            // Display academic info
            String academicInfo = student.getDisplayInfo();
            if (!academicInfo.isEmpty()) {
                binding.tvStudentInfo.setText(academicInfo);
                binding.tvStudentInfo.setVisibility(View.VISIBLE);
            } else {
                binding.tvStudentInfo.setVisibility(View.GONE);
            }
            
            // Display dorm info
            binding.tvDormInfo.setText(student.getDormDisplayName());
            
            // Set gender icon
            if ("M".equals(student.getGender())) {
                binding.ivGenderIcon.setImageResource(R.drawable.ic_male);
                binding.ivGenderIcon.setContentDescription("Masculin");
            } else if ("F".equals(student.getGender())) {
                binding.ivGenderIcon.setImageResource(R.drawable.ic_female);
                binding.ivGenderIcon.setContentDescription("Feminin");
            } else {
                binding.ivGenderIcon.setVisibility(View.GONE);
            }
            
            // Set message button click listener
            binding.btnMessage.setOnClickListener(v -> {
                if (messageClickListener != null) {
                    messageClickListener.onMessageClick(student);
                }
            });
        }
    }
}
