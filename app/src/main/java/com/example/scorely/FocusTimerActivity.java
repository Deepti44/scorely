package com.example.studentperformanceanalyzer;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import java.util.Locale;

public class FocusTimerActivity extends AppCompatActivity {

    private static final long START_TIME_IN_MILLIS = 25 * 60000; // 25 minutes

    private TextView tvTimer;
    private Button btnStart, btnPause, btnReset;

    private CountDownTimer countDownTimer;
    private boolean isTimerRunning;
    private long timeLeftInMillis = START_TIME_IN_MILLIS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus_timer);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvTimer = findViewById(R.id.tv_timer);
        btnStart = findViewById(R.id.btn_start);
        btnPause = findViewById(R.id.btn_pause);
        btnReset = findViewById(R.id.btn_reset);

        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnReset.setOnClickListener(v -> resetTimer());

        updateCountDownText();
        updateButtons();
    }

    private void startTimer() {
        if (isTimerRunning) return;

        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                updateButtons();
                Toast.makeText(FocusTimerActivity.this, "Session Finished!", Toast.LENGTH_SHORT).show();
            }
        }.start();

        isTimerRunning = true;
        updateButtons();
    }

    private void pauseTimer() {
        if (!isTimerRunning) return;
        countDownTimer.cancel();
        isTimerRunning = false;
        updateButtons();
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        timeLeftInMillis = START_TIME_IN_MILLIS;
        updateCountDownText();
        updateButtons();
    }

    private void updateCountDownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeLeftFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeLeftFormatted);
    }

    private void updateButtons() {
        // This method updates the visual state of the buttons
        if (isTimerRunning) {
            // Timer is running: Pause is active
            btnStart.setBackgroundResource(android.R.color.transparent);
            btnStart.setTextColor(ContextCompat.getColor(this, R.color.secondary_text));

            btnPause.setBackgroundResource(R.drawable.button_segment_selected);
            btnPause.setTextColor(Color.WHITE);
        } else {
            // Timer is paused or stopped: Start/Resume is active
            btnStart.setBackgroundResource(R.drawable.button_segment_selected);
            btnStart.setTextColor(Color.WHITE);

            btnPause.setBackgroundResource(android.R.color.transparent);
            btnPause.setTextColor(ContextCompat.getColor(this, R.color.secondary_text));
        }
    }
}