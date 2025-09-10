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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class CalendarDialogFragment extends BottomSheetDialogFragment {

    private CalendarView calendarView;
    private TextView monthYearText;
    private DatabaseReference databaseReference;
    private final List<EventDay> events = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.dialog_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            // Initialize all views from the layout
            calendarView = view.findViewById(R.id.dialogCalendarView);
            monthYearText = view.findViewById(R.id.calendar_month_year_text);
            ImageView prevButton = view.findViewById(R.id.calendar_prev_button);
            ImageView nextButton = view.findViewById(R.id.calendar_next_button);

            // This check is crucial. If any view is not found, it shows an error and prevents the crash.
            if (calendarView == null || monthYearText == null || prevButton == null || nextButton == null) {
                Toast.makeText(getContext(), "Error: A view ID in dialog_calendar.xml is incorrect.", Toast.LENGTH_LONG).show();
                dismiss();
                return;
            }

            updateMonthText();

            // Set click listeners for month navigation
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

            // Fetch data from Firebase
            String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
            databaseReference = FirebaseDatabase.getInstance().getReference("entries").child(userId);
            fetchEntriesAndSetEvents();

        } catch (Exception e) {
            // Catch any other unexpected error
            Toast.makeText(getContext(), "An unexpected error occurred: " + e.getMessage(), Toast.LENGTH_LONG).show();
            dismiss();
        }
    }

    private void fetchEntriesAndSetEvents() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                events.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    AnalysisEntry entry = dataSnapshot.getValue(AnalysisEntry.class);
                    if (entry != null) {
                        Calendar entryCalendar = Calendar.getInstance();
                        entryCalendar.setTimeInMillis(entry.getTimestamp());

                        int icon = (entry.getStudyTime() > entry.getScreenTime()) ? R.drawable.fire: R.drawable.event_dot;
                        events.add(new EventDay(entryCalendar, icon));
                    }
                }
                calendarView.setEvents(events);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors
            }
        });
    }

    private void updateMonthText() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        monthYearText.setText(sdf.format(calendarView.getCurrentPageDate().getTime()));
    }
}

