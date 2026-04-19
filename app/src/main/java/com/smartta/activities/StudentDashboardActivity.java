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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.smartta.R;
import com.smartta.adapters.QuizListAdapter;
import com.smartta.models.Quiz;
import com.smartta.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class StudentDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private RecyclerView rvRecentQuizzes;
    private TextView tvWelcome, tvNoQuizzes;
    private CardView cardTakeQuiz, cardViewSummaries, cardCalendar;

    private SessionManager sessionManager;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private QuizListAdapter quizAdapter;
    private List<Quiz> quizList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        sessionManager = new SessionManager(this);
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        setupNavigationDrawer();
        setupClickListeners();
        setWelcomeMessage();
        loadRecentQuizzes();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        rvRecentQuizzes = findViewById(R.id.rvRecentQuizzes);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvNoQuizzes = findViewById(R.id.tvNoQuizzes);
        cardTakeQuiz = findViewById(R.id.cardTakeQuiz);
        cardViewSummaries = findViewById(R.id.cardViewSummaries);
        cardCalendar = findViewById(R.id.cardCalendar);

        quizList = new ArrayList<>();
        quizAdapter = new QuizListAdapter(this, quizList, false);
        rvRecentQuizzes.setLayoutManager(new LinearLayoutManager(this));
        rvRecentQuizzes.setAdapter(quizAdapter);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu);
    }

    private void setupNavigationDrawer() {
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
                startActivity(new Intent(StudentDashboardActivity.this, AvailableQuizzesActivity.class));
            } else if (id == R.id.nav_summaries) {
                startActivity(new Intent(StudentDashboardActivity.this, SummaryViewActivity.class));
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(StudentDashboardActivity.this, CalendarActivity.class));
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(StudentDashboardActivity.this, ProfileActivity.class));
            } else if (id == R.id.nav_logout) {
                logout();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void setupClickListeners() {
        cardTakeQuiz.setOnClickListener(v ->
                startActivity(new Intent(StudentDashboardActivity.this, AvailableQuizzesActivity.class)));

        cardViewSummaries.setOnClickListener(v ->
                startActivity(new Intent(StudentDashboardActivity.this, SummaryViewActivity.class)));

        cardCalendar.setOnClickListener(v ->
                startActivity(new Intent(StudentDashboardActivity.this, CalendarActivity.class)));
    }

    private void setWelcomeMessage() {
        String name = sessionManager.getUserName();
        tvWelcome.setText("Hello, " + (name != null ? name : "Student") + "!");
    }

    private void loadRecentQuizzes() {
        firestore.collection("quizzes")
                .whereEqualTo("published", true)
                .limit(5)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    quizList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Quiz quiz = document.toObject(Quiz.class);
                        quiz.setId(document.getId());
                        quizList.add(quiz);
                    }
                    quizAdapter.notifyDataSetChanged();

                    if (quizList.isEmpty()) {
                        tvNoQuizzes.setVisibility(View.VISIBLE);
                        rvRecentQuizzes.setVisibility(View.GONE);
                    } else {
                        tvNoQuizzes.setVisibility(View.GONE);
                        rvRecentQuizzes.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load quizzes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_student, menu);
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
        startActivity(new Intent(StudentDashboardActivity.this, LoginActivity.class));
        finish();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
    }
}