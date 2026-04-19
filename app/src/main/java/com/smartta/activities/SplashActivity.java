package com.smartta.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.smartta.R;
import com.smartta.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 2000; // 2 seconds
    private SessionManager sessionManager;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        sessionManager = new SessionManager(this);
        firebaseAuth = FirebaseAuth.getInstance();

        new Handler().postDelayed(() -> {
            navigateToNextScreen();
        }, SPLASH_DELAY);
    }

    private void navigateToNextScreen() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser != null && sessionManager.isLoggedIn()) {
            // User is logged in, check role and go to appropriate dashboard
            String userRole = sessionManager.getUserRole();
            if ("instructor".equals(userRole)) {
                startActivity(new Intent(SplashActivity.this, InstructorDashboardActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, StudentDashboardActivity.class));
            }
        } else {
            // User not logged in, go to login screen
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
        }
        finish();
    }
}