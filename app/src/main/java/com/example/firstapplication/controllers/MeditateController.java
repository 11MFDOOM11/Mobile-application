package com.example.firstapplication.controllers;

import android.os.CountDownTimer;

/**
 * Drives a single meditation countdown session and reports ticks/completion.
 * XP granting is left to the caller (via OnSessionListener.onFinish) so this
 * class stays independent of any particular XpController instance.
 */
public class MeditateController {

    public static final int XP_PER_MINUTE = 10;
    private static final long TICK_INTERVAL_MS = 1000L;

    public interface OnSessionListener {
        void onTick(int secondsRemaining, int totalSeconds);
        void onFinish(int minutes);
    }

    private CountDownTimer countDownTimer;
    private boolean running = false;

    public boolean isRunning() {
        return running;
    }

    public void start(int minutes, OnSessionListener listener) {
        if (running) {
            return;
        }
        int totalSeconds = minutes * 60;
        running = true;
        countDownTimer = new CountDownTimer(totalSeconds * 1000L, TICK_INTERVAL_MS) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsRemaining = (int) Math.ceil(millisUntilFinished / 1000.0);
                listener.onTick(secondsRemaining, totalSeconds);
            }

            @Override
            public void onFinish() {
                running = false;
                listener.onTick(0, totalSeconds);
                listener.onFinish(minutes);
            }
        };
        countDownTimer.start();
    }

    public void cancel() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        running = false;
    }
}
