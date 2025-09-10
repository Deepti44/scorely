package com.example.studentperformanceanalyzer;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AnalyticsActivity extends AppCompatActivity {

    private TextView tvCompletedTasks, tvOngoingTasks;
    private BarChart barChartDaily;
    private LineChart lineChartProgress;
    private DatabaseReference entriesReference, tasksReference;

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
            String userId = currentUser.getUid();
            entriesReference = FirebaseDatabase.getInstance().getReference("entries").child(userId);
            tasksReference = FirebaseDatabase.getInstance().getReference("users").child(userId).child("tasks");
            loadAnalyticsData();
        }
    }

    private void loadAnalyticsData() {
        // Load entries for charts
        entriesReference.orderByChild("timestamp").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<AnalysisEntry> entries = new ArrayList<>();
                for (DataSnapshot entrySnapshot : snapshot.getChildren()) {
                    AnalysisEntry entry = entrySnapshot.getValue(AnalysisEntry.class);
                    if (entry != null) {
                        entries.add(entry);
                    }
                }
                setupBarChart(entries);
                setupLineChart(entries);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });

        // Load tasks for overview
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

    private void setupBarChart(List<AnalysisEntry> entries) {
        List<BarEntry> studyEntries = new ArrayList<>();
        List<BarEntry> screenEntries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());

        int startIndex = Math.max(0, entries.size() - 7); // Show last 7 days
        for (int i = startIndex; i < entries.size(); i++) {
            AnalysisEntry entry = entries.get(i);
            studyEntries.add(new BarEntry(i - startIndex, entry.studyTime));
            screenEntries.add(new BarEntry(i - startIndex, entry.screenTime));
            labels.add(dayFormat.format(new Date(entry.timestamp)));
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

        YAxis leftAxis = barChartDaily.getAxisLeft();
        leftAxis.setDrawGridLines(false);
        leftAxis.setDrawLabels(true);
        leftAxis.setDrawAxisLine(true);

        barChartDaily.getAxisRight().setEnabled(false);
        barChartDaily.getDescription().setEnabled(false);
        barChartDaily.invalidate();
    }

    private void setupLineChart(List<AnalysisEntry> entries) {
        List<Entry> lineEntries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());

        int startIndex = Math.max(0, entries.size() - 7); // Show last 7 days
        for (int i = startIndex; i < entries.size(); i++) {
            AnalysisEntry entry = entries.get(i);
            float progress = entry.studyTime - entry.screenTime;
            lineEntries.add(new Entry(i - startIndex, progress));
            labels.add(dayFormat.format(new Date(entry.timestamp)));
        }

        LineDataSet lineDataSet = new LineDataSet(lineEntries, "Performance Trend");
        lineDataSet.setColor(Color.parseColor("#FAD9B7"));
        lineDataSet.setCircleColor(Color.parseColor("#FAD9B7"));
        lineDataSet.setDrawValues(false);
        lineDataSet.setLineWidth(2.5f);
        lineDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER); // Makes the line smooth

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