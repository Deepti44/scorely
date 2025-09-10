package com.example.studentperformanceanalyzer;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AnalysisEntry {
    // These fields must be public for Firebase to work correctly
    public float studyTime;
    public float screenTime;
    public float sleepTime;
    public long timestamp;
    public String key; // To hold the unique key for each entry

    // An empty constructor is required for Firebase
    public AnalysisEntry() {
    }

    public AnalysisEntry(float studyTime, float screenTime, float sleepTime) {
        this.studyTime = studyTime;
        this.screenTime = screenTime;
        this.sleepTime = sleepTime;
        this.timestamp = System.currentTimeMillis();
    }

    // --- GETTER METHODS ---
    // These are needed for other parts of the app to access the data.
    public float getStudyTime() {
        return studyTime;
    }

    public float getScreenTime() {
        return screenTime;
    }

    public float getSleepTime() {
        return sleepTime;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getKey() {
        return key;
    }

    // --- SETTER METHOD ---
    public void setKey(String key) {
        this.key = key;
    }

    // Helper method to get a nicely formatted date string
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}
