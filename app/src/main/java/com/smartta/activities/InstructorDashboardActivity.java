package com.smartta.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.smartta.R;
import com.smartta.utils.SessionManager;

public class InstructorDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    private CardView cardUploadLecture, cardGenerateQuiz, cardGenerateSummary, cardCalendar, cardViewQuizzes;
    private TextView tvWelcome;

    private SessionManager sessionManager;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instructor_dashboard);

        sessionManager = new SessionManager(this);
        firebaseAuth = FirebaseAuth.getInstance();

        initViews();
        setupToolbar();
        setupNavigationDrawer();
        setupClickListeners();
        setWelcomeMessage();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        cardUploadLecture = findViewById(R.id.cardUploadLecture);
        cardGenerateQuiz = findViewById(R.id.cardGenerateQuiz);
        cardGenerateSummary = findViewById(R.id.cardGenerateSummary);
        cardCalendar = findViewById(R.id.cardCalendar);
        cardViewQuizzes = findViewById(R.id.cardViewQuizzes);
        tvWelcome = findViewById(R.id.tvWelcome);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu);
    }

    private void setupNavigationDrawer() {
        // Set header data
        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.navUsername);
        TextView navEmail = headerView.findViewById(R.id.navEmail);

        navUsername.setText(sessionManager.getUserName());
        navEmail.setText(sessionManager.getUserEmail());

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_quizzes) {
                startActivity(new Intent(InstructorDashboardActivity.this, ManageQuizzesActivity.class));
            } else if (id == R.id.nav_summaries) {
                startActivity(new Intent(InstructorDashboardActivity.this, SummaryViewActivity.class));
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(InstructorDashboardActivity.this, CalendarActivity.class));
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(InstructorDashboardActivity.this, ProfileActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(InstructorDashboardActivity.this, SettingsActivity.class));
            } else if (id == R.id.nav_logout) {
                logout();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupClickListeners() {
        cardUploadLecture.setOnClickListener(v ->
                startActivity(new Intent(InstructorDashboardActivity.this, LectureUploadActivity.class)));

        cardGenerateQuiz.setOnClickListener(v ->
                startActivity(new Intent(InstructorDashboardActivity.this, QuizGeneratorActivity.class)));

        cardGenerateSummary.setOnClickListener(v ->
                startActivity(new Intent(InstructorDashboardActivity.this, SummaryGeneratorActivity.class)));

        cardCalendar.setOnClickListener(v ->
                startActivity(new Intent(InstructorDashboardActivity.this, CalendarActivity.class)));

        cardViewQuizzes.setOnClickListener(v ->
                startActivity(new Intent(InstructorDashboardActivity.this, ManageQuizzesActivity.class)));
    }

    private void setWelcomeMessage() {
        String name = sessionManager.getUserName();
        tvWelcome.setText("Welcome back, " + (name != null ? name : "Instructor") + "!");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_instructor, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            drawerLayout.openDrawer(GravityCompat.START);
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        firebaseAuth.signOut();
        sessionManager.logout();
        startActivity(new Intent(InstructorDashboardActivity.this, LoginActivity.class));
        finish();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
    }
}