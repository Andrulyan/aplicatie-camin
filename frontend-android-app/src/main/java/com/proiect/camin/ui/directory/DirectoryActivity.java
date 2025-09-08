package com.proiect.camin.ui.directory;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.proiect.camin.R;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.data.TokenStore;
import com.proiect.camin.databinding.ActivityDirectoryBinding;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.model.dto.StudentDirectoryDto;
import com.proiect.camin.model.Dorm;
import com.proiect.camin.network.StudentApi;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.services.ConnectivityService;
import com.proiect.camin.ui.chat.ChatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DirectoryActivity extends AppCompatActivity implements DirectoryAdapter.OnStudentClickListener, DirectoryAdapter.OnMessageClickListener {
    
    private static final String TAG = "DirectoryActivity";
    private static final int PAGE_SIZE = 20;
    
    private ActivityDirectoryBinding binding;
    private StudentApi studentApi;
    private TokenStore tokenStore;
    private DirectoryAdapter adapter;
    private AdminService adminService;
    private ConnectivityService connectivityService;
    
    private String currentQuery = "";
    private String currentDorm = "";
    private Integer currentYear = null;
    private int currentPage = 0;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDirectoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupToolbar();
        initializeServices();
        setupRecyclerView();
        setupSearch();
        setupFilters();
        setupSwipeRefresh();
        
        loadStudents(true);
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Căutare studenți");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void initializeServices() {
        tokenStore = TokenStore.getInstance(this);
        studentApi = RetrofitProvider.getStudentApi(this);
        connectivityService = new ConnectivityService(this);
        adminService = new AdminService(this);
    }
    
    private void setupRecyclerView() {
        adapter = new DirectoryAdapter(new ArrayList<>());
        adapter.setOnStudentClickListener(this);
        adapter.setOnMessageClickListener(this);
        binding.recyclerViewStudents.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewStudents.setAdapter(adapter);
        
        // Add scroll listener for pagination
        binding.recyclerViewStudents.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null && !isLoading && !isLastPage) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                    
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0
                            && totalItemCount >= PAGE_SIZE) {
                        loadStudents(false);
                    }
                }
            }
        });
    }
    
    private void setupSearch() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                binding.searchView.clearFocus();
                return true;
            }
            
            @Override
            public boolean onQueryTextChange(String newText) {
                if (TextUtils.isEmpty(newText)) {
                    performSearch("");
                }
                return true;
            }
        });
        
        binding.searchView.setOnCloseListener(() -> {
            performSearch("");
            return false;
        });
    }
    
    private void setupFilters() {
        // Setup dorm filter - load dynamically from backend
        loadDormsForFilter();
        
        binding.spinnerDorm.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = (String) parent.getItemAtPosition(position);
                currentDorm = position == 0 ? "" : selected;
                loadStudents(true);
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        // Setup year filter
        List<String> yearOptions = Arrays.asList("Toți anii", "Anul 1", "Anul 2", "Anul 3", "Anul 4");
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, yearOptions);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerYear.setAdapter(yearAdapter);
        
        binding.spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentYear = position == 0 ? null : position;
                loadStudents(true);
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(() -> loadStudents(true));
    }
    
    private void performSearch(String query) {
        currentQuery = query.trim();
        loadStudents(true);
    }
    
    /**
     * Load dorms from backend and populate the dorm filter spinner
     */
    private void loadDormsForFilter() {
        Log.d(TAG, "Loading dorms for filter spinner");
        
        adminService.getDorms(new AdminService.AdminCallback<List<Dorm>>() {
            @Override
            public void onSuccess(List<Dorm> dorms) {
                runOnUiThread(() -> {
                    // Create list with "Toate căminele" as first option
                    List<String> dormOptions = new ArrayList<>();
                    dormOptions.add("Toate căminele");
                    
                    // Add active dorms only
                    for (Dorm dorm : dorms) {
                        if (dorm.getActive() != null && dorm.getActive() && dorm.getName() != null) {
                            dormOptions.add(dorm.getName()); // P3, P5, P6, P16, P22
                        }
                    }
                    
                    Log.d(TAG, "Loaded " + (dormOptions.size() - 1) + " dorms: " + dormOptions);
                    
                    // Setup adapter with loaded dorms
                    ArrayAdapter<String> dormAdapter = new ArrayAdapter<>(
                            DirectoryActivity.this, 
                            android.R.layout.simple_spinner_item, 
                            dormOptions);
                    dormAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerDorm.setAdapter(dormAdapter);
                });
            }
            
            @Override
            public void onError(String error) {
                Log.e(TAG, "Error loading dorms: " + error);
                runOnUiThread(() -> {
                    // Fallback to a basic list if loading fails
                    List<String> fallbackOptions = Arrays.asList("Toate căminele", "P3", "P5", "P6", "P16", "P22");
                    ArrayAdapter<String> fallbackAdapter = new ArrayAdapter<>(
                            DirectoryActivity.this, 
                            android.R.layout.simple_spinner_item, 
                            fallbackOptions);
                    fallbackAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerDorm.setAdapter(fallbackAdapter);
                    
                    // Show error message
                    Toast.makeText(DirectoryActivity.this, 
                            "Nu s-au putut încărca căminele. Se folosește lista de bază.", 
                            Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void loadStudents(boolean refresh) {
        if (isLoading) return;
        
        if (refresh) {
            currentPage = 0;
            isLastPage = false;
            adapter.clearStudents();
        }
        
        isLoading = true;
        if (refresh) {
            binding.swipeRefresh.setRefreshing(true);
        } else {
            binding.progressBar.setVisibility(View.VISIBLE);
        }
        
        Log.d(TAG, "Loading students - Page: " + currentPage + ", Query: '" + currentQuery + 
                "', Dorm: '" + currentDorm + "', Year: " + currentYear);
        
        Call<PageResponse<StudentDirectoryDto>> call = studentApi.searchDirectory(
                currentQuery.isEmpty() ? null : currentQuery,
                currentDorm.isEmpty() ? null : currentDorm,
                currentYear,
                currentPage,
                PAGE_SIZE
        );
        
        call.enqueue(new Callback<PageResponse<StudentDirectoryDto>>() {
            @Override
            public void onResponse(Call<PageResponse<StudentDirectoryDto>> call, 
                                 Response<PageResponse<StudentDirectoryDto>> response) {
                isLoading = false;
                binding.swipeRefresh.setRefreshing(false);
                binding.progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    PageResponse<StudentDirectoryDto> pageResponse = response.body();
                    List<StudentDirectoryDto> students = pageResponse.getContent();
                    
                    if (refresh) {
                        adapter.setStudents(students);
                        updateResultsInfo(pageResponse.getTotalElements(), currentQuery, currentDorm, currentYear);
                    } else {
                        adapter.addStudents(students);
                    }
                    
                    isLastPage = pageResponse.isLast();
                    if (!isLastPage) {
                        currentPage++;
                    }
                    
                    Log.d(TAG, "Loaded " + students.size() + " students. Total: " + pageResponse.getTotalElements());
                } else {
                    Log.e(TAG, "Error loading students: " + response.code() + " " + response.message());
                    showError("Eroare la încărcarea studenților: " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<PageResponse<StudentDirectoryDto>> call, Throwable t) {
                isLoading = false;
                binding.swipeRefresh.setRefreshing(false);
                binding.progressBar.setVisibility(View.GONE);
                
                Log.e(TAG, "Network error loading students", t);
                showError("Eroare de rețea: " + t.getMessage());
            }
        });
    }
    
    private void updateResultsInfo(long totalResults, String query, String dorm, Integer year) {
        StringBuilder info = new StringBuilder();
        info.append(totalResults).append(" studenți găsiți");
        
        if (!query.isEmpty() || !dorm.isEmpty() || year != null) {
            info.append(" pentru: ");
            List<String> filters = new ArrayList<>();
            if (!query.isEmpty()) {
                filters.add("\"" + query + "\"");
            }
            if (!dorm.isEmpty()) {
                filters.add(dorm);
            }
            if (year != null) {
                filters.add("Anul " + year);
            }
            info.append(String.join(", ", filters));
        }
        
        binding.tvResultsInfo.setText(info.toString());
        binding.tvResultsInfo.setVisibility(View.VISIBLE);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    @Override
    public void onStudentClick(StudentDirectoryDto student) {
        // Open student profile activity
        Intent intent = StudentProfileActivity.newIntent(this, student.getId(), student.getFullName());
        startActivity(intent);
    }
    
    @Override
    public void onMessageClick(StudentDirectoryDto student) {
        // TODO: Direct messaging not yet implemented - backend only allows roommate chats
        Toast.makeText(this, 
            "Funcționalitate în dezvoltare: Mesaje directe\n" +
            "Momentan doar roommates pot să comunice", 
            Toast.LENGTH_LONG).show();
        
        // Future implementation:
        // Intent chatIntent = ChatActivity.newIntent(this, student.getId(), student.getFullName(), null);
        // startActivity(chatIntent);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
