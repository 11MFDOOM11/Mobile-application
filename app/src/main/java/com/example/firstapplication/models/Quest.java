package com.example.firstapplication.models;

/**
 * POJO representing a single quest.
 */
public class Quest {

    public enum Difficulty {
        EASY, MEDIUM, HARD;

        /** Default XP reward tied to a difficulty tier. */
        public int getDefaultXpReward() {
            switch (this) {
                case MEDIUM:
                    return 100;
                case HARD:
                    return 200;
                case EASY:
                default:
                    return 50;
            }
        }
    }

    private final int id;
    private final String name;
    private final String description;
    private final Difficulty difficulty;
    private final int xpReward;
    private final long deadlineMillis;
    private boolean completed;

    public Quest(int id, String name, String description, Difficulty difficulty,
                 int xpReward, long deadlineMillis) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.xpReward = xpReward;
        this.deadlineMillis = deadlineMillis;
        this.completed = false;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getXpReward() {
        return xpReward;
    }

    public long getDeadlineMillis() {
        return deadlineMillis;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
