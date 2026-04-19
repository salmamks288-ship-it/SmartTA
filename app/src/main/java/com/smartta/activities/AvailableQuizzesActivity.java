package com.smartta.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.smartta.R;
import com.smartta.adapters.QuizListAdapter;
import com.smartta.models.Quiz;

import java.util.ArrayList;
import java.util.List;

public class AvailableQuizzesActivity extends AppCompatActivity {

    private RecyclerView rvQuizzes;
    private ProgressBar progressBar;
    private TextView tvNoQuizzes;
    private Toolbar toolbar;

    private FirebaseFirestore firestore;
    private QuizListAdapter quizAdapter;
    private List<Quiz> quizList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_quizzes);

        firestore = FirebaseFirestore.getInstance();

        initViews();
        setupToolbar();
        loadQuizzes();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvQuizzes = findViewById(R.id.rvAvailableQuizzes);
        progressBar = findViewById(R.id.progressBar);
        tvNoQuizzes = findViewById(R.id.tvNoQuizzes);

        quizList = new ArrayList<>();
        quizAdapter = new QuizListAdapter(this, quizList, false);
        rvQuizzes.setLayoutManager(new LinearLayoutManager(this));
        rvQuizzes.setAdapter(quizAdapter);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Available Quizzes");
    }

    private void loadQuizzes() {
        showLoading(true);

        firestore.collection("quizzes")
                .whereEqualTo("published", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    showLoading(false);
                    quizList.clear();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Quiz quiz = document.toObject(Quiz.class);
                        quiz.setId(document.getId());
                        quizList.add(quiz);
                    }

                    quizAdapter.notifyDataSetChanged();

                    if (quizList.isEmpty()) {
                        tvNoQuizzes.setVisibility(View.VISIBLE);
                        rvQuizzes.setVisibility(View.GONE);
                    } else {
                        tvNoQuizzes.setVisibility(View.GONE);
                        rvQuizzes.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Failed to load quizzes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        rvQuizzes.setVisibility(isLoading ? View.GONE : View.VISIBLE);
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