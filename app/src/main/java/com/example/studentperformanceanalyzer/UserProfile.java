package com.example.studentperformanceanalyzer;

public class UserProfile {
    public String name;
    public int age;
    public String gender;
    public float weight;
    public float height;

    // Default constructor required for calls to DataSnapshot.getValue(UserProfile.class)
    public UserProfile() {
    }

    public UserProfile(String name, int age, String gender, float weight, float height) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.weight = weight;
        this.height = height;
    }
}