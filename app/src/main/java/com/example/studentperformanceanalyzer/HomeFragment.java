package com.example.studentperformanceanalyzer;

import android.content.Intent;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.apache.commons.lang3.time.DateUtils; // You may need to add this dependency

import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

public class HomeFragment extends Fragment {

    private TextView tvGreeting, tvStudySummary, tvScreenTimeSummary, tvSleepSummary;
    private DatabaseReference databaseReference;
    private FirebaseUser currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        tvGreeting = view.findViewById(R.id.tv_greeting);
        tvStudySummary = view.findViewById(R.id.tv_study_summary);
        tvScreenTimeSummary = view.findViewById(R.id.tv_screen_time_summary);
        tvSleepSummary = view.findViewById(R.id.tv_sleep_summary);
        Button btnAddEntry = view.findViewById(R.id.btn_add_entry);
        Button btnViewHistory = view.findViewById(R.id.btn_view_history);
        Button btnFocusTimer = view.findViewById(R.id.btn_focus_timer);
        ImageButton btnStreak = view.findViewById(R.id.btn_streak_calendar);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            databaseReference = FirebaseDatabase.getInstance().getReference("entries").child(currentUser.getUid());
        }

        setGreetingMessage();

        // Set click listeners
        btnAddEntry.setOnClickListener(v -> startActivity(new Intent(getActivity(), AnalyzerActivity.class)));
        btnViewHistory.setOnClickListener(v -> startActivity(new Intent(getActivity(), HistoryActivity.class)));
        btnFocusTimer.setOnClickListener(v -> startActivity(new Intent(getActivity(), FocusTimerActivity.class)));
        btnStreak.setOnClickListener(v -> showCalendarDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the summary every time the user returns to this screen
        updateTodaySummary();
    }

    private void updateTodaySummary() {
        if (databaseReference == null) return;

        // Query the last entry to see if it's from today
        databaseReference.orderByChild("timestamp").limitToLast(1).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                        AnalysisEntry lastEntry = childSnapshot.getValue(AnalysisEntry.class);
                        if (lastEntry != null) {
                            // Check if the last entry's date is today
                            if (DateUtils.isSameDay(new Date(lastEntry.getTimestamp()), new Date())) {
                                tvStudySummary.setText(lastEntry.getStudyTime() + " hrs");
                                tvScreenTimeSummary.setText(lastEntry.getScreenTime() + " hrs");
                                tvSleepSummary.setText(lastEntry.getSleepTime() + " hrs");
                            } else {
                                resetSummary();
                            }
                        }
                    }
                } else {
                    resetSummary();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load summary.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resetSummary() {
        tvStudySummary.setText("-- hrs");
        tvScreenTimeSummary.setText("-- hrs");
        tvSleepSummary.setText("-- hrs");
    }

    private void showCalendarDialog() {
        CalendarDialogFragment dialog = new CalendarDialogFragment();
        dialog.show(getParentFragmentManager(), "CalendarDialog");
    }

    private void setGreetingMessage() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        String greeting;

        if (hour >= 5 && hour < 12) {
            greeting = "Good Morning,";
        } else if (hour >= 12 && hour < 17) {
            greeting = "Good Afternoon,";
        } else if (hour >= 17 && hour < 21) {
            greeting = "Good Evening,";
        } else {
            greeting = "Good Night,";
        }

        if (currentUser != null && currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
            tvGreeting.setText(greeting + " " + currentUser.getDisplayName() + "!");
        } else {
            tvGreeting.setText(greeting + " User!");
        }
    }
}
