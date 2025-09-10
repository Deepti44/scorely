package com.example.studentperformanceanalyzer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.applandeo.materialcalendarview.CalendarView;
import com.applandeo.materialcalendarview.EventDay;
import com.applandeo.materialcalendarview.exceptions.OutOfDateRangeException;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import org.apache.commons.lang3.time.DateUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class CalendarDialogFragment extends BottomSheetDialogFragment {

    private CalendarView calendarView;
    private TextView monthYearText, tvCurrentStreak, tvLongestStreak;
    private DatabaseReference databaseReference;
    private final List<EventDay> events = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            calendarView = view.findViewById(R.id.dialogCalendarView);
            monthYearText = view.findViewById(R.id.calendar_month_year_text);
            tvCurrentStreak = view.findViewById(R.id.tv_current_streak);
            tvLongestStreak = view.findViewById(R.id.tv_longest_streak);
            ImageView prevButton = view.findViewById(R.id.calendar_prev_button);
            ImageView nextButton = view.findViewById(R.id.calendar_next_button);

            if (calendarView == null || monthYearText == null || prevButton == null || nextButton == null) {
                Toast.makeText(getContext(), "Error: A view ID in dialog_calendar.xml is incorrect.", Toast.LENGTH_LONG).show();
                dismiss();
                return;
            }

            updateMonthText();

            prevButton.setOnClickListener(v -> {
                Calendar current = calendarView.getCurrentPageDate();
                current.add(Calendar.MONTH, -1);
                try {
                    calendarView.setDate(current);
                } catch (OutOfDateRangeException e) {
                    throw new RuntimeException(e);
                }
                updateMonthText();
            });

            nextButton.setOnClickListener(v -> {
                Calendar current = calendarView.getCurrentPageDate();
                current.add(Calendar.MONTH, 1);
                try {
                    calendarView.setDate(current);
                } catch (OutOfDateRangeException e) {
                    throw new RuntimeException(e);
                }
                updateMonthText();
            });

            String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
            databaseReference = FirebaseDatabase.getInstance().getReference("entries").child(userId);
            fetchEntriesAndSetEvents();

        } catch (Exception e) {
            Toast.makeText(getContext(), "An unexpected error occurred: " + e.getMessage(), Toast.LENGTH_LONG).show();
            dismiss();
        }
    }

    private void fetchEntriesAndSetEvents() {
        databaseReference.orderByChild("timestamp").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                events.clear();
                List<AnalysisEntry> entries = new ArrayList<>();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    AnalysisEntry entry = dataSnapshot.getValue(AnalysisEntry.class);
                    if (entry != null) {
                        entries.add(entry);
                        Calendar entryCalendar = Calendar.getInstance();
                        // FIX: Access public fields directly
                        entryCalendar.setTimeInMillis(entry.timestamp);

                        // FIX: Access public fields directly
                        int icon = (entry.studyTime > entry.screenTime) ? R.drawable.fire : R.drawable.event_dot;
                        events.add(new EventDay(entryCalendar, icon));
                    }
                }
                calendarView.setEvents(events);
                calculateStreaks(entries);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors
            }
        });
    }

    private void calculateStreaks(List<AnalysisEntry> entries) {
        if (entries.isEmpty()) {
            updateStreakText(0, 0);
            return;
        }

        // The list is already sorted by timestamp from the Firebase query
        int currentStreak = 0;
        int longestStreak = 0;
        Calendar previousDay = null;

        List<AnalysisEntry> productiveEntries = new ArrayList<>();
        for (AnalysisEntry entry : entries) {
            // FIX: Access public fields directly
            if (entry.studyTime > entry.screenTime) {
                productiveEntries.add(entry);
            }
        }

        if (productiveEntries.isEmpty()) {
            updateStreakText(0, 0);
            return;
        }

        for (AnalysisEntry entry : productiveEntries) {
            Calendar currentDay = Calendar.getInstance();
            // FIX: Access public fields directly
            currentDay.setTimeInMillis(entry.timestamp);

            if (previousDay != null) {
                long diff = currentDay.getTimeInMillis() - previousDay.getTimeInMillis();
                long days = TimeUnit.MILLISECONDS.toDays(diff);
                if (days == 1) {
                    currentStreak++;
                } else {
                    currentStreak = 1;
                }
            } else {
                currentStreak = 1;
            }

            if (currentStreak > longestStreak) {
                longestStreak = currentStreak;
            }
            previousDay = (Calendar) currentDay.clone();
        }

        // Check if the last productive day was today or yesterday for the current streak
        AnalysisEntry lastProductiveDay = productiveEntries.get(productiveEntries.size() - 1);
        Calendar lastDayCal = Calendar.getInstance();
        // FIX: Access public fields directly
        lastDayCal.setTimeInMillis(lastProductiveDay.timestamp);

        if (!DateUtils.isSameDay(lastDayCal, Calendar.getInstance()) && !isYesterday(lastDayCal)) {
            currentStreak = 0;
        }

        updateStreakText(currentStreak, longestStreak);
    }

    private boolean isYesterday(Calendar cal) {
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        return DateUtils.isSameDay(cal, yesterday);
    }

    private void updateStreakText(int current, int longest) {
        tvCurrentStreak.setText("Current Streak: " + current + " days");
        tvLongestStreak.setText("Longest Streak: " + longest + " days");
    }

    private void updateMonthText() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        monthYearText.setText(sdf.format(calendarView.getCurrentPageDate().getTime()));
    }
}