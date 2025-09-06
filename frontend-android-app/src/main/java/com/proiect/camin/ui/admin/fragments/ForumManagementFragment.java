package com.proiect.camin.ui.admin.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.proiect.camin.R;
import com.proiect.camin.model.dto.ForumThreadDto;
import com.proiect.camin.model.dto.ForumPostDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.adapter.ForumThreadsAdminAdapter;
import com.proiect.camin.ui.admin.adapter.ForumPostsAdminAdapter;

import java.util.ArrayList;
import java.util.List;

public class ForumManagementFragment extends Fragment 
        implements ForumThreadsAdminAdapter.OnThreadActionListener, ForumPostsAdminAdapter.OnPostActionListener {
    
    private TextInputEditText etAuthorFilter;
    private MaterialButton btnShowThreads, btnShowPosts;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView recyclerView;
    private TextView emptyView;
    
    private AdminService adminService;
    private ForumThreadsAdminAdapter threadsAdapter;
    private ForumPostsAdminAdapter postsAdapter;
    
    private boolean showingThreads = true;
    private String currentAuthorFilter = null;
    private int currentPage = 0;
    private static final int PAGE_SIZE = 20;
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_forum_management, container, false);
        
        initViews(view);
        setupAdapters();
        setupListeners();
        
        adminService = new AdminService(getContext());
        
        loadData();
        
        return view;
    }
    
    private void initViews(View view) {
        etAuthorFilter = view.findViewById(R.id.etAuthorFilter);
        btnShowThreads = view.findViewById(R.id.btnShowThreads);
        btnShowPosts = view.findViewById(R.id.btnShowPosts);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        recyclerView = view.findViewById(R.id.recyclerView);
        emptyView = view.findViewById(R.id.emptyView);
    }
    
    private void setupAdapters() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        threadsAdapter = new ForumThreadsAdminAdapter(new ArrayList<>(), this);
        postsAdapter = new ForumPostsAdminAdapter(new ArrayList<>(), this);
        
        // Start with threads view
        recyclerView.setAdapter(threadsAdapter);
        updateButtonStates();
    }
    
    private void setupListeners() {
        // Author filter with debouncing
        etAuthorFilter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                currentAuthorFilter = s.toString().trim();
                if (currentAuthorFilter.isEmpty()) {
                    currentAuthorFilter = null;
                }
                currentPage = 0;
                loadData();
            }
        });
        
        btnShowThreads.setOnClickListener(v -> {
            if (!showingThreads) {
                showingThreads = true;
                recyclerView.setAdapter(threadsAdapter);
                updateButtonStates();
                currentPage = 0;
                loadData();
            }
        });
        
        btnShowPosts.setOnClickListener(v -> {
            if (showingThreads) {
                showingThreads = false;
                recyclerView.setAdapter(postsAdapter);
                updateButtonStates();
                currentPage = 0;
                loadData();
            }
        });
        
        swipeRefresh.setOnRefreshListener(() -> {
            currentPage = 0;
            loadData();
        });
    }
    
    private void updateButtonStates() {
        if (showingThreads) {
            btnShowThreads.setBackgroundTintList(getContext().getColorStateList(R.color.primary_color));
            btnShowPosts.setBackgroundTintList(null);
            emptyView.setText("Nu există thread-uri de moderat");
        } else {
            btnShowThreads.setBackgroundTintList(null);
            btnShowPosts.setBackgroundTintList(getContext().getColorStateList(R.color.primary_color));
            emptyView.setText("Nu există posturi de moderat");
        }
    }
    
    private void loadData() {
        swipeRefresh.setRefreshing(true);
        
        if (showingThreads) {
            loadThreads();
        } else {
            loadPosts();
        }
    }
    
    private void loadThreads() {
        adminService.getAllForumThreads(currentPage, PAGE_SIZE, null, currentAuthorFilter,
                new AdminService.AdminCallback<PageResponse<ForumThreadDto>>() {
                    @Override
                    public void onSuccess(PageResponse<ForumThreadDto> result) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                swipeRefresh.setRefreshing(false);
                                
                                if (result.getContent().isEmpty()) {
                                    emptyView.setVisibility(View.VISIBLE);
                                    recyclerView.setVisibility(View.GONE);
                                } else {
                                    emptyView.setVisibility(View.GONE);
                                    recyclerView.setVisibility(View.VISIBLE);
                                    threadsAdapter.updateData(result.getContent());
                                }
                            });
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                swipeRefresh.setRefreshing(false);
                                Toast.makeText(getContext(), "Eroare: " + error, Toast.LENGTH_SHORT).show();
                            });
                        }
                    }
                });
    }
    
    private void loadPosts() {
        adminService.getAllForumPosts(currentPage, PAGE_SIZE, null, currentAuthorFilter,
                new AdminService.AdminCallback<PageResponse<ForumPostDto>>() {
                    @Override
                    public void onSuccess(PageResponse<ForumPostDto> result) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                swipeRefresh.setRefreshing(false);
                                
                                if (result.getContent().isEmpty()) {
                                    emptyView.setVisibility(View.VISIBLE);
                                    recyclerView.setVisibility(View.GONE);
                                } else {
                                    emptyView.setVisibility(View.GONE);
                                    recyclerView.setVisibility(View.VISIBLE);
                                    postsAdapter.updateData(result.getContent());
                                }
                            });
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                swipeRefresh.setRefreshing(false);
                                Toast.makeText(getContext(), "Eroare: " + error, Toast.LENGTH_SHORT).show();
                            });
                        }
                    }
                });
    }
    
    // ForumThreadsAdminAdapter.OnThreadActionListener implementations
    @Override
    public void onViewPosts(ForumThreadDto thread) {
        // Switch to posts view and filter by thread
        showingThreads = false;
        recyclerView.setAdapter(postsAdapter);
        updateButtonStates();
        
        // Load posts for this thread
        adminService.getAllForumPosts(0, PAGE_SIZE, thread.getId(), null,
                new AdminService.AdminCallback<PageResponse<ForumPostDto>>() {
                    @Override
                    public void onSuccess(PageResponse<ForumPostDto> result) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                postsAdapter.updateData(result.getContent());
                                Toast.makeText(getContext(), "Afișez posturile din: " + thread.getTitle(), Toast.LENGTH_SHORT).show();
                            });
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(getContext(), "Eroare: " + error, Toast.LENGTH_SHORT).show();
                            });
                        }
                    }
                });
    }
    
    @Override
    public void onBanAuthor(ForumThreadDto thread) {
        showBanDialog(thread.getAuthorId(), thread.getAuthorName());
    }
    
    @Override
    public void onDeleteThread(ForumThreadDto thread) {
        new AlertDialog.Builder(getContext())
                .setTitle("Confirmă ștergerea")
                .setMessage("Ești sigur că vrei să ștergi thread-ul \"" + thread.getTitle() + "\"?\n\nAceasta va șterge și toate posturile din thread.")
                .setPositiveButton("Șterge", (dialog, which) -> deleteThread(thread.getId()))
                .setNegativeButton("Anulează", null)
                .show();
    }
    
    // ForumPostsAdminAdapter.OnPostActionListener implementations
    @Override
    public void onBanAuthor(ForumPostDto post) {
        showBanDialog(post.getAuthorId(), post.getAuthorName());
    }
    
    @Override
    public void onDeletePost(ForumPostDto post) {
        new AlertDialog.Builder(getContext())
                .setTitle("Confirmă ștergerea")
                .setMessage("Ești sigur că vrei să ștergi acest post?")
                .setPositiveButton("Șterge", (dialog, which) -> deletePost(post.getId()))
                .setNegativeButton("Anulează", null)
                .show();
    }
    
    private void showBanDialog(Long userId, String userName) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_ban_user, null);
        
        EditText etReason = dialogView.findViewById(R.id.etBanReason);
        Spinner spinnerDuration = dialogView.findViewById(R.id.spinnerBanDuration);
        
        // Setup duration spinner
        String[] durations = {"1h", "1d", "7d", "30d", "permanent"};
        String[] durationLabels = {"1 oră", "1 zi", "7 zile", "30 zile", "Permanent"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, durationLabels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDuration.setAdapter(adapter);
        
        new AlertDialog.Builder(getContext())
                .setTitle("Banează utilizator: " + userName)
                .setView(dialogView)
                .setPositiveButton("Banează", (dialog, which) -> {
                    String reason = etReason.getText().toString().trim();
                    if (reason.isEmpty()) {
                        reason = "Încălcarea regulilor forum-ului";
                    }
                    String duration = durations[spinnerDuration.getSelectedItemPosition()];
                    banUser(userId, reason, duration);
                })
                .setNegativeButton("Anulează", null)
                .show();
    }
    
    private void deleteThread(Long threadId) {
        adminService.deleteForumThread(threadId, new AdminService.AdminCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Thread șters cu succes", Toast.LENGTH_SHORT).show();
                        loadData(); // Refresh the list
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Eroare la ștergere: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }
    
    private void deletePost(Long postId) {
        adminService.deleteForumPost(postId, new AdminService.AdminCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Post șters cu succes", Toast.LENGTH_SHORT).show();
                        loadData(); // Refresh the list
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Eroare la ștergere: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }
    
    private void banUser(Long userId, String reason, String duration) {
        adminService.banUser(userId, reason, duration, new AdminService.AdminCallback<String>() {
            @Override
            public void onSuccess(String result) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), result, Toast.LENGTH_SHORT).show();
                        loadData(); // Refresh the list
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Eroare la banare: " + error, Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }
}
