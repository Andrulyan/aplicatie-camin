package com.proiect.camin.ui.admin.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.proiect.camin.model.dto.AnnouncementDto;
import com.proiect.camin.model.dto.PageResponse;
import com.proiect.camin.services.AdminService;
import com.proiect.camin.ui.admin.adapter.AnnouncementsAdminAdapter;
import com.proiect.camin.ui.admin.CreateAnnouncementActivity;

import java.util.ArrayList;
import java.util.List;

public class AnnouncementsManagementFragment extends Fragment {
    
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView recyclerView;
    private LinearLayout emptyView;
    private TextView emptyMessage;
    
    private AdminService adminService;
    private AnnouncementsAdminAdapter announcementsAdapter;
    
    private MaterialButton btnAddAnnouncement;
    private TextInputEditText etSearch;
    
    private List<AnnouncementDto> allAnnouncements = new ArrayList<>();
    private String currentSearchQuery = "";
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_announcements_management, container, false);
        
        initViews(view);
        setupAdapters();
        setupListeners();
        
        adminService = new AdminService(getContext());
        
        loadAnnouncements();
        
        return view;
    }
    
    private void initViews(View view) {
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        recyclerView = view.findViewById(R.id.recyclerView);
        emptyView = view.findViewById(R.id.emptyView);
        emptyMessage = view.findViewById(R.id.emptyMessage);
        btnAddAnnouncement = view.findViewById(R.id.btnAddAnnouncement);
        etSearch = view.findViewById(R.id.etSearch);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }
    
    private void setupAdapters() {
        announcementsAdapter = new AnnouncementsAdminAdapter(getContext(), new ArrayList<>(), this::onAnnouncementAction);
        recyclerView.setAdapter(announcementsAdapter);
    }
    
    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadAnnouncements);
        btnAddAnnouncement.setOnClickListener(v -> showAddAnnouncementDialog());
        
        // Search functionality
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            try {
                currentSearchQuery = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
                filterAnnouncements();
            } catch (Exception e) {
                android.util.Log.e("AnnouncementsFragment", "Error in search", e);
            }
            return true;
        });
    }
    
    private void loadAnnouncements() {
        swipeRefresh.setRefreshing(true);
        
        adminService.getAllAnnouncements(0, 1000, new AdminService.AdminCallback<PageResponse<AnnouncementDto>>() {
            @Override
            public void onSuccess(PageResponse<AnnouncementDto> response) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        try {
                            if (swipeRefresh != null) {
                                swipeRefresh.setRefreshing(false);
                            }
                            allAnnouncements.clear();
                            
                            if (response != null && response.getContent() != null) {
                                allAnnouncements.addAll(response.getContent());
                                filterAnnouncements();
                                if (getContext() != null) {
                                    Toast.makeText(getContext(), "Încărcate " + response.getContent().size() + " anunțuri", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                android.util.Log.w("AnnouncementsFragment", "Response or content is null");
                                if (getContext() != null) {
                                    Toast.makeText(getContext(), "Nu s-au putut încărca anunțurile", Toast.LENGTH_SHORT).show();
                                }
                            }
                        } catch (Exception e) {
                            android.util.Log.e("AnnouncementsFragment", "Error processing success response", e);
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Eroare la procesarea răspunsului", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            }
            
            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        try {
                            if (swipeRefresh != null) {
                                swipeRefresh.setRefreshing(false);
                            }
                            if (getContext() != null) {
                                String errorMsg = error != null ? error : "Eroare necunoscută";
                                Toast.makeText(getContext(), "Eroare la încărcarea anunțurilor: " + errorMsg, Toast.LENGTH_SHORT).show();
                            }
                            android.util.Log.e("AnnouncementsFragment", "Load error: " + error);
                        } catch (Exception e) {
                            android.util.Log.e("AnnouncementsFragment", "Error in error callback", e);
                        }
                    });
                }
            }
        });
    }
    
    private void filterAnnouncements() {
        List<AnnouncementDto> filteredList = new ArrayList<>();
        
        try {
            for (AnnouncementDto announcement : allAnnouncements) {
                if (announcement == null) continue;
                
                String title = announcement.getTitle() != null ? announcement.getTitle() : "";
                String body = announcement.getBody() != null ? announcement.getBody() : "";
                String audience = announcement.getAudience() != null ? announcement.getAudience() : "";
                
                if (currentSearchQuery.isEmpty() || 
                    title.toLowerCase().contains(currentSearchQuery.toLowerCase()) ||
                    body.toLowerCase().contains(currentSearchQuery.toLowerCase()) ||
                    audience.toLowerCase().contains(currentSearchQuery.toLowerCase())) {
                    filteredList.add(announcement);
                }
            }
            
            if (announcementsAdapter != null) {
                announcementsAdapter.updateData(filteredList);
            }
            updateEmptyState(filteredList.isEmpty());
        } catch (Exception e) {
            android.util.Log.e("AnnouncementsFragment", "Error filtering announcements", e);
            if (getContext() != null) {
                Toast.makeText(getContext(), "Eroare la filtrarea anunțurilor", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void onAnnouncementAction(AnnouncementDto announcement, String action) {
        switch (action) {
            case "edit":
                editAnnouncement(announcement);
                break;
            case "delete":
                deleteAnnouncement(announcement);
                break;
            case "view_details":
                viewAnnouncementDetails(announcement);
                break;
        }
    }
    
    private void editAnnouncement(AnnouncementDto announcement) {
        Intent intent = new Intent(getContext(), CreateAnnouncementActivity.class);
        intent.putExtra("announcement_id", announcement.getId());
        intent.putExtra("announcement_title", announcement.getTitle());
        intent.putExtra("announcement_body", announcement.getBody());
        intent.putExtra("announcement_published_at", announcement.getPublishedAt());
        intent.putExtra("announcement_expires_at", announcement.getExpiresAt());
        intent.putExtra("announcement_audience", announcement.getAudience());
        intent.putExtra("is_edit", true);
        startActivity(intent);
    }
    
    private void deleteAnnouncement(AnnouncementDto announcement) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Ștergere anunț");
        builder.setMessage("Sunteți sigur că doriți să ștergeți anunțul \"" + announcement.getTitle() + "\"?");
        
        builder.setPositiveButton("Șterge", (dialog, which) -> {
            adminService.deleteAnnouncement(announcement.getId(), new AdminService.AdminCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Anunț șters cu succes", Toast.LENGTH_SHORT).show();
                            loadAnnouncements();
                        });
                    }
                }
                
                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Eroare la ștergerea anunțului: " + error, Toast.LENGTH_LONG).show();
                        });
                    }
                }
            });
        });
        builder.setNegativeButton("Anulează", null);
        builder.show();
    }
    
    private void viewAnnouncementDetails(AnnouncementDto announcement) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(announcement.getTitle());
        
        String details = "Conținut: " + announcement.getBody() + "\n\n" +
                        "Publicat la: " + announcement.getPublishedAt() + "\n" +
                        "Expiră la: " + (announcement.getExpiresAt() != null ? announcement.getExpiresAt() : "Nu expiră") + "\n" +
                        "Audiența: " + (announcement.getAudience() != null ? announcement.getAudience() : "Toți");
        
        builder.setMessage(details);
        builder.setPositiveButton("OK", null);
        builder.show();
    }
    
    private void showAddAnnouncementDialog() {
        Intent intent = new Intent(getContext(), CreateAnnouncementActivity.class);
        startActivity(intent);
    }
    
    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            emptyMessage.setText(currentSearchQuery.isEmpty() ? 
                "Nu există anunțuri momentan." : 
                "Nu au fost găsite anunțuri pentru căutarea \"" + currentSearchQuery + "\".");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning from create/edit activity
        loadAnnouncements();
    }
}
