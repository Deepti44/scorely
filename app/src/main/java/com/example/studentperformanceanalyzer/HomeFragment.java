package com.example.studentperformanceanalyzer;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.applandeo.materialcalendarview.CalendarView;
import com.applandeo.materialcalendarview.EventDay;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class HomeFragment extends Fragment {

    private TextView tvStudy, tvScreenTime, tvSleep, tvExercise, tvHobby, tvRelaxation, tvGreeting;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        dbHelper = new DatabaseHelper(requireContext());
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        loadSummaryData();
        setDynamicGreeting();
    }

    private void initializeViews(View view) {
        tvStudy = view.findViewById(R.id.tv_study_summary);
        tvScreenTime = view.findViewById(R.id.tv_screen_time_summary);
        tvSleep = view.findViewById(R.id.tv_sleep_summary);
        tvExercise = view.findViewById(R.id.tv_exercise_summary);
        tvHobby = view.findViewById(R.id.tv_hobby_summary);
        tvRelaxation = view.findViewById(R.id.tv_relaxation_summary);
        tvGreeting = view.findViewById(R.id.tv_greeting);

        Button btnAddEntry = view.findViewById(R.id.btn_add_entry);
        Button btnViewHistory = view.findViewById(R.id.btn_view_history);
        ImageButton btnStreak = view.findViewById(R.id.btn_streak_calendar);
        Button btnFocusTimer = view.findViewById(R.id.btn_focus_timer);

        btnAddEntry.setOnClickListener(v -> startActivity(new Intent(getActivity(), AnalyzerActivity.class)));
        btnViewHistory.setOnClickListener(v -> startActivity(new Intent(getActivity(), HistoryActivity.class)));
        btnStreak.setOnClickListener(v -> showStreakDialog());
        btnFocusTimer.setOnClickListener(v -> startActivity(new Intent(getActivity(), FocusTimerActivity.class)));
    }

    private void setDynamicGreeting() {
        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(Calendar.HOUR_OF_DAY);
        String greeting;

        if (timeOfDay < 12) {
            greeting = "Good Morning, Deepti!";
        } else if (timeOfDay < 16) {
            greeting = "Good Afternoon, Deepti!";
        } else if (timeOfDay < 21) {
            greeting = "Good Evening, Deepti!";
        } else {
            greeting = "Good Night, Deepti!";
        }
        tvGreeting.setText(greeting);
    }

    private void showStreakDialog() {
        final Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_streak_calendar);

        TextView tvCurrentStreak = dialog.findViewById(R.id.tv_dialog_current_streak);
        TextView tvLongestStreak = dialog.findViewById(R.id.tv_dialog_longest_streak);
        CalendarView calendarView = dialog.findViewById(R.id.dialog_calendar_view);

        List<String> dateStrings = dbHelper.getAllEntryDates();
        DateTimeFormatter formatter;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        } else {
            formatter = null;
        }
        Set<LocalDate> entryDates = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            entryDates = dateStrings.stream()
                    .map(dateStr -> LocalDate.parse(dateStr, formatter))
                    .collect(Collectors.toSet());
        }

        calculateAndSetStreaks(entryDates, tvCurrentStreak, tvLongestStreak);

        List<EventDay> events = new ArrayList<>();
        for (LocalDate date : entryDates) {
            Calendar cal = Calendar.getInstance();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                cal.setTime(Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            }
            events.add(new EventDay(cal, R.drawable.fire));
        }
        calendarView.setEvents(events);

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
    }

    private void calculateAndSetStreaks(Set<LocalDate> entryDates, TextView tvCurrent, TextView tvLongest) {
        if (entryDates.isEmpty()) {
            tvCurrent.setText("0");
            tvLongest.setText("0");
            return;
        }

        List<LocalDate> sortedDates = new ArrayList<>(entryDates);
        Collections.sort(sortedDates);

        int longestStreak = 0;
        int currentStreak = 0;

        if (!sortedDates.isEmpty()) {
            longestStreak = 1;
            currentStreak = 1;
            for (int i = 1; i < sortedDates.size(); i++) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    if (sortedDates.get(i).equals(sortedDates.get(i - 1).plusDays(1))) {
                        currentStreak++;
                    } else {
                        currentStreak = 1;
                    }
                }
                if (currentStreak > longestStreak) {
                    longestStreak = currentStreak;
                }
            }
        }

        int finalCurrentStreak = 0;
        LocalDate today = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            today = LocalDate.now();
        }
        LocalDate yesterday = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            yesterday = today.minusDays(1);
        }

        if (entryDates.contains(today) || entryDates.contains(yesterday)) {
            LocalDate dateToCheck = entryDates.contains(today) ? today : yesterday;
            finalCurrentStreak = 1;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                while (entryDates.contains(dateToCheck.minusDays(1))) {
                    finalCurrentStreak++;
                    dateToCheck = dateToCheck.minusDays(1);
                }
            }
        }

        tvCurrent.setText(String.valueOf(finalCurrentStreak));
        tvLongest.setText(String.valueOf(longestStreak));
    }


    @Override
    public void onResume() {
        super.onResume();
        loadSummaryData();
    }

    private void loadSummaryData() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("DailySummary", Context.MODE_PRIVATE);
        String savedDate = prefs.getString("date", null);
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (savedDate != null && savedDate.equals(currentDate)) {
            tvStudy.setText(String.format(Locale.US, "%.1f hrs", prefs.getFloat("study", 0f)));
            tvScreenTime.setText(String.format(Locale.US, "%.1f hrs", prefs.getFloat("screenTime", 0f)));
            tvSleep.setText(String.format(Locale.US, "%.1f hrs", prefs.getFloat("sleep", 0f)));
            tvExercise.setText(String.format(Locale.US, "%.0f mins", prefs.getFloat("exercise", 0f)));
            tvHobby.setText(String.format(Locale.US, "%.0f mins", prefs.getFloat("hobby", 0f)));
            tvRelaxation.setText(String.format(Locale.US, "%.0f mins", prefs.getFloat("relaxation", 0f)));
        } else {
            tvStudy.setText("--");
            tvScreenTime.setText("--");
            tvSleep.setText("--");
            tvExercise.setText("--");
            tvHobby.setText("--");
            tvRelaxation.setText("--");
        }
    }
}

