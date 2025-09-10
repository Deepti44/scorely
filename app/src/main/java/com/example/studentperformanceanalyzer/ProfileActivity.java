package com.example.studentperformanceanalyzer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference profileRef;
    private TextView tvUserName, tvUserEmail, tvBmiResult, tvBmiSuggestion;
    private Button btnSignOut;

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

        if (currentUser != null) {
            profileRef = FirebaseDatabase.getInstance().getReference("users")
                    .child(currentUser.getUid()).child("profile");
            loadUserProfile();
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