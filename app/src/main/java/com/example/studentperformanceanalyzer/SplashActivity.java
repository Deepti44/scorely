package com.example.studentperformanceanalyzer;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Use a Handler to delay the screen transition
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Check if a user is currently signed in
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

            if (currentUser != null) {
                // If user is signed in, go to the main Dashboard
                startActivity(new Intent(SplashActivity.this, DashboardActivity.class));
            } else {
                // If no user is signed in, go to the Login screen
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }

            // Finish the SplashActivity so the user can't navigate back to it
            finish();

        }, SPLASH_DELAY);
    }
}
