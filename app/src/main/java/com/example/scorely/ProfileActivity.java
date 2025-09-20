package com.example.studentperformanceanalyzer;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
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

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference profileRef, entriesRef;
    private TextView tvUserName, tvUserEmail, tvBmiResult, tvBmiSuggestion;
    private Button btnSignOut;
    private BarChart barChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvUserName = findViewById(R.id.tv_user_name);
        tvUserEmail = findViewById(R.id.tv_user_email);
        tvBmiResult = findViewById(R.id.tv_bmi_result);
        tvBmiSuggestion = findViewById(R.id.tv_bmi_suggestion);
        btnSignOut = findViewById(R.id.btn_sign_out);
        barChart = findViewById(R.id.barChartProfile);

        if (currentUser != null) {
            String userId = currentUser.getUid();
            profileRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("profile");
            entriesRef = FirebaseDatabase.getInstance().getReference("entries").child(userId);
            loadUserProfile();
            loadUserEntries();
        }

        btnSignOut.setOnClickListener(v -> signOut());
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            tvUserEmail.setText(currentUser.getEmail());

            profileRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        UserProfile profile = snapshot.getValue(UserProfile.class);
                        if (profile != null) {
                            tvUserName.setText(profile.name);
                            calculateAndDisplayBmi(profile.weight, profile.height);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Handle error
                }
            });
        }
    }

    private void loadUserEntries() {
        entriesRef.limitToLast(7).addListenerForSingleValueEvent(new ValueEventListener() {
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
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    private void setupBarChart(List<AnalysisEntry> entries) {
        ArrayList<BarEntry> barEntries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());

        for (int i = 0; i < entries.size(); i++) {
            AnalysisEntry entry = entries.get(i);
            barEntries.add(new BarEntry(i, entry.studyTime));
            labels.add(dayFormat.format(new Date(entry.timestamp)));
        }

        BarDataSet dataSet = new BarDataSet(barEntries, "Study Hours");
        dataSet.setColor(Color.parseColor("#6200EE")); // primary_purple
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);

        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisRight().setEnabled(false);
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }

    private void calculateAndDisplayBmi(float weightKg, float heightCm) {
        if (heightCm <= 0 || weightKg <= 0) return;

        float heightM = heightCm / 100;
        float bmi = weightKg / (heightM * heightM);

        String bmiCategory;
        String suggestion;

        if (bmi < 18.5) {
            bmiCategory = "Underweight";
            suggestion = "Consider a balanced diet to reach a healthy weight.";
        } else if (bmi < 24.9) {
            bmiCategory = "Normal range";
            suggestion = "Great! Maintain your balance with regular exercise and nutrition.";
        } else if (bmi < 29.9) {
            bmiCategory = "Overweight";
            suggestion = "A balanced diet and regular physical activity can help.";
        } else {
            bmiCategory = "Obese";
            suggestion = "Consulting a healthcare provider is recommended.";
        }

        tvBmiResult.setText(String.format(Locale.getDefault(), "Your BMI is %.1f → %s", bmi, bmiCategory));
        tvBmiSuggestion.setText(suggestion);
    }

    private void signOut() {
        mAuth.signOut();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}