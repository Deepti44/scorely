package com.example.studentperformanceanalyzer;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Random;

class ResultsActivity extends AppCompatActivity {

    // Input Views
    private EditText etSocialMediaTime, etStudyTime, etSleepTime, etAge;
    private Spinner spinnerPlatform, spinnerPurpose, spinnerFrequency, spinnerGender;
    private Button btnPredict;

    // Result Views
    private CardView cardResults, cardHistory;
    private TextView tvPerformanceResult, tvConfidenceValue;
    private ProgressBar progressBarConfidence;
    private LinearLayout layoutSuggestions;

    // History & Chart Views
    private PieChart pieChart;
    private BarChart barChart;

    // Data for charts
    private int goodPerformanceCount = 5; // Starting mock data
    private int poorPerformanceCount = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupSpinners();
        setupCharts();

        btnPredict.setOnClickListener(v -> {
            if (validateInputs()) {
                performPrediction();
            }
        });
    }

    private void initializeViews() {
        // Input Views
        etSocialMediaTime = findViewById(R.id.editTextSocialMediaTime);
        etStudyTime = findViewById(R.id.editTextStudyTime);
        etSleepTime = findViewById(R.id.editTextSleepTime);
        etAge = findViewById(R.id.editTextAge);
        spinnerPlatform = findViewById(R.id.spinnerPlatformUsed);
        spinnerPurpose = findViewById(R.id.spinnerPurpose);
        spinnerFrequency = findViewById(R.id.spinnerFrequency);
        spinnerGender = findViewById(R.id.spinnerGender);
        btnPredict = findViewById(R.id.buttonPredict);

        // Result Views
        cardResults = findViewById(R.id.card_results);
        cardHistory = findViewById(R.id.card_history);
        tvPerformanceResult = findViewById(R.id.textViewPerformanceResult);
        tvConfidenceValue = findViewById(R.id.textViewConfidenceValue);
        progressBarConfidence = findViewById(R.id.progressBarConfidence);
        layoutSuggestions = findViewById(R.id.layoutSuggestions);

        // Chart Views
        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
    }

    private void setupSpinners() {
        setupSpinner(spinnerPlatform, R.array.platform_options);
        setupSpinner(spinnerPurpose, R.array.purpose_options);
        setupSpinner(spinnerFrequency, R.array.frequency_options);
        setupSpinner(spinnerGender, R.array.gender_options);
    }

    private void setupSpinner(Spinner spinner, int arrayResourceId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                arrayResourceId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private boolean validateInputs() {
        if (etSocialMediaTime.getText().toString().isEmpty() ||
                etStudyTime.getText().toString().isEmpty() ||
                etSleepTime.getText().toString().isEmpty() ||
                etAge.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void performPrediction() {
        float socialTime = Float.parseFloat(etSocialMediaTime.getText().toString());
        float studyTime = Float.parseFloat(etStudyTime.getText().toString());

        boolean isGoodPerformance = studyTime > socialTime;

        if (isGoodPerformance) {
            goodPerformanceCount++;
            tvPerformanceResult.setText("Good");
            tvPerformanceResult.setTextColor(ContextCompat.getColor(this, R.color.prediction_good));
        } else {
            poorPerformanceCount++;
            tvPerformanceResult.setText("Poor");
            tvPerformanceResult.setTextColor(ContextCompat.getColor(this, R.color.prediction_poor));
        }

        int confidence = 65 + new Random().nextInt(25);
        progressBarConfidence.setProgress(confidence);
        tvConfidenceValue.setText(confidence + "% confidence");
        updateSuggestions(isGoodPerformance);

        cardResults.setVisibility(View.VISIBLE);
        cardHistory.setVisibility(View.VISIBLE);

        updatePieChart();
        updateBarChart();
    }

    private void updateSuggestions(boolean isGood) {
        layoutSuggestions.removeAllViews();
        if (isGood) {
            addSuggestion("• Keep up the great work! Your study habits are effective.");
            addSuggestion("• Remember to take regular breaks to avoid burnout.");
        } else {
            addSuggestion("• Your screen time is higher than your study time.");
            addSuggestion("• Use a focus timer to minimize distractions.");
            addSuggestion("• Turn on 'Do Not Disturb' mode while studying.");
        }
    }

    private void addSuggestion(String text) {
        TextView suggestionView = new TextView(this);
        suggestionView.setText(text);
        suggestionView.setPadding(8, 4, 8, 4);
        suggestionView.setTextSize(14f);
        layoutSuggestions.addView(suggestionView);
    }

    private void setupCharts() {
        updatePieChart();
        updateBarChart();
    }

    private void updatePieChart() {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(goodPerformanceCount, "Good"));
        entries.add(new PieEntry(poorPerformanceCount, "Poor"));

        PieDataSet dataSet = new PieDataSet(entries, "Performance");
        dataSet.setColors(new int[]{ContextCompat.getColor(this, R.color.prediction_good), ContextCompat.getColor(this, R.color.prediction_poor)});
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Distribution");
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void updateBarChart() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(1, 4)); // Mock data: Month 1
        entries.add(new BarEntry(2, 6)); // Mock data: Month 2
        entries.add(new BarEntry(3, 5)); // Mock data: Month 3
        entries.add(new BarEntry(4, goodPerformanceCount - 5)); // Current month's progress

        BarDataSet dataSet = new BarDataSet(entries, "Good Performance Days per Month");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(10f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }
}
