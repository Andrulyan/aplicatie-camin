package com.proiect.camin.ui.feed;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.proiect.camin.databinding.ActivityForumThreadsBinding;

public class ForumThreadsActivity extends AppCompatActivity {
    private ActivityForumThreadsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForumThreadsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        long categoryId = getIntent().getLongExtra("categoryId", 0);
        String categoryName = getIntent().getStringExtra("categoryName");

        setupToolbar(categoryName);

        // TODO: Implement full forum threads functionality
        Toast.makeText(this, "Forum threads pentru categoria: " + categoryName + " (ID: " + categoryId + ")", Toast.LENGTH_LONG).show();
    }

    private void setupToolbar(String categoryName) {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(categoryName != null ? categoryName : "Forum Threads");
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
