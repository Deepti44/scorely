package com.example.studentperformanceanalyzer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.Objects;

public class ProfileSetupActivity extends AppCompatActivity {

    private EditText etName, etAge, etWeight, etHeight;
    private Spinner spinnerGender;
    private Button btnSave;
    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            // This should not happen, but as a safeguard
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        databaseReference = FirebaseDatabase.getInstance().getReference("users")
                .child(currentUser.getUid()).child("profile");

        etName = findViewById(R.id.etProfileName);
        etAge = findViewById(R.id.etProfileAge);
        etWeight = findViewById(R.id.etProfileWeight);
        etHeight = findViewById(R.id.etProfileHeight);
        spinnerGender = findViewById(R.id.spinnerProfileGender);
        btnSave = findViewById(R.id.btnSaveProfile);

        setupSpinner();

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.gender_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(adapter);
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem().toString();

        if (name.isEmpty() || ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int age = Integer.parseInt(ageStr);
        float weight = Float.parseFloat(weightStr);
        float height = Float.parseFloat(heightStr);

        UserProfile userProfile = new UserProfile(name, age, gender, weight, height);

        databaseReference.setValue(userProfile).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(ProfileSetupActivity.this, "Profile Saved!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(ProfileSetupActivity.this, DashboardActivity.class));
                finish();
            } else {
                Toast.makeText(ProfileSetupActivity.this, "Failed to save profile.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}