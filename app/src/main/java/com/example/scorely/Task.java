package com.example.studentperformanceanalyzer;

import com.google.firebase.database.Exclude;
import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class Task {
    @Exclude
    public String key; // To hold the unique key from Firebase

    public String title;
    public int progress;
    public boolean isCompleted;

    // Empty constructor required for Firebase
    public Task() {
    }

    public Task(String title, int progress, boolean isCompleted) {
        this.title = title;
        this.progress = progress;
        this.isCompleted = isCompleted;
    }
}
