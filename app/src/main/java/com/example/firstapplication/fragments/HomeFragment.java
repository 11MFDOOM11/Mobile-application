package com.example.firstapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firstapplication.R;
import com.google.android.material.progressindicator.LinearProgressIndicator;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // XP progress bar — starts at 0/1000
        LinearProgressIndicator progressXp = view.findViewById(R.id.progress_xp);
        progressXp.setMax(1000);
        progressXp.setProgress(0, false);

        // Level and XP display
        TextView tvLevelValue = view.findViewById(R.id.tv_level_value);
        TextView tvXpValue = view.findViewById(R.id.tv_xp_value);
        tvLevelValue.setText("1");
        tvXpValue.setText("0 / 1000");

        // Streak counter
        TextView tvStreakValue = view.findViewById(R.id.tv_streak_value);
        tvStreakValue.setText("0");

        // Horizontal active-quests RecyclerView
        RecyclerView rvActiveQuests = view.findViewById(R.id.rv_active_quests);
        LinearLayoutManager horizontalLayout = new LinearLayoutManager(
                getContext(), LinearLayoutManager.HORIZONTAL, false);
        rvActiveQuests.setLayoutManager(horizontalLayout);
        // Adapter injected by a future QuestManager / ViewModel
    }
}
