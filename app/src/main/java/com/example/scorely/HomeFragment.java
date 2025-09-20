package com.example.studentperformanceanalyzer;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView tvStudy, tvScreenTime, tvSleep, tvExercise, tvHobby, tvRelaxation, tvGreeting;
    private DatabaseHelper dbHelper;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
            dbHelper = new DatabaseHelper(requireContext(), currentUserId);
        } else {
            // This case should ideally not happen if the user is on the dashboard,
            // but it's good practice to handle it.
            Toast.makeText(getContext(), "User not logged in!", Toast.LENGTH_SHORT).show();
            // Optionally, redirect to login
            startActivity(new Intent(getActivity(), LoginActivity.class));
            getActivity().finish();
        }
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


        btnAddEntry.setOnClickListener(v -> startActivity(new Intent(getActivity(), AnalyzerActivity.class)));
        btnViewHistory.setOnClickListener(v -> startActivity(new Intent(getActivity(), HistoryActivity.class)));

        btnStreak.setOnClickListener(v -> {
            CalendarDialogFragment dialogFragment = new CalendarDialogFragment();
            dialogFragment.show(getParentFragmentManager(), "CalendarDialog");
        });


    }

    private void setDynamicGreeting() {
        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(Calendar.HOUR_OF_DAY);
        String greeting;

        if (timeOfDay < 12) {
            greeting = "Good Morning, User!";
        } else if (timeOfDay < 16) {
            greeting = "Good Afternoon, User!";
        } else if (timeOfDay < 21) {
            greeting = "Good Evening, User!";
        } else {
            greeting = "Good Night, User!";
        }
        // You can fetch the user's name from Firebase and display it here
        tvGreeting.setText(greeting);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSummaryData();
    }

    private void loadSummaryData() {
        if (currentUserId == null) return; // Don't load if user is not logged in

        SharedPreferences prefs = requireActivity().getSharedPreferences("DailySummary_" + currentUserId, Context.MODE_PRIVATE);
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