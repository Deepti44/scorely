package com.example.studentperformanceanalyzer;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Objects;

public class HistoryDetailActivity extends AppCompatActivity {

    private TextView tvDate, tvPerformanceResult;
    private BarChart barChart;
    private LinearLayout layoutSuggestions;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvDate = findViewById(R.id.tv_detail_date);
        tvPerformanceResult = findViewById(R.id.tv_detail_performance_result);
        barChart = findViewById(R.id.bar_chart_detail);
        layoutSuggestions = findViewById(R.id.layout_detail_suggestions);

        String entryKey = getIntent().getStringExtra("ENTRY_KEY");
        String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("entries").child(userId).child(entryKey);

        fetchEntryDetails();
    }

    private void fetchEntryDetails() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                AnalysisEntry entry = snapshot.getValue(AnalysisEntry.class);
                if (entry != null) {
                    populateUI(entry);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HistoryDetailActivity.this, "Failed to load entry details.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void populateUI(AnalysisEntry entry) {
        tvDate.setText(entry.getFormattedDate());

        // FIX: Access public fields directly
        boolean isGoodPerformance = entry.studyTime > entry.screenTime;

        if (isGoodPerformance) {
            tvPerformanceResult.setText("Good");
            tvPerformanceResult.setTextColor(ContextCompat.getColor(this, R.color.prediction_good));
        } else {
            tvPerformanceResult.setText("Poor");
            tvPerformanceResult.setTextColor(ContextCompat.getColor(this, R.color.prediction_poor));
        }

        updateSuggestions(isGoodPerformance);
        setupBarChart(entry);
    }

    private void setupBarChart(AnalysisEntry entry) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        // FIX: Access public fields directly
        entries.add(new BarEntry(0, entry.studyTime));
        entries.add(new BarEntry(1, entry.screenTime));
        entries.add(new BarEntry(2, entry.sleepTime));

        BarDataSet dataSet = new BarDataSet(entries, "Hours");
        dataSet.setColors(new int[]{Color.BLUE, Color.RED, Color.GREEN});
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Study", "Screen", "Sleep"}));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);

        barChart.getAxisLeft().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }

    private void updateSuggestions(boolean isGood) {
        layoutSuggestions.removeAllViews();
        if (isGood) {
            addSuggestion("• You had a productive day!");
        } else {
            addSuggestion("• Screen time was higher than study time on this day.");
        }
    }

    private void addSuggestion(String text) {
        TextView suggestionView = new TextView(this);
        suggestionView.setText(text);
        suggestionView.setTextSize(14f);
        layoutSuggestions.addView(suggestionView);
    }
}