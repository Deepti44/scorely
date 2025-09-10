package com.example.studentperformanceanalyzer;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AnalysisEntry {
    // Original fields
    public float studyTime;
    public float screenTime;
    public float sleepTime;
    public long timestamp;
    public String key;

    // Expanded fields for Daily Balance Score
    public float exerciseTime; // in minutes
    public float hobbyTime; // in minutes
    public float relaxationTime; // in minutes
    public float socialTime; // in minutes
    public float waterIntake; // in glasses
    public String mealPattern;

    public AnalysisEntry() {
        // Required empty constructor
    }

    // Constructor for original feature
    public AnalysisEntry(float studyTime, float screenTime, float sleepTime) {
        this.studyTime = studyTime;
        this.screenTime = screenTime;
        this.sleepTime = sleepTime;
        this.timestamp = System.currentTimeMillis();
    }

    // --- SETTER METHOD ---
    public void setKey(String key) {
        this.key = key;
    }

    // --- GETTER METHOD ---
    public String getKey() {
        return key;
    }

    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}