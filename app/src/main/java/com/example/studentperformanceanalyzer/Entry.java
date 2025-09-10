package com.example.studentperformanceanalyzer;

public class Entry {
    private int id;
    private String date;
    private float sleepHours;
    private float studyHours;
    private float screenTimeHours;
    private float exerciseMins;
    private float hobbyMins;
    private float relaxationMins;
    private String socialPlatform;
    private String primaryUsage;
    private String frequency;
    private int balanceScore;
    private String suggestions;

    public Entry(int id, String date, float sleepHours, float studyHours, float screenTimeHours, float exerciseMins, float hobbyMins, float relaxationMins, String socialPlatform, String primaryUsage, String frequency, int balanceScore, String suggestions) {
        this.id = id;
        this.date = date;
        this.sleepHours = sleepHours;
        this.studyHours = studyHours;
        this.screenTimeHours = screenTimeHours;
        this.exerciseMins = exerciseMins;
        this.hobbyMins = hobbyMins;
        this.relaxationMins = relaxationMins;
        this.socialPlatform = socialPlatform;
        this.primaryUsage = primaryUsage;
        this.frequency = frequency;
        this.balanceScore = balanceScore;
        this.suggestions = suggestions;
    }

    // --- Getters for all fields ---

    public int getId() { return id; }
    public String getDate() { return date; }
    public float getSleepHours() { return sleepHours; }
    public float getStudyHours() { return studyHours; }
    public float getScreenTimeHours() { return screenTimeHours; }
    public float getExerciseMins() { return exerciseMins; }
    public float getHobbyMins() { return hobbyMins; }
    public float getRelaxationMins() { return relaxationMins; }
    public String getSocialPlatform() { return socialPlatform; }
    public String getPrimaryUsage() { return primaryUsage; }
    public String getFrequency() { return frequency; }
    public int getBalanceScore() { return balanceScore; }
    public String getSuggestions() { return suggestions; }
}
