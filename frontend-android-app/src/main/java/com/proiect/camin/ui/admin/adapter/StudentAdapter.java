package com.proiect.camin.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.proiect.camin.R;
import com.proiect.camin.model.Student;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {
    
    private List<Student> students;
    private OnStudentClickListener onStudentClickListener;
    private OnStudentDeleteListener onStudentDeleteListener;
    
    public interface OnStudentClickListener {
        void onStudentClick(Student student);
    }
    
    public interface OnStudentDeleteListener {
        void onStudentDelete(Student student);
    }
    
    public StudentAdapter(List<Student> students, OnStudentClickListener onStudentClickListener, OnStudentDeleteListener onStudentDeleteListener) {
        this.students = students;
        this.onStudentClickListener = onStudentClickListener;
        this.onStudentDeleteListener = onStudentDeleteListener;
    }
    
    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);
        holder.bind(student);
    }
    
    @Override
    public int getItemCount() {
        return students.size();
    }
    
    class StudentViewHolder extends RecyclerView.ViewHolder {
        private TextView tvStudentName;
        private TextView tvStudentEmail;
        private TextView tvStudentDetails;
        private ImageButton btnEdit;
        private ImageButton btnDelete;
        
        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvStudentDetails = itemView.findViewById(R.id.tvStudentDetails);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
        
        public void bind(Student student) {
            android.util.Log.d("StudentAdapter", "Binding student: " + student.getFullName() + ", Year: " + student.getYear());
            
            tvStudentName.setText(student.getFullName());
            tvStudentEmail.setText(student.getEmail());
            
            // Convert funding type to user-friendly text
            String fundingTypeDisplay = convertFundingTypeForDisplay(student.getFundingType());
            
            String details = "Anul " + student.getYear() + " • " + 
                           student.getField() + " • " + student.getStudyLevel() + " • " + 
                           fundingTypeDisplay;
            tvStudentDetails.setText(details);
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (onStudentClickListener != null) {
                    onStudentClickListener.onStudentClick(student);
                }
            });
            
            btnEdit.setOnClickListener(v -> {
                if (onStudentClickListener != null) {
                    onStudentClickListener.onStudentClick(student);
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                if (onStudentDeleteListener != null) {
                    onStudentDeleteListener.onStudentDelete(student);
                }
            });
        }
    }
    
    private String convertFundingTypeForDisplay(String fundingType) {
        if ("BUDGET".equalsIgnoreCase(fundingType) || "buget".equalsIgnoreCase(fundingType)) {
            return "Buget";
        } else if ("TAXA".equalsIgnoreCase(fundingType) || "taxa".equalsIgnoreCase(fundingType)) {
            return "Taxă";
        } else {
            return fundingType != null ? fundingType : "N/A";
        }
    }
}
