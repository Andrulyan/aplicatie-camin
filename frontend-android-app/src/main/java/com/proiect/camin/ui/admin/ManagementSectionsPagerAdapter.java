package com.proiect.camin.ui.admin;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.proiect.camin.ui.admin.fragments.HousingRequestsManagementFragment;
import com.proiect.camin.ui.admin.fragments.TicketsManagementFragment;
import com.proiect.camin.ui.admin.fragments.PaymentsManagementFragment;
import com.proiect.camin.ui.admin.fragments.EventsManagementFragment;
import com.proiect.camin.ui.admin.fragments.ForumManagementFragment;
import com.proiect.camin.ui.admin.fragments.AnnouncementsManagementFragment;

public class ManagementSectionsPagerAdapter extends FragmentStateAdapter {
    
    public static final int HOUSING_REQUESTS_TAB = 0;
    public static final int TICKETS_TAB = 1;
    public static final int PAYMENTS_TAB = 2;
    public static final int EVENTS_TAB = 3;
    public static final int FORUM_TAB = 4;
    public static final int ANNOUNCEMENTS_TAB = 5;
    
    public ManagementSectionsPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }
    
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case HOUSING_REQUESTS_TAB:
                return new HousingRequestsManagementFragment();
            case TICKETS_TAB:
                return new TicketsManagementFragment();
            case PAYMENTS_TAB:
                return new PaymentsManagementFragment();
            case EVENTS_TAB:
                return new EventsManagementFragment();
            case FORUM_TAB:
                return new ForumManagementFragment();
            case ANNOUNCEMENTS_TAB:
                return new AnnouncementsManagementFragment();
            default:
                return new HousingRequestsManagementFragment();
        }
    }
    
    @Override
    public int getItemCount() {
        return 6; // Cereri, Tichete, Plăți, Evenimente, Forum, Anunțuri
    }
}
