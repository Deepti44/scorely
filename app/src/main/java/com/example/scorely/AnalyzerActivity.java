package com.example.studentperformanceanalyzer;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.slider.Slider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AnalyzerActivity extends AppCompatActivity {

    // Declare chart variables
    private PieChart pieChart;
    private BarChart barChart;
    private CardView cardResults;
    private Button buttonPredict;

    // Declare input fields
    private EditText editTextSleepTime;
    private EditText editTextStudyTime;
    private EditText editTextSocialMediaTime;
    private Slider sliderExercise;
    private Slider sliderHobby;
    private Slider sliderRelaxation;
    private Spinner spinnerSocialPlatform;
    private Spinner spinnerPrimaryUsage;
    private Spinner spinnerFrequency;

    // Declare result display fields
    private TextView textViewPerformanceResult;
    private LinearLayout layoutSuggestions;

    // Database Helper
    private DatabaseHelper dbHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
            dbHelper = new DatabaseHelper(this, currentUserId);
        } else {
            // Handle the case where the user is not logged in
            Toast.makeText(this, "You must be logged in to save entries.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize UI components
        cardResults = findViewById(R.id.card_results);
        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        buttonPredict = findViewById(R.id.buttonPredict);

        // Initialize input fields
        editTextSleepTime = findViewById(R.id.editTextSleepTime);
        editTextStudyTime = findViewById(R.id.editTextStudyTime);
        editTextSocialMediaTime = findViewById(R.id.editTextSocialMediaTime);
        sliderExercise = findViewById(R.id.slider_exercise);
        sliderHobby = findViewById(R.id.slider_hobby);
        sliderRelaxation = findViewById(R.id.slider_relaxation);
        spinnerSocialPlatform = findViewById(R.id.spinner_social_platform);
        spinnerPrimaryUsage = findViewById(R.id.spinner_primary_usage);
        spinnerFrequency = findViewById(R.id.spinner_frequency);

        // Initialize result display fields
        textViewPerformanceResult = findViewById(R.id.textViewPerformanceResult);
        layoutSuggestions = findViewById(R.id.layoutSuggestions);


        setupSpinners();

        buttonPredict.setOnClickListener(v -> {
            // Get data from input fields for validation
            float sleepHours = 0f;
            try {
                sleepHours = Float.parseFloat(editTextSleepTime.getText().toString());
            } catch (NumberFormatException e) {
                // Ignored, defaults to 0
            }

            float studyHours = 0f;
            try {
                studyHours = Float.parseFloat(editTextStudyTime.getText().toString());
            } catch (NumberFormatException e) {
                // Ignored, defaults to 0
            }

            float screenTimeHours = 0f;
            try {
                screenTimeHours = Float.parseFloat(editTextSocialMediaTime.getText().toString());
            } catch (NumberFormatException e) {
                // Ignored, defaults to 0
            }

            // --- VALIDATION LOGIC ---
            if ((sleepHours + studyHours + screenTimeHours) > 24) {
                new AlertDialog.Builder(AnalyzerActivity.this)
                        .setTitle("Invalid Input")
                        .setMessage("The total hours for Sleep, Study, and Screen Time cannot exceed 24 hours. Please correct the values.")
                        .setPositiveButton(android.R.string.ok, null)
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .show();
                return; // Stop further execution
            }
            // --- END VALIDATION ---

            // Make the results card visible
            cardResults.setVisibility(View.VISIBLE);

            // Get remaining data
            float exerciseMins = sliderExercise.getValue();
            float hobbyMins = sliderHobby.getValue();
            float relaxationMins = sliderRelaxation.getValue();
            String socialPlatform = spinnerSocialPlatform.getSelectedItem().toString();
            String primaryUsage = spinnerPrimaryUsage.getSelectedItem().toString();
            String frequency = spinnerFrequency.getSelectedItem().toString();

            // Perform analysis, scoring, and generate suggestions
            int score = calculateBalanceScore(sleepHours, studyHours, screenTimeHours, exerciseMins, hobbyMins, relaxationMins);
            List<String> suggestions = generateSuggestions(sleepHours, studyHours, screenTimeHours, exerciseMins, hobbyMins, relaxationMins, socialPlatform);

            displayResults(score, suggestions);

            // Save the complete entry to the database and shared preferences
            saveEntry(sleepHours, studyHours, screenTimeHours, exerciseMins, hobbyMins, relaxationMins, socialPlatform, primaryUsage, frequency, score, suggestions);

            // Setup and display the charts
            setupPieChart(sleepHours, studyHours, screenTimeHours);
            setupBarChart(sleepHours, studyHours, screenTimeHours, exerciseMins, hobbyMins, relaxationMins);
        });
    }

    private void displayResults(int score, List<String> suggestions) {
        // --- Display Score ---
        textViewPerformanceResult.setText(String.format("Your daily balance score is %d/100", score));

        // --- Display Suggestions ---
        layoutSuggestions.removeAllViews(); // Clear previous suggestions
        for (String suggestionText : suggestions) {
            TextView suggestionView = new TextView(this);
            suggestionView.setText("• " + suggestionText);
            suggestionView.setTextSize(16f);
            suggestionView.setPadding(8, 8, 8, 8);
            layoutSuggestions.addView(suggestionView);
        }
    }


    private int calculateBalanceScore(float sleep, float study, float screenTime, float exercise, float hobby, float relaxation) {
        // Weights add up to 100
        double sleepWeight = 25;
        double studyWeight = 20;
        double screenTimeWeight = 15;
        double exerciseWeight = 15;
        double hobbyWeight = 15;
        double relaxationWeight = 10;

        // Calculate score for each category based on ideal ranges
        double sleepScore = 0;
        if (sleep >= 7 && sleep <= 9) sleepScore = sleepWeight; // Full points for ideal sleep
        else if (sleep > 5 && sleep < 11) sleepScore = sleepWeight * 0.6; // Partial points

        double studyScore = 0;
        if (study >= 2 && study <= 5) studyScore = studyWeight; // Full points
        else if (study > 0 && study <= 8) studyScore = studyWeight * 0.5; // Partial

        // Screen time is inversely scored - lower is better
        double screenTimeScore = 0;
        if (screenTime <= 2) screenTimeScore = screenTimeWeight;
        else if (screenTime <= 4) screenTimeScore = screenTimeWeight * 0.5;
        // No points for > 4 hours

        double exerciseScore = (Math.min(exercise, 60.0) / 60.0) * exerciseWeight;
        double hobbyScore = (Math.min(hobby, 60.0) / 60.0) * hobbyWeight;
        double relaxationScore = (Math.min(relaxation, 30.0) / 30.0) * relaxationWeight;

        return (int) (sleepScore + studyScore + screenTimeScore + exerciseScore + hobbyScore + relaxationScore);
    }

    private List<String> generateSuggestions(float sleep, float study, float screenTime, float exercise, float hobby, float relaxation, String platform) {
        List<String> suggestions = new ArrayList<>();

        // Combined condition for sleep and screen time
        if (sleep < 7 && screenTime > 3) {
            suggestions.add("Your screen time might be affecting your sleep. Try to put away devices an hour before bed for better rest.");
        } else {
            // Individual conditions if the combined one isn't met
            if (sleep < 7) {
                suggestions.add("Quality sleep is key. Aiming for 7-9 hours can significantly boost your focus and mood.");
            }
            if (screenTime > 4) {
                suggestions.add("Consider scheduling breaks from your screen. This can help reduce eye strain and improve focus.");
            }
        }

        // Study and relaxation balance
        if (study > 5 && relaxation < 15) {
            suggestions.add("You're studying hard! Balance it with short 15-minute breaks for meditation or deep breathing to avoid burnout.");
        } else if (study > 6) {
            suggestions.add("Intense study sessions are productive, but remember to take regular breaks to stay fresh and retain information better.");
        }

        // Exercise and hobby
        if (exercise < 30) {
            suggestions.add("Even a brief 20-30 minute walk can boost your energy. Try fitting a short activity into your day.");
        }
        if (hobby < 30) {
            suggestions.add("Don't forget your hobbies! Dedicating time to activities you love is a great way to de-stress and recharge.");
        }

        // Platform-specific suggestion
        if (suggestions.size() < 3 && (platform.equals("TikTok") || platform.equals("Instagram") || platform.equals("YouTube"))) {
            suggestions.add("Short-form video platforms can be very engaging. Setting a timer during use can help you stay mindful of your screen time.");
        }

        // If score is high and few suggestions
        int score = calculateBalanceScore(sleep, study, screenTime, exercise, hobby, relaxation);
        if (score > 80 && suggestions.isEmpty()) {
            suggestions.add("Fantastic work maintaining such a healthy balance! Your daily habits are setting you up for success.");
        } else if (suggestions.isEmpty()) {
            suggestions.add("You're doing a great job balancing your activities. Keep up the consistent effort!");
        }

        // Return max 3 suggestions
        return suggestions.subList(0, Math.min(suggestions.size(), 3));
    }

    private void saveEntry(float sleep, float study, float screenTime, float exercise, float hobby, float relaxation, String platform, String usage, String freq, int score, List<String> suggestions) {
        String date = getCurrentDate();
        String suggestionsStr = TextUtils.join(";;", suggestions); // Delimiter for suggestions

        // --- Save to SharedPreferences (for Dashboard/Today's Summary) ---
        SharedPreferences prefs = getSharedPreferences("DailySummary_" + currentUserId, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("date", date);
        editor.putFloat("sleep", sleep);
        editor.putFloat("study", study);
        editor.putFloat("screenTime", screenTime);
        editor.putFloat("exercise", exercise);
        editor.putFloat("hobby", hobby);
        editor.putFloat("relaxation", relaxation);
        editor.putString("platform", platform);
        editor.putString("usage", usage);
        editor.putString("freq", freq);
        editor.putInt("score", score);
        editor.putString("suggestions", suggestionsStr);
        editor.apply();

        // --- Save to SQLite Database (for History) ---
        dbHelper.addEntry(date, sleep, study, screenTime, exercise, hobby, relaxation, platform, usage, freq, score, suggestionsStr);

        Toast.makeText(this, "Entry saved successfully!", Toast.LENGTH_SHORT).show();
    }

    private String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return dateFormat.format(new Date());
    }


    private void setupSpinners() {
        // For Social Platform
        String[] platforms = new String[]{
                "Instagram", "Facebook", "X (Twitter)", "TikTok", "YouTube",
                "Reddit", "LinkedIn", "Snapchat", "Pinterest", "WhatsApp/Telegram", "Other"
        };
        ArrayAdapter<String> platformAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, platforms);
        platformAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSocialPlatform.setAdapter(platformAdapter);

        // For Primary Usage
        String[] usages = new String[]{
                "Entertainment (Scrolling/Watching)", "Connecting with Friends/Family", "News & Current Events",
                "Work/Networking", "Study/Research", "Shopping & Brand Discovery",
                "Content Creation", "Learning New Skills", "Following Hobbies/Interests"
        };
        ArrayAdapter<String> usageAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, usages);
        usageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrimaryUsage.setAdapter(usageAdapter);

        // For Frequency
        String[] frequencies = new String[]{
                "Almost Constantly", "Hourly", "Multiple times a day",
                "Once a day", "A few times a week", "Once a week", "Rarely"
        };
        ArrayAdapter<String> frequencyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, frequencies);
        frequencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequency.setAdapter(frequencyAdapter);
    }

    private void setupPieChart(float sleep, float study, float screenTime) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(sleep, "Sleep"));
        entries.add(new PieEntry(study, "Study"));
        entries.add(new PieEntry(screenTime, "Screen Time"));

        // Add a "Free Time" slice to complete the 24-hour cycle
        float totalUsedTime = sleep + study + screenTime;
        if (totalUsedTime < 24) {
            entries.add(new PieEntry(24 - totalUsedTime, "Free Time"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(14f);

        PieData pieData = new PieData(dataSet);

        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Time Usage");
        pieChart.setCenterTextSize(16f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.getLegend().setEnabled(true);
        pieChart.animateY(1000);
        pieChart.invalidate(); // Refresh the chart
    }

    private void setupBarChart(float sleep, float study, float screenTime, float exercise, float hobby, float relaxation) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, sleep * 60)); // Convert hours to minutes
        entries.add(new BarEntry(1f, study * 60)); // Convert hours to minutes
        entries.add(new BarEntry(2f, screenTime * 60)); // Convert hours to minutes
        entries.add(new BarEntry(3f, exercise));
        entries.add(new BarEntry(4f, hobby));
        entries.add(new BarEntry(5f, relaxation));

        ArrayList<String> labels = new ArrayList<>();
        labels.add("Sleep");
        labels.add("Study");
        labels.add("Screen");
        labels.add("Exercise");
        labels.add("Hobby");
        labels.add("Relaxation");

        BarDataSet dataSet = new BarDataSet(entries, "Time in Minutes");
        dataSet.setColors(ColorTemplate.VORDIPLOM_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.7f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setFitBars(true);

        // Customize X-axis
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        // Customize Y-axis
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisRight().setEnabled(false);

        barChart.animateY(1000);
        barChart.invalidate(); // Refresh the chart
    }
}