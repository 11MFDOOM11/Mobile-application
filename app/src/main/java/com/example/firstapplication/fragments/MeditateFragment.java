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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.slider.Slider;

public class MeditateFragment extends Fragment {

    private static final int XP_PER_MINUTE = 10;
    private boolean isSessionRunning = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_meditate, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        CircularProgressIndicator progressTimer = view.findViewById(R.id.progress_timer);
        TextView tvTimerDisplay = view.findViewById(R.id.tv_timer_display);
        TextView tvXpPreview = view.findViewById(R.id.tv_xp_preview);
        TextView tvDurationLabel = view.findViewById(R.id.tv_duration_label);
        Slider sliderDuration = view.findViewById(R.id.slider_duration);
        MaterialButton btnStartCancel = view.findViewById(R.id.btn_start_cancel);

        // Set initial state for default duration (5 min)
        int initialMinutes = (int) sliderDuration.getValue();
        updateTimerDisplay(tvTimerDisplay, initialMinutes);
        updateXpPreview(tvXpPreview, initialMinutes);
        updateDurationLabel(tvDurationLabel, initialMinutes);
        progressTimer.setProgress(100, false);

        // Update displays when slider moves
        sliderDuration.addOnChangeListener((slider, value, fromUser) -> {
            int minutes = (int) value;
            updateTimerDisplay(tvTimerDisplay, minutes);
            updateXpPreview(tvXpPreview, minutes);
            updateDurationLabel(tvDurationLabel, minutes);
        });

        // Start / Cancel toggle
        btnStartCancel.setOnClickListener(v -> {
            isSessionRunning = !isSessionRunning;
            if (isSessionRunning) {
                btnStartCancel.setText(R.string.meditate_cancel);
                sliderDuration.setEnabled(false);
            } else {
                btnStartCancel.setText(R.string.meditate_start);
                sliderDuration.setEnabled(true);
                progressTimer.setProgress(100, true);
                updateTimerDisplay(tvTimerDisplay, (int) sliderDuration.getValue());
            }
        });
    }

    private void updateTimerDisplay(TextView tv, int minutes) {
        tv.setText(String.format("%02d:00", minutes));
    }

    private void updateXpPreview(TextView tv, int minutes) {
        tv.setText(getString(R.string.meditate_xp_preview, minutes * XP_PER_MINUTE));
    }

    private void updateDurationLabel(TextView tv, int minutes) {
        tv.setText(getString(R.string.meditate_duration_label, minutes));
    }
}
