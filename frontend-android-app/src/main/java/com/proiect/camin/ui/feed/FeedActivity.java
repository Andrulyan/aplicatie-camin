package com.proiect.camin.ui.feed;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.google.android.material.tabs.TabLayout;
import com.proiect.camin.databinding.ActivityFeedBinding;
import com.proiect.camin.ui.feed.fragments.AnnouncementsFragment;
import com.proiect.camin.ui.feed.fragments.EventsFragment;
import com.proiect.camin.ui.feed.fragments.ForumFragment;
import com.proiect.camin.ui.feed.fragments.RecommendationsFragment;

public class FeedActivity extends AppCompatActivity {
    private ActivityFeedBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFeedBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupViewPager();
        setupFab();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Feed");
        }
    }

    private void setupViewPager() {
        FeedPagerAdapter adapter = new FeedPagerAdapter(getSupportFragmentManager());
        binding.viewPager.setAdapter(adapter);
        binding.tabLayout.setupWithViewPager(binding.viewPager);
    }

    private void setupFab() {
        binding.fabReportIssue.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReportIssueActivity.class);
            startActivity(intent);
        });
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

    private static class FeedPagerAdapter extends FragmentPagerAdapter {
        private final String[] tabTitles = {"Anunturi", "Evenimente", "Forum", "Recomandari"};

        public FeedPagerAdapter(FragmentManager fm) {
            super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @Override
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    return new AnnouncementsFragment();
                case 1:
                    return new EventsFragment();
                case 2:
                    return new ForumFragment();
                case 3:
                    return new RecommendationsFragment();
                default:
                    return new AnnouncementsFragment();
            }
        }

        @Override
        public int getCount() {
            return tabTitles.length;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return tabTitles[position];
        }
    }
}
