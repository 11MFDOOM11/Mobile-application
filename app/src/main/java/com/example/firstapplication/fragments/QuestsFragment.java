package com.example.firstapplication.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firstapplication.R;
import com.example.firstapplication.adapters.QuestAdapter;
import com.example.firstapplication.controllers.QuestController;
import com.example.firstapplication.models.Quest;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

public class QuestsFragment extends Fragment {

    private final QuestController questController = QuestController.getInstance();
    private QuestAdapter activeAdapter;
    private QuestAdapter completedAdapter;
    private QuestController.OnQuestsChangedListener questsChangedListener;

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

        activeAdapter = new QuestAdapter(false, quest -> {
            questController.completeQuest(requireContext(), quest);
            Snackbar.make(view, getString(R.string.quest_completed_toast, quest.getXpReward()),
                    Snackbar.LENGTH_SHORT).show();
        });
        completedAdapter = new QuestAdapter(false, null);

        rvActive.setAdapter(activeAdapter);
        rvCompleted.setAdapter(completedAdapter);

        refreshLists();

        questsChangedListener = this::refreshLists;
        questController.addListener(questsChangedListener);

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

        // FAB — opens quest creation dialog
        FloatingActionButton fab = view.findViewById(R.id.fab_new_quest);
        fab.setOnClickListener(v -> showNewQuestDialog());
    }

    private void refreshLists() {
        activeAdapter.setQuests(questController.getActiveQuests());
        completedAdapter.setQuests(questController.getCompletedQuests());
    }

    private void showNewQuestDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_new_quest, null, false);

        TextInputEditText etName = dialogView.findViewById(R.id.et_quest_name);
        TextInputEditText etDescription = dialogView.findViewById(R.id.et_quest_description);
        TextInputEditText etDays = dialogView.findViewById(R.id.et_quest_days);
        MaterialButtonToggleGroup toggleDifficulty = dialogView.findViewById(R.id.toggle_difficulty);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.quest_dialog_title)
                .setView(dialogView)
                .setPositiveButton(R.string.quest_dialog_create, (dialog, which) -> {
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                    if (TextUtils.isEmpty(name)) {
                        Snackbar.make(requireView(), R.string.quest_dialog_name_required,
                                Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    String description = etDescription.getText() != null
                            ? etDescription.getText().toString().trim() : "";
                    Quest.Difficulty difficulty = resolveDifficulty(toggleDifficulty.getCheckedButtonId());
                    long days = parseDays(etDays);

                    questController.createQuest(name, description, difficulty, days);
                })
                .setNegativeButton(R.string.quest_dialog_cancel, null)
                .show();
    }

    private Quest.Difficulty resolveDifficulty(int checkedButtonId) {
        if (checkedButtonId == R.id.btn_difficulty_medium) {
            return Quest.Difficulty.MEDIUM;
        } else if (checkedButtonId == R.id.btn_difficulty_hard) {
            return Quest.Difficulty.HARD;
        }
        return Quest.Difficulty.EASY;
    }

    private long parseDays(TextInputEditText etDays) {
        if (etDays.getText() == null || TextUtils.isEmpty(etDays.getText().toString())) {
            return 3;
        }
        try {
            long days = Long.parseLong(etDays.getText().toString().trim());
            return days > 0 ? days : 1;
        } catch (NumberFormatException e) {
            return 3;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (questsChangedListener != null) {
            questController.removeListener(questsChangedListener);
            questsChangedListener = null;
        }
    }
}
