package com.proiect.camin.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.proiect.camin.R;
import com.proiect.camin.model.Student;
import com.proiect.camin.ui.admin.adapter.StudentAdapter;
import com.proiect.camin.ui.admin.dialog.AddEditStudentDialog;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.services.ConnectivityService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StudentManagementActivity extends AppCompatActivity {
    private static final String TAG = "StudentManagement";
    
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private List<Student> students;
    private List<Student> allStudents; // Keep original list for search
    private EditText etSearch;
    private FloatingActionButton fabAddStudent;
    private CircularProgressIndicator progressIndicator;
    private AdminService adminService;
    private ConnectivityService connectivityService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_management);
        
        // Initialize ConnectivityService
        connectivityService = new ConnectivityService(this);
        
        setupToolbar();
        setupViews();
        
        // Get appropriate AdminService based on connectivity
        adminService = connectivityService.getAdminService();
        loadStudents();
    }
    
    private void setupToolbar() {
        // Find and set toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestionare Studenti");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    private void setupViews() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerView = findViewById(R.id.recyclerViewStudents);
        etSearch = findViewById(R.id.etSearch);
        fabAddStudent = findViewById(R.id.fabAddStudent);
        progressIndicator = findViewById(R.id.progressIndicator);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        students = new ArrayList<>();
        allStudents = new ArrayList<>();
        adapter = new StudentAdapter(students, this::onStudentClick, this::onStudentDelete);
        recyclerView.setAdapter(adapter);
        
        fabAddStudent.setOnClickListener(v -> showAddStudentDialog());
        
        // Setup pull-to-refresh
        swipeRefreshLayout.setOnRefreshListener(this::loadStudents);
        
        // Setup search functionality
        setupSearch();
    }
    
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                filterStudents(s.toString());
            }
        });
    }
    
    private void filterStudents(String query) {
        if (query.isEmpty()) {
            // Show all students
            students.clear();
            students.addAll(allStudents);
        } else {
            // Filter students based on query
            List<Student> filteredList = allStudents.stream()
                .filter(student -> 
                    student.getFullName().toLowerCase().contains(query.toLowerCase()) ||
                    student.getEmail().toLowerCase().contains(query.toLowerCase()) ||
                    (student.getField() != null && student.getField().toLowerCase().contains(query.toLowerCase()))
                )
                .collect(Collectors.toList());
            
            students.clear();
            students.addAll(filteredList);
        }
        adapter.notifyDataSetChanged();
    }
    
    private void showLoading(boolean show) {
        if (show) {
            progressIndicator.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            progressIndicator.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
    
    private void loadStudents() {
        // Check connectivity before loading
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet. Se folosesc datele locale.", Toast.LENGTH_LONG).show();
        }
        
        showLoading(true);
        adminService.getStudents(new AdminService.AdminCallback<List<Student>>() {
            @Override
            public void onSuccess(List<Student> result) {
                runOnUiThread(() -> {
                    showLoading(false);
                    swipeRefreshLayout.setRefreshing(false);
                    allStudents.clear();
                    allStudents.addAll(result);
                    students.clear();
                    students.addAll(result);
                    adapter.notifyDataSetChanged();
                    
                    // Show connectivity status
                    if (!connectivityService.isConnected()) {
                        Toast.makeText(StudentManagementActivity.this, 
                            "Datele sunt afișate din cache local", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(StudentManagementActivity.this, "Eroare: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void showAddStudentDialog() {
        // Check connectivity before adding
        if (!connectivityService.isConnected()) {
            Toast.makeText(this, "Nu ai conexiune la internet. Modificările vor fi salvate local.", Toast.LENGTH_LONG).show();
        }
        
        AddEditStudentDialog dialog = new AddEditStudentDialog(this, null, student -> {
            // Add new student via API
            showLoading(true);
            adminService.createStudent(student, new AdminService.AdminCallback<Student>() {
                @Override
                public void onSuccess(Student result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        students.add(result);
                        adapter.notifyItemInserted(students.size() - 1);
                        Toast.makeText(StudentManagementActivity.this, 
                            "Cont creat cu succes! Parola inițială: Start123! (trebuie schimbată la prima autentificare)", 
                            Toast.LENGTH_LONG).show();
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(StudentManagementActivity.this, "Eroare la adaugare: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
        dialog.show();
    }
    
    private void onStudentClick(Student student) {
        // Show edit dialog
        AddEditStudentDialog dialog = new AddEditStudentDialog(this, student, editedStudent -> {
            // Check connectivity before updating
            if (!connectivityService.isConnected()) {
                Toast.makeText(this, "Nu ai conexiune la internet. Modificările vor fi salvate local.", Toast.LENGTH_LONG).show();
            }
            
            // Update existing student via API
            showLoading(true);
            adminService.updateStudent(student.getId(), editedStudent, new AdminService.AdminCallback<Student>() {
                @Override
                public void onSuccess(Student result) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Log.d(TAG, "Student update success. Received student: " + result.toString());
                        Log.d(TAG, "Student year: " + result.getYear());
                        
                        int position = students.indexOf(student);
                        if (position != -1) {
                            Log.d(TAG, "Updating student at position: " + position);
                            students.set(position, result);
                            adapter.notifyItemChanged(position);
                            Toast.makeText(StudentManagementActivity.this, "Student actualizat cu succes", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(StudentManagementActivity.this, "Eroare la actualizare: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
        dialog.show();
    }
    
    private void onStudentDelete(Student student) {
        new AlertDialog.Builder(this)
            .setTitle("Stergere Student")
            .setMessage("Esti sigur ca vrei sa stergi studentul " + student.getFullName() + "?")
            .setPositiveButton("Da", (dialog, which) -> {
                // Check connectivity before deleting
                if (!connectivityService.isConnected()) {
                    Toast.makeText(this, "Nu ai conexiune la internet. Ștergerea va fi salvată local.", Toast.LENGTH_LONG).show();
                }
                
                // Delete student via API
                showLoading(true);
                adminService.deleteStudent(student.getId(), new AdminService.AdminCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            int position = students.indexOf(student);
                            if (position != -1) {
                                students.remove(position);
                                adapter.notifyItemRemoved(position);
                                Toast.makeText(StudentManagementActivity.this, "Student sters cu succes", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                    
                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            Toast.makeText(StudentManagementActivity.this, "Eroare la stergere: " + error, Toast.LENGTH_LONG).show();
                        });
                    }
                });
            })
            .setNegativeButton("Nu", null)
            .show();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_student_management, menu);
        return true;
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_search) {
            // TODO: Implement search functionality
            Toast.makeText(this, "Cautare va fi implementata", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
