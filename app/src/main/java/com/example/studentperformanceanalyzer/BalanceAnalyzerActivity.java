package com.example.studentperformanceanalyzer;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.slider.Slider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Locale;

public class BalanceAnalyzerActivity extends AppCompatActivity {

    private Slider sliderSleep, sliderStudy, sliderScreenTime, sliderExercise;
    private TextView tvSleepValue, tvStudyValue, tvScreenTimeValue, tvExerciseValue, tvBalanceScore;
    private EditText etWaterIntake;
    private Spinner spinnerMealPattern;
    private Button btnCalculate;
    private MaterialCardView cardResults;
    private PieChart pieChart;

    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_balance_analyzer);

        initializeViews();
        setupFirebase();
        setupListeners();
        setupSpinner();
    }

    private void initializeViews() {
        // Sliders
        sliderSleep = findViewById(R.id.slider_sleep);
        sliderStudy = findViewById(R.id.slider_study);
        sliderScreenTime = findViewById(R.id.slider_screen_time);
        sliderExercise = findViewById(R.id.slider_exercise);

        // TextViews for slider values
        tvSleepValue = findViewById(R.id.tv_sleep_value);
        tvStudyValue = findViewById(R.id.tv_study_value);
        tvScreenTimeValue = findViewById(R.id.tv_screen_time_value);
        tvExerciseValue = findViewById(R.id.tv_exercise_value);
        tvBalanceScore = findViewById(R.id.tv_balance_score);

        // Other inputs
        etWaterIntake = findViewById(R.id.et_water_intake);
        spinnerMealPattern = findViewById(R.id.spinner_meal_pattern);

        // Button and Results
        btnCalculate = findViewById(R.id.btn_calculate_balance);
        cardResults = findViewById(R.id.card_balance_results);
        pieChart = findViewById(R.id.pie_chart_balance);
    }

    private void setupFirebase() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            databaseReference = FirebaseDatabase.getInstance().getReference("entries").child(userId);
        } else {
            Toast.makeText(this, "You need to be logged in.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.meal_pattern_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMealPattern.setAdapter(adapter);
    }

    private void setupListeners() {
        sliderSleep.addOnChangeListener((slider, value, fromUser) ->
                tvSleepValue.setText(String.format(Locale.getDefault(), "%.1f hrs", value)));

        sliderStudy.addOnChangeListener((slider, value, fromUser) ->
                tvStudyValue.setText(String.format(Locale.getDefault(), "%.1f hrs", value)));

        sliderScreenTime.addOnChangeListener((slider, value, fromUser) ->
                tvScreenTimeValue.setText(String.format(Locale.getDefault(), "%.1f hrs", value)));

        sliderExercise.addOnChangeListener((slider, value, fromUser) ->
                tvExerciseValue.setText(String.format(Locale.getDefault(), "%.0f mins", value)));

        btnCalculate.setOnClickListener(v -> analyzeAndSave());
    }

    private void analyzeAndSave() {
        // 1. Read all values
        AnalysisEntry entry = new AnalysisEntry();
        entry.sleepTime = sliderSleep.getValue();
        entry.studyTime = sliderStudy.getValue();
        entry.screenTime = sliderScreenTime.getValue();
        entry.exerciseTime = sliderExercise.getValue();
        entry.mealPattern = spinnerMealPattern.getSelectedItem().toString();
        try {
            entry.waterIntake = Float.parseFloat(etWaterIntake.getText().toString());
        } catch (NumberFormatException e) {
            entry.waterIntake = 0;
        }
        entry.timestamp = System.currentTimeMillis();

        // 2. Check for time normalization
        float totalTime = entry.sleepTime + entry.studyTime + entry.screenTime + (entry.exerciseTime / 60);
        if (totalTime > 24) {
            Toast.makeText(this, "Total hours for activities cannot exceed 24. Please adjust.", Toast.LENGTH_LONG).show();
            return;
        }

        // 3. Calculate score
        int score = calculateDailyBalance(entry);
        tvBalanceScore.setText(String.format(Locale.getDefault(), "Your daily balance score is %d/100", score));

        // 4. Update UI
        updatePieChart(entry);
        cardResults.setVisibility(View.VISIBLE);

        // 5. Save to Firebase
        if (databaseReference != null) {
            databaseReference.push().setValue(entry);
            Toast.makeText(this, "Daily entry saved!", Toast.LENGTH_SHORT).show();
        }
    }

    private int calculateDailyBalance(AnalysisEntry entry) {
        float totalScore = 0;

        // Ideal values and weights
        totalScore += (Math.min(entry.sleepTime, 8.0f) / 8.0f) * 25; // Sleep: 25 points
        totalScore += (Math.min(entry.studyTime, 5.0f) / 5.0f) * 20; // Study: 20 points
        totalScore += (Math.min(entry.exerciseTime, 45.0f) / 45.0f) * 15; // Exercise: 15 points
        totalScore += (1 - Math.min(entry.screenTime, 4.0f) / 4.0f) * 10; // Screen Time: 10 points (less is better)
        totalScore += (Math.min(entry.waterIntake, 8.0f) / 8.0f) * 10; // Water Intake: 10 points

        if (entry.mealPattern.contains("Healthy")) {
            totalScore += 10; // Meal Pattern: 10 points
        }
        if (entry.mealPattern.contains("Regular")) {
            totalScore += 10; // Meal Pattern: 10 points
        }

        return Math.max(0, (int) totalScore);
    }

    private void updatePieChart(AnalysisEntry entry) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(entry.sleepTime, "Sleep"));
        entries.add(new PieEntry(entry.studyTime, "Study"));
        entries.add(new PieEntry(entry.screenTime, "Screen"));
        entries.add(new PieEntry(entry.exerciseTime / 60, "Exercise")); // convert to hours for chart

        PieDataSet dataSet = new PieDataSet(entries, "Time Distribution");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("24h Breakdown");
        pieChart.animateY(1000);
        pieChart.invalidate();
    }
}