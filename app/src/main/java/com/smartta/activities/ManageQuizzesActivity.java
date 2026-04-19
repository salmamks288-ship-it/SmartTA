package com.smartta.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.smartta.R;
import com.smartta.adapters.QuizListAdapter;
import com.smartta.models.Quiz;
import com.smartta.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class ManageQuizzesActivity extends AppCompatActivity {

    private RecyclerView rvQuizzes;
    private ProgressBar progressBar;
    private TextView tvNoQuizzes;
    private Toolbar toolbar;

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private SessionManager sessionManager;
    private QuizListAdapter quizAdapter;
    private List<Quiz> quizList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_quizzes);

        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        loadQuizzes();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvQuizzes = findViewById(R.id.rvManageQuizzes);
        progressBar = findViewById(R.id.progressBar);
        tvNoQuizzes = findViewById(R.id.tvNoQuizzes);

        quizList = new ArrayList<>();
        quizAdapter = new QuizListAdapter(this, quizList, true);

        // Set delete click listener
        quizAdapter.setOnDeleteClickListener((position, quizId) -> deleteQuiz(quizId, position));

        rvQuizzes.setLayoutManager(new LinearLayoutManager(this));
        rvQuizzes.setAdapter(quizAdapter);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("My Quizzes");
    }

    private void loadQuizzes() {
        String instructorId = firebaseAuth.getCurrentUser().getUid();

        progressBar.setVisibility(View.VISIBLE);

        firestore.collection("quizzes")
                .whereEqualTo("instructorId", instructorId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    quizList.clear();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Quiz quiz = document.toObject(Quiz.class);
                        quiz.setId(document.getId());
                        quizList.add(quiz);
                    }

                    quizAdapter.updateList(quizList);

                    if (quizList.isEmpty()) {
                        tvNoQuizzes.setVisibility(View.VISIBLE);
                        rvQuizzes.setVisibility(View.GONE);
                    } else {
                        tvNoQuizzes.setVisibility(View.GONE);
                        rvQuizzes.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load quizzes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteQuiz(String quizId, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Quiz")
                .setMessage("Are you sure you want to delete this quiz?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    progressBar.setVisibility(View.VISIBLE);

                    // Delete questions subcollection first
                    firestore.collection("quizzes").document(quizId)
                            .collection("questions")
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                                    doc.getReference().delete();
                                }
                                // Then delete the quiz document
                                firestore.collection("quizzes").document(quizId)
                                        .delete()
                                        .addOnSuccessListener(aVoid -> {
                                            progressBar.setVisibility(View.GONE);
                                            quizList.remove(position);
                                            quizAdapter.notifyItemRemoved(position);
                                            Toast.makeText(this, "Quiz deleted", Toast.LENGTH_SHORT).show();

                                            if (quizList.isEmpty()) {
                                                tvNoQuizzes.setVisibility(View.VISIBLE);
                                                rvQuizzes.setVisibility(View.GONE);
                                            }
                                        })
                                        .addOnFailureListener(e -> {
                                            progressBar.setVisibility(View.GONE);
                                            Toast.makeText(this, "Failed to delete quiz: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, "Failed to delete questions: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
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