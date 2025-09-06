package com.proiect.camin.ui.admin.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView;
import androidx.annotation.NonNull;
import com.proiect.camin.R;
import com.proiect.camin.model.Student;

public class AddEditStudentDialog extends Dialog {
    
    private Context context;
    private Student student;
    private OnStudentSaveListener onStudentSaveListener;
    
    private EditText etFullName;
    private EditText etEmail;
    private EditText etField;
    private Spinner spinnerField;
    private Spinner spinnerStudyLevel;
    private Spinner spinnerYear;
    private Spinner spinnerFundingType;
    private Spinner spinnerExemption;
    private EditText etExemptionPct;
    
    public interface OnStudentSaveListener {
        void onStudentSave(Student student);
    }
    
    public AddEditStudentDialog(@NonNull Context context, Student student, OnStudentSaveListener listener) {
        super(context);
        this.context = context;
        this.student = student;
        this.onStudentSaveListener = listener;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_add_edit_student);
        
        // Make dialog full screen
        getWindow().setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        );
        
        setupViews();
        populateFields();
        setupListeners();
    }
    
    private void setupViews() {
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etField = findViewById(R.id.etField);
        spinnerField = findViewById(R.id.spinnerField);
        spinnerStudyLevel = findViewById(R.id.spinnerStudyLevel);
        spinnerYear = findViewById(R.id.spinnerYear);
        spinnerFundingType = findViewById(R.id.spinnerFundingType);
        spinnerExemption = findViewById(R.id.spinnerExemption);
        etExemptionPct = findViewById(R.id.etExemptionPct);
        
        // Setup study level spinner
        String[] studyLevels = {"Licență (L)", "Master (M)", "Doctorat (D)"};
        ArrayAdapter<String> studyLevelAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, studyLevels);
        studyLevelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStudyLevel.setAdapter(studyLevelAdapter);
        
        // Add listener for study level changes
        spinnerStudyLevel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) { // License
                    spinnerField.setVisibility(View.VISIBLE);
                    etField.setVisibility(View.GONE);
                } else { // Master or Doctorate
                    spinnerField.setVisibility(View.GONE);
                    etField.setVisibility(View.VISIBLE);
                }
                
                // Update year options dynamically based on study level
                updateYearSpinner(position);
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        // Setup year spinner (initial setup for Licență)
        updateYearSpinner(0); // Default to Licența (1-4 years)
        
        // Setup field spinner (for License level)
        String[] fields = {"CTI", "IS"};
        ArrayAdapter<String> fieldAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, fields);
        fieldAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerField.setAdapter(fieldAdapter);
        
        // Setup funding type spinner
        String[] fundingTypes = {"Buget", "Taxă"};
        ArrayAdapter<String> fundingTypeAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, fundingTypes);
        fundingTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFundingType.setAdapter(fundingTypeAdapter);
        
        // Setup exemption spinner
        String[] exemptions = {"None", "Orfan 1", "Orfan 2", "Cadru Didactic", "Social"};
        ArrayAdapter<String> exemptionAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, exemptions);
        exemptionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerExemption.setAdapter(exemptionAdapter);
        
        // Set dialog title
        TextView tvTitle = findViewById(R.id.tvTitle);
        if (student == null) {
            tvTitle.setText("Adauga Student Nou");
        } else {
            tvTitle.setText("Editeaza Student");
        }
    }
    
    private void populateFields() {
        if (student != null) {
            Log.d("AddEditStudentDialog", "Populating fields for student: " + student.toString());
            Log.d("AddEditStudentDialog", "Student year in populateFields: " + student.getYear());
            
            etFullName.setText(student.getFullName());
            etEmail.setText(student.getEmail());
            
            // Set field based on study level
            String field = student.getField();
            String studyLevel = student.getStudyLevel();
            if ("L".equals(studyLevel) && field != null) {
                if ("CTI".equals(field)) {
                    spinnerField.setSelection(0);
                } else if ("IS".equals(field)) {
                    spinnerField.setSelection(1);
                }
                spinnerField.setVisibility(View.VISIBLE);
                etField.setVisibility(View.GONE);
            } else {
                etField.setText(field);
                spinnerField.setVisibility(View.GONE);
                etField.setVisibility(View.VISIBLE);
            }
            
            // Set study level spinner
            if ("L".equals(studyLevel)) {
                spinnerStudyLevel.setSelection(0);
            } else if ("M".equals(studyLevel)) {
                spinnerStudyLevel.setSelection(1);
            } else if ("D".equals(studyLevel)) {
                spinnerStudyLevel.setSelection(2);
            }
            
            // Set year spinner
            Integer year = student.getYear();
            Log.d("AddEditStudentDialog", "Student year: " + year);
            if (year != null && year >= 1 && year <= 6) {
                spinnerYear.setSelection(year - 1);
                Log.d("AddEditStudentDialog", "Set year spinner to position: " + (year - 1));
            } else {
                // Default to first year if year is null or invalid
                spinnerYear.setSelection(0);
                Log.d("AddEditStudentDialog", "Set year spinner to default position: 0");
            }
            
            // Set funding type spinner
            String fundingType = student.getFundingType();
            if ("BUDGET".equalsIgnoreCase(fundingType) || "buget".equalsIgnoreCase(fundingType)) {
                spinnerFundingType.setSelection(0);
            } else if ("TAXA".equalsIgnoreCase(fundingType) || "taxa".equalsIgnoreCase(fundingType)) {
                spinnerFundingType.setSelection(1);
            }
            
            // Set exemption spinner
            String exemption = student.getExemption();
            if (exemption != null) {
                if ("none".equalsIgnoreCase(exemption)) {
                    spinnerExemption.setSelection(0);
                } else if ("orfan1".equalsIgnoreCase(exemption)) {
                    spinnerExemption.setSelection(1);
                } else if ("orfan2".equalsIgnoreCase(exemption)) {
                    spinnerExemption.setSelection(2);
                } else if ("cadru_didactic".equalsIgnoreCase(exemption)) {
                    spinnerExemption.setSelection(3);
                } else if ("social".equalsIgnoreCase(exemption)) {
                    spinnerExemption.setSelection(4);
                }
            }
            
            // Set exemption percentage
            Integer exemptionPct = student.getExemptionPct();
            if (exemptionPct != null) {
                etExemptionPct.setText(String.valueOf(exemptionPct));
            }
        }
    }
    
    private void setupListeners() {
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);
        
        btnSave.setOnClickListener(v -> saveStudent());
        btnCancel.setOnClickListener(v -> dismiss());
    }
    
    private void saveStudent() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        
        // Get field value based on study level
        String field;
        int studyLevelPosition = spinnerStudyLevel.getSelectedItemPosition();
        if (studyLevelPosition == 0) { // License - use spinner
            int fieldPosition = spinnerField.getSelectedItemPosition();
            if (fieldPosition == 0) field = "CTI";
            else if (fieldPosition == 1) field = "IS";
            else field = "CTI"; // default
        } else { // Master or Doctorate - use input
            field = etField.getText().toString().trim();
        }
        
        // Validation
        if (fullName.isEmpty()) {
            etFullName.setError("Numele complet este obligatoriu");
            return;
        }
        
        if (email.isEmpty()) {
            etEmail.setError("Email-ul este obligatoriu");
            return;
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email-ul nu este valid");
            return;
        }
        
        if (field.isEmpty()) {
            etField.setError("Specializarea este obligatorie");
            return;
        }
        
        // Get selected values
        String studyLevel = "";
        if (studyLevelPosition == 0) studyLevel = "L";
        else if (studyLevelPosition == 1) studyLevel = "M";
        else if (studyLevelPosition == 2) studyLevel = "D";
        
        Integer year = spinnerYear.getSelectedItemPosition() + 1;
        
        String fundingType = "";
        int fundingTypePosition = spinnerFundingType.getSelectedItemPosition();
        if (fundingTypePosition == 0) fundingType = "BUDGET";
        else if (fundingTypePosition == 1) fundingType = "TAXA";
        
        // Get exemption values
        String exemption = "none";
        int exemptionPosition = spinnerExemption.getSelectedItemPosition();
        if (exemptionPosition == 0) exemption = "none";
        else if (exemptionPosition == 1) exemption = "orfan1";
        else if (exemptionPosition == 2) exemption = "orfan2";
        else if (exemptionPosition == 3) exemption = "cadru_didactic";
        else if (exemptionPosition == 4) exemption = "social";
        
        Integer exemptionPct = 0;
        String exemptionPctStr = etExemptionPct.getText().toString().trim();
        if (!exemptionPctStr.isEmpty()) {
            try {
                exemptionPct = Integer.parseInt(exemptionPctStr);
                if (exemptionPct < 0 || exemptionPct > 100) {
                    etExemptionPct.setError("Procentul trebuie să fie între 0 și 100");
                    return;
                }
            } catch (NumberFormatException e) {
                etExemptionPct.setError("Procentul trebuie să fie un număr valid");
                return;
            }
        }
        
        // Create or update student
        Student newStudent;
        if (student == null) {
            newStudent = new Student(0L, email, fullName, field, studyLevel, year, fundingType, "STUDENT", null, exemption, exemptionPct);
        } else {
            newStudent = new Student(student.getId(), email, fullName, field, studyLevel, year, fundingType, "STUDENT", student.getCreatedAt(), exemption, exemptionPct);
        }
        
        Log.d("AddEditStudentDialog", "Sending student to save: " + newStudent.toString());
        Log.d("AddEditStudentDialog", "Student year being sent: " + year);
        
        if (onStudentSaveListener != null) {
            onStudentSaveListener.onStudentSave(newStudent);
        }
        
        dismiss();
    }
    
    private void updateYearSpinner(int studyLevelPosition) {
        String[] years;
        switch (studyLevelPosition) {
            case 0: // Licență
                years = new String[]{"Anul 1", "Anul 2", "Anul 3", "Anul 4"};
                break;
            case 1: // Master
                years = new String[]{"Anul 1", "Anul 2"};
                break;
            case 2: // Doctorat
                years = new String[]{"Anul 1", "Anul 2", "Anul 3", "Anul 4"};
                break;
            default:
                years = new String[]{"Anul 1"};
                break;
        }
        
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);
        
        // Reset year selection to first option when study level changes
        spinnerYear.setSelection(0);
    }
}
