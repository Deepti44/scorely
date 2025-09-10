package com.example.studentperformanceanalyzer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextView tvUserName, tvUserEmail;
    private Button btnSignOut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize views
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserEmail = findViewById(R.id.tv_user_email);
        btnSignOut = findViewById(R.id.btn_sign_out);

        // Load user data
        loadUserProfile();

        // Set sign-out button listener
        btnSignOut.setOnClickListener(v -> {
            signOut();
        });
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // If the user has a display name set, use it. Otherwise, use a default.
            String name = (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty())
                    ? currentUser.getDisplayName()
                    : "Welcome User";
            tvUserName.setText(name);

            // Set the user's email
            tvUserEmail.setText(currentUser.getEmail());

            // You could also load a profile picture here using a library like Glide or Picasso
            // Glide.with(this).load(currentUser.getPhotoUrl()).into(profileImageView);
        }
    }

    private void signOut() {
        mAuth.signOut();
        // After signing out, navigate the user back to the Login screen
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        // Add flags to clear the back stack, so the user can't go back to the dashboard
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Close the profile activity
    }
}
