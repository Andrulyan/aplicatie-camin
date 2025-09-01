package com.proiect.camin.ui.feed.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.proiect.camin.databinding.FragmentForumBinding;
import com.proiect.camin.model.dto.ForumCategoryDto;
import com.proiect.camin.network.FeedApi;
import com.proiect.camin.network.RetrofitProvider;
import com.proiect.camin.ui.feed.ForumThreadsActivity;
import com.proiect.camin.ui.feed.adapters.ForumCategoriesAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForumFragment extends Fragment implements ForumCategoriesAdapter.OnCategoryClickListener {
    private static final String TAG = "ForumFragment";
    private FragmentForumBinding binding;
    private ForumCategoriesAdapter adapter;
    private FeedApi feedApi;
    private boolean isLoading = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentForumBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        feedApi = RetrofitProvider.getFeedApi(requireContext());
        setupRecyclerView();
        setupSwipeRefresh();
        loadCategories();
    }

    private void setupRecyclerView() {
        adapter = new ForumCategoriesAdapter(new ArrayList<>(), this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(this::loadCategories);
    }

    private void loadCategories() {
        if (isLoading) return;
        
        isLoading = true;
        binding.progressBar.setVisibility(View.VISIBLE);

        Call<List<ForumCategoryDto>> call = feedApi.getForumCategories();
        call.enqueue(new Callback<List<ForumCategoryDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<ForumCategoryDto>> call, @NonNull Response<List<ForumCategoryDto>> response) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateData(response.body());
                } else {
                    Log.e(TAG, "Failed to load categories: " + response.code());
                    Toast.makeText(getContext(), "Eroare la incarcarea categoriilor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<ForumCategoryDto>> call, @NonNull Throwable t) {
                isLoading = false;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Network error loading categories", t);
                Toast.makeText(getContext(), "Eroare de conexiune", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onCategoryClick(ForumCategoryDto category) {
        Intent intent = new Intent(getContext(), ForumThreadsActivity.class);
        intent.putExtra("categoryId", category.getId());
        intent.putExtra("categoryName", category.getName());
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
