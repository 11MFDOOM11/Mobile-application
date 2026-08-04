package com.example.firstapplication.controllers;

import android.content.Context;

import com.example.firstapplication.models.Quest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * In-memory CRUD store for quests. Completing a quest grants XP via XpController.
 */
public class QuestController {

    private static volatile QuestController instance;

    private final List<Quest> quests = new ArrayList<>();
    private final List<OnQuestsChangedListener> listeners = new ArrayList<>();
    private int nextId = 1;

    public interface OnQuestsChangedListener {
        void onQuestsChanged();
    }

    private QuestController() {
        seedDefaultQuests();
    }

    public static QuestController getInstance() {
        if (instance == null) {
            synchronized (QuestController.class) {
                if (instance == null) {
                    instance = new QuestController();
                }
            }
        }
        return instance;
    }

    private void seedDefaultQuests() {
        long now = System.currentTimeMillis();
        quests.add(new Quest(nextId++, "Drink 8 glasses of water", "Stay hydrated throughout the day",
                Quest.Difficulty.EASY, Quest.Difficulty.EASY.getDefaultXpReward(),
                now + TimeUnit.DAYS.toMillis(1)));
        quests.add(new Quest(nextId++, "30-minute workout", "Get your body moving",
                Quest.Difficulty.MEDIUM, Quest.Difficulty.MEDIUM.getDefaultXpReward(),
                now + TimeUnit.DAYS.toMillis(2)));
        quests.add(new Quest(nextId++, "Finish weekly report", "Wrap up outstanding work items",
                Quest.Difficulty.HARD, Quest.Difficulty.HARD.getDefaultXpReward(),
                now + TimeUnit.DAYS.toMillis(5)));
    }

    public void addListener(OnQuestsChangedListener listener) {
        listeners.add(listener);
    }

    public void removeListener(OnQuestsChangedListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (OnQuestsChangedListener listener : new ArrayList<>(listeners)) {
            listener.onQuestsChanged();
        }
    }

    public Quest createQuest(String name, String description, Quest.Difficulty difficulty, long deadlineDays) {
        long deadlineMillis = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(deadlineDays);
        Quest quest = new Quest(nextId++, name, description, difficulty,
                difficulty.getDefaultXpReward(), deadlineMillis);
        quests.add(0, quest);
        notifyListeners();
        return quest;
    }

    public void completeQuest(Context context, Quest quest) {
        if (quest.isCompleted()) {
            return;
        }
        quest.setCompleted(true);
        XpController.getInstance(context).addXp(quest.getXpReward());
        notifyListeners();
    }

    public List<Quest> getActiveQuests() {
        List<Quest> active = new ArrayList<>();
        for (Quest quest : quests) {
            if (!quest.isCompleted()) {
                active.add(quest);
            }
        }
        return active;
    }

    public List<Quest> getCompletedQuests() {
        List<Quest> completed = new ArrayList<>();
        for (Quest quest : quests) {
            if (quest.isCompleted()) {
                completed.add(quest);
            }
        }
        return completed;
    }

    public int getCompletedCount() {
        return getCompletedQuests().size();
    }
}
