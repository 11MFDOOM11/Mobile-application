package com.example.firstapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.example.firstapplication.R;
import com.example.firstapplication.controllers.QuestController;
import com.example.firstapplication.controllers.XpController;

public class ProfileFragment extends Fragment {

    private XpController xpController;
    private QuestController questController;

    private TextView tvStatLevel;
    private TextView tvStatXp;
    private TextView tvStatQuests;

    private XpController.OnXpChangeListener xpChangeListener;
    private QuestController.OnQuestsChangedListener questsChangedListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        xpController = XpController.getInstance(requireContext());
        questController = QuestController.getInstance();

        tvStatLevel = view.findViewById(R.id.tv_stat_level);
        tvStatXp = view.findViewById(R.id.tv_stat_xp);
        tvStatQuests = view.findViewById(R.id.tv_stat_quests);

        refreshStats();

        xpChangeListener = (currentXp, level, xpForNextLevel) -> refreshStats();
        xpController.addListener(xpChangeListener);

        questsChangedListener = this::refreshStats;
        questController.addListener(questsChangedListener);

        // Notification toggles — state saved via SharedPreferences in future sprint
        SwitchCompat switchDailyReminder = view.findViewById(R.id.switch_daily_reminder);
        SwitchCompat switchStreakAlert = view.findViewById(R.id.switch_streak_alert);
        SwitchCompat switchXpUpdates = view.findViewById(R.id.switch_xp_updates);

        switchDailyReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: update notification channel preference
        });

        switchStreakAlert.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: update notification channel preference
        });

        switchXpUpdates.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: update notification channel preference
        });
    }

    private void refreshStats() {
        tvStatLevel.setText(String.valueOf(xpController.getLevel()));
        tvStatXp.setText(String.valueOf(xpController.getCurrentXp()));
        tvStatQuests.setText(String.valueOf(questController.getCompletedCount()));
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
