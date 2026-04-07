package com.example.firstapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firstapplication.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

public class QuestsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_quests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvActive = view.findViewById(R.id.rv_active_quests);
        RecyclerView rvCompleted = view.findViewById(R.id.rv_completed_quests);

        rvActive.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCompleted.setLayoutManager(new LinearLayoutManager(getContext()));

        // Tab switching: Active <-> Completed
        TabLayout tabLayout = view.findViewById(R.id.tab_layout_quests);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    rvActive.setVisibility(View.VISIBLE);
                    rvCompleted.setVisibility(View.GONE);
                } else {
                    rvActive.setVisibility(View.GONE);
                    rvCompleted.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // Scroll to top on re-selection
                if (tab.getPosition() == 0) {
                    rvActive.smoothScrollToPosition(0);
                } else {
                    rvCompleted.smoothScrollToPosition(0);
                }
            }
        });

        // FAB — opens quest creation flow (wired in future sprint)
        FloatingActionButton fab = view.findViewById(R.id.fab_new_quest);
        fab.setOnClickListener(v ->
                Snackbar.make(v, getString(R.string.quests_fab_new), Snackbar.LENGTH_SHORT).show()
        );
    }
}
