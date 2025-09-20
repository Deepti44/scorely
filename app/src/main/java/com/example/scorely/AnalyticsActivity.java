package com.example.studentperformanceanalyzer;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.Scorely.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AnalyticsActivity extends AppCompatActivity {

    private TextView tvCompletedTasks, tvOngoingTasks;
    private BarChart barChartDaily;
    private LineChart lineChartProgress;
    private DatabaseReference tasksReference;
    private DatabaseHelper dbHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvCompletedTasks = findViewById(R.id.tv_completed_tasks);
        tvOngoingTasks = findViewById(R.id.tv_ongoing_tasks);
        barChartDaily = findViewById(R.id.barChartDaily);
        lineChartProgress = findViewById(R.id.lineChartProgress);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
            // Initialize DatabaseHelper with the user's ID
            dbHelper = new DatabaseHelper(this, currentUserId);
            tasksReference = FirebaseDatabase.getInstance().getReference("users").child(currentUserId).child("tasks");
            loadAnalyticsData();
        } else {
            Toast.makeText(this, "You must be logged in to view analytics.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadAnalyticsData() {
        // Load entries for charts from the local SQLite database
        List<com.example.studentperformanceanalyzer.Entry> entries = dbHelper.getAllEntries();
        // The list from db is already sorted by date descending, so we reverse it for chronological order
        Collections.reverse(entries);
        setupBarChart(entries);
        setupLineChart(entries);

        // Load tasks for overview from Firebase
        tasksReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int completed = 0;
                int ongoing = 0;
                for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                    Task task = taskSnapshot.getValue(Task.class);
                    if (task != null) {
                        if (task.isCompleted) {
                            completed++;
                        } else {
                            ongoing++;
                        }
                    }
                }
                tvCompletedTasks.setText(String.valueOf(completed));
                tvOngoingTasks.setText(String.valueOf(ongoing));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    private void setupBarChart(List<com.example.studentperformanceanalyzer.Entry> entries) {
        List<BarEntry> studyEntries = new ArrayList<>();
        List<BarEntry> screenEntries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Show last 7 days
        int startIndex = Math.max(0, entries.size() - 7);
        for (int i = startIndex; i < entries.size(); i++) {
            com.example.studentperformanceanalyzer.Entry entry = entries.get(i);
            studyEntries.add(new BarEntry(i - startIndex, entry.getStudyHours()));
            screenEntries.add(new BarEntry(i - startIndex, entry.getScreenTimeHours()));
            try {
                Date date = dbDateFormat.parse(entry.getDate());
                labels.add(dayFormat.format(date));
            } catch (ParseException e) {
                e.printStackTrace();
                labels.add(""); // Add empty label on error
            }
        }

        BarDataSet studyDataSet = new BarDataSet(studyEntries, "Study Time");
        studyDataSet.setColor(Color.parseColor("#D7BFD7"));
        BarDataSet screenDataSet = new BarDataSet(screenEntries, "Screen Time");
        screenDataSet.setColor(Color.parseColor("#FAD9B7"));

        BarData barData = new BarData(studyDataSet, screenDataSet);
        barChartDaily.setData(barData);

        // Bar chart styling
        float groupSpace = 0.4f;
        float barSpace = 0.05f;
        float barWidth = 0.25f;
        barData.setBarWidth(barWidth);
        // groupBars requires a starting x-value, which is 0
        barChartDaily.groupBars(0, groupSpace, barSpace);

        // Customize Legend
        Legend barLegend = barChartDaily.getLegend();
        barLegend.setEnabled(true);
        barLegend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        barLegend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        barLegend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        barLegend.setDrawInside(false);

        // Customize Axes and Grid
        XAxis xAxis = barChartDaily.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setCenterAxisLabels(true);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(true);
        // Set the axis minimum to 0 to ensure the first label is visible
        xAxis.setAxisMinimum(0);


        YAxis leftAxis = barChartDaily.getAxisLeft();
        leftAxis.setDrawGridLines(false);
        leftAxis.setDrawLabels(true);
        leftAxis.setDrawAxisLine(true);
        leftAxis.setAxisMinimum(0f); // Start y-axis at 0

        barChartDaily.getAxisRight().setEnabled(false);
        barChartDaily.getDescription().setEnabled(false);
        barChartDaily.invalidate();
    }

    private void setupLineChart(List<com.example.studentperformanceanalyzer.Entry> entries) {
        List<Entry> lineEntries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Show last 7 days
        int startIndex = Math.max(0, entries.size() - 7);
        for (int i = startIndex; i < entries.size(); i++) {
            com.example.studentperformanceanalyzer.Entry entry = entries.get(i);
            float progress = entry.getStudyHours() - entry.getScreenTimeHours();
            lineEntries.add(new Entry(i - startIndex, progress));
            try {
                Date date = dbDateFormat.parse(entry.getDate());
                labels.add(dayFormat.format(date));
            } catch (ParseException e) {
                e.printStackTrace();
                labels.add("");
            }
        }

        LineDataSet lineDataSet = new LineDataSet(lineEntries, "Performance Trend");
        lineDataSet.setColor(Color.parseColor("#FAD9B7"));
        lineDataSet.setCircleColor(Color.parseColor("#FAD9B7"));
        lineDataSet.setDrawValues(false);
        lineDataSet.setLineWidth(2.5f);
        lineDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(lineDataSet);
        lineChartProgress.setData(lineData);

        // Line chart styling
        lineChartProgress.getDescription().setEnabled(false);
        lineChartProgress.getLegend().setEnabled(true);

        XAxis xAxis = lineChartProgress.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(true);
        xAxis.setGranularity(1f);

        YAxis leftAxis = lineChartProgress.getAxisLeft();
        leftAxis.setDrawGridLines(false);
        leftAxis.setDrawAxisLine(true);

        lineChartProgress.getAxisRight().setEnabled(false);
        lineChartProgress.invalidate();
    }
}