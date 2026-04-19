package com.smartta.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.smartta.utils.SessionManager;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        firebaseAuth = FirebaseAuth.getInstance();

        new Handler().postDelayed(() -> {
            navigateToAppropriateScreen();
        }, 500);
    }

    private void navigateToAppropriateScreen() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser != null && sessionManager.isLoggedIn()) {
            String role = sessionManager.getUserRole();
            if ("instructor".equals(role)) {
                startActivity(new Intent(MainActivity.this, InstructorDashboardActivity.class));
            } else {
                startActivity(new Intent(MainActivity.this, StudentDashboardActivity.class));
            }
        } else {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
        }
        finish();
    }
}