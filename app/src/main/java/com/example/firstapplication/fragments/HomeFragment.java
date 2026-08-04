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
import com.example.firstapplication.adapters.QuestAdapter;
import com.example.firstapplication.controllers.QuestController;
import com.example.firstapplication.controllers.XpController;
import com.google.android.material.progressindicator.LinearProgressIndicator;

public class HomeFragment extends Fragment {

    private QuestController questController;
    private XpController xpController;
    private QuestAdapter questAdapter;

    private LinearProgressIndicator progressXp;
    private TextView tvLevelValue;
    private TextView tvXpValue;

    private XpController.OnXpChangeListener xpChangeListener;
    private QuestController.OnQuestsChangedListener questsChangedListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        xpController = XpController.getInstance(requireContext());
        questController = QuestController.getInstance();

        progressXp = view.findViewById(R.id.progress_xp);
        progressXp.setMax(xpController.getXpForNextLevel());

        tvLevelValue = view.findViewById(R.id.tv_level_value);
        tvXpValue = view.findViewById(R.id.tv_xp_value);

        // Streak counter — no streak source of truth yet
        TextView tvStreakValue = view.findViewById(R.id.tv_streak_value);
        tvStreakValue.setText("0");

        // Horizontal active-quests RecyclerView
        RecyclerView rvActiveQuests = view.findViewById(R.id.rv_active_quests);
        rvActiveQuests.setLayoutManager(new LinearLayoutManager(
                getContext(), LinearLayoutManager.HORIZONTAL, false));
        questAdapter = new QuestAdapter(true, null);
        rvActiveQuests.setAdapter(questAdapter);

        updateXpDisplay(xpController.getCurrentXp(), xpController.getLevel(), xpController.getXpForNextLevel());
        questAdapter.setQuests(questController.getActiveQuests());

        xpChangeListener = (currentXp, level, xpForNextLevel) ->
                updateXpDisplay(currentXp, level, xpForNextLevel);
        xpController.addListener(xpChangeListener);

        questsChangedListener = () -> questAdapter.setQuests(questController.getActiveQuests());
        questController.addListener(questsChangedListener);
    }

    private void updateXpDisplay(int currentXp, int level, int xpForNextLevel) {
        int xpInLevel = currentXp % xpForNextLevel;
        progressXp.setMax(xpForNextLevel);
        progressXp.setProgress(xpInLevel, true);
        tvLevelValue.setText(String.valueOf(level));
        tvXpValue.setText(getString(R.string.home_xp_value_format, xpInLevel, xpForNextLevel));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (xpChangeListener != null) {
            xpController.removeListener(xpChangeListener);
            xpChangeListener = null;
        }
        if (questsChangedListener != null) {
            questController.removeListener(questsChangedListener);
            questsChangedListener = null;
        }
    }
}
