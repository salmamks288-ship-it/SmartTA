package com.smartta.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.smartta.R;
import com.smartta.utils.SessionManager;

public class SettingsActivity extends AppCompatActivity {

    private TextView tvAccountEmail, tvAccountName, tvAppVersion, tvPrivacyPolicy, tvTermsOfService;
    private TextView btnSignOut, btnDeleteAccount;
    private Switch switchDarkMode, switchNotifications;

    private SessionManager sessionManager;
    private FirebaseAuth firebaseAuth;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sessionManager = new SessionManager(this);
        firebaseAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences("SmartTA_Settings", MODE_PRIVATE);

        initViews();
        setupToolbar();
        loadUserInfo();
        setupClickListeners();
        loadSettings();
    }

    private void initViews() {
        tvAccountEmail = findViewById(R.id.tvAccountEmail);
        tvAccountName = findViewById(R.id.tvAccountName);
        tvAppVersion = findViewById(R.id.tvAppVersion);
        tvPrivacyPolicy = findViewById(R.id.tvPrivacyPolicy);
        tvTermsOfService = findViewById(R.id.tvTermsOfService);
        btnSignOut = findViewById(R.id.btnSignOut);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchNotifications = findViewById(R.id.switchNotifications);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Settings");
    }

    private void loadUserInfo() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) {
            tvAccountEmail.setText(user.getEmail());
            String name = sessionManager.getUserName();
            tvAccountName.setText(name != null ? name : "User");
        }
    }

    private void setupClickListeners() {
        tvAppVersion.setOnClickListener(v ->
                Toast.makeText(this, "SmartTA Version 1.0", Toast.LENGTH_SHORT).show());

        tvPrivacyPolicy.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.smartta.com/privacy"));
            startActivity(intent);
        });

        tvTermsOfService.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.smartta.com/terms"));
            startActivity(intent);
        });

        btnSignOut.setOnClickListener(v -> showSignOutDialog());
        btnDeleteAccount.setOnClickListener(v -> showDeleteAccountDialog());

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("dark_mode", isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("notifications", isChecked).apply();
            Toast.makeText(this, isChecked ? "Notifications enabled" : "Notifications disabled", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadSettings() {
        switchDarkMode.setChecked(sharedPreferences.getBoolean("dark_mode", false));
        switchNotifications.setChecked(sharedPreferences.getBoolean("notifications", true));
    }

    private void showSignOutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out", (dialog, which) -> {
                    firebaseAuth.signOut();
                    sessionManager.logout();
                    startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
                    finishAffinity();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAccount() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) {
            user.delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show();
                        sessionManager.logout();
                        startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
                        finishAffinity();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}