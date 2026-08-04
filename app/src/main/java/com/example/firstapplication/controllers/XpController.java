package com.example.firstapplication.controllers;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Single source of truth for the player's XP balance and level.
 * Backed by SharedPreferences; notifies registered listeners on every change.
 */
public class XpController {

    private static final String PREFS_NAME = "questlife_xp_prefs";
    private static final String KEY_CURRENT_XP = "current_xp";

    public static final int XP_PER_LEVEL = 1000;

    private static volatile XpController instance;

    private final SharedPreferences prefs;
    private final List<OnXpChangeListener> listeners = new ArrayList<>();
    private int currentXp;

    public interface OnXpChangeListener {
        void onXpChanged(int currentXp, int level, int xpForNextLevel);
    }

    private XpController(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentXp = prefs.getInt(KEY_CURRENT_XP, 0);
    }

    public static XpController getInstance(Context context) {
        if (instance == null) {
            synchronized (XpController.class) {
                if (instance == null) {
                    instance = new XpController(context);
                }
            }
        }
        return instance;
    }

    public void addListener(OnXpChangeListener listener) {
        listeners.add(listener);
    }

    public void removeListener(OnXpChangeListener listener) {
        listeners.remove(listener);
    }

    public void addXp(int amount) {
        if (amount <= 0) {
            return;
        }
        currentXp += amount;
        persistAndNotify();
    }

    /**
     * Attempts to spend XP as currency. Returns false without changing state
     * if the balance is insufficient.
     */
    public boolean spendXp(int amount) {
        if (amount <= 0 || currentXp < amount) {
            return false;
        }
        currentXp -= amount;
        persistAndNotify();
        return true;
    }

    public int getCurrentXp() {
        return currentXp;
    }

    public int getLevel() {
        return (currentXp / XP_PER_LEVEL) + 1;
    }

    /** XP earned within the current level (0..XP_PER_LEVEL-1). */
    public int getXpInCurrentLevel() {
        return currentXp % XP_PER_LEVEL;
    }

    /** XP threshold required to complete a level. */
    public int getXpForNextLevel() {
        return XP_PER_LEVEL;
    }

    private void persistAndNotify() {
        prefs.edit().putInt(KEY_CURRENT_XP, currentXp).apply();
        notifyListeners();
    }

    private void notifyListeners() {
        int level = getLevel();
        int xpForNextLevel = getXpForNextLevel();
        for (OnXpChangeListener listener : new ArrayList<>(listeners)) {
            listener.onXpChanged(currentXp, level, xpForNextLevel);
        }
    }
}
