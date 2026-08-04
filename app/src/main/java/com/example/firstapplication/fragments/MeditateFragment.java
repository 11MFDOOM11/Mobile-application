package com.example.firstapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.firstapplication.R;
import com.example.firstapplication.controllers.MeditateController;
import com.example.firstapplication.controllers.XpController;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.slider.Slider;

public class MeditateFragment extends Fragment {

    private static final int XP_PER_MINUTE = MeditateController.XP_PER_MINUTE;

    private final MeditateController meditateController = new MeditateController();
    private XpController xpController;

    private CircularProgressIndicator progressTimer;
    private TextView tvTimerDisplay;
    private TextView tvXpPreview;
    private TextView tvDurationLabel;
    private Slider sliderDuration;
    private MaterialButton btnStartCancel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_meditate, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        xpController = XpController.getInstance(requireContext());

        progressTimer = view.findViewById(R.id.progress_timer);
        tvTimerDisplay = view.findViewById(R.id.tv_timer_display);
        tvXpPreview = view.findViewById(R.id.tv_xp_preview);
        tvDurationLabel = view.findViewById(R.id.tv_duration_label);
        sliderDuration = view.findViewById(R.id.slider_duration);
        btnStartCancel = view.findViewById(R.id.btn_start_cancel);

        // Set initial state for default duration (5 min)
        int initialMinutes = (int) sliderDuration.getValue();
        updateTimerDisplay(initialMinutes, 0);
        updateXpPreview(initialMinutes);
        updateDurationLabel(initialMinutes);
        progressTimer.setProgress(100, false);

        // Update displays when slider moves
        sliderDuration.addOnChangeListener((slider, value, fromUser) -> {
            int minutes = (int) value;
            updateTimerDisplay(minutes, 0);
            updateXpPreview(minutes);
            updateDurationLabel(minutes);
        });

        // Start / Cancel toggle
        btnStartCancel.setOnClickListener(v -> {
            if (meditateController.isRunning()) {
                cancelSession();
            } else {
                startSession((int) sliderDuration.getValue());
            }
        });
    }

    private void startSession(int minutes) {
        btnStartCancel.setText(R.string.meditate_cancel);
        sliderDuration.setEnabled(false);

        meditateController.start(minutes, new MeditateController.OnSessionListener() {
            @Override
            public void onTick(int secondsRemaining, int totalSeconds) {
                int elapsedMinutes = secondsRemaining / 60;
                int elapsedSeconds = secondsRemaining % 60;
                tvTimerDisplay.setText(String.format("%02d:%02d", elapsedMinutes, elapsedSeconds));
                int progress = totalSeconds == 0 ? 0 : (int) (secondsRemaining * 100L / totalSeconds);
                progressTimer.setProgress(progress, true);
            }

            @Override
            public void onFinish(int minutes) {
                xpController.addXp(minutes * XP_PER_MINUTE);
                resetSessionUi();
            }
        });
    }

    private void cancelSession() {
        meditateController.cancel();
        resetSessionUi();
    }

    private void resetSessionUi() {
        btnStartCancel.setText(R.string.meditate_start);
        sliderDuration.setEnabled(true);
        progressTimer.setProgress(100, true);
        int minutes = (int) sliderDuration.getValue();
        updateTimerDisplay(minutes, 0);
    }

    private void updateTimerDisplay(int minutes, int seconds) {
        tvTimerDisplay.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void updateXpPreview(int minutes) {
        tvXpPreview.setText(getString(R.string.meditate_xp_preview, minutes * XP_PER_MINUTE));
    }

    private void updateDurationLabel(int minutes) {
        tvDurationLabel.setText(getString(R.string.meditate_duration_label, minutes));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        meditateController.cancel();
    }
}
