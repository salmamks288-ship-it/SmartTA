package com.smartta.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.smartta.R;

public class QuizResultActivity extends AppCompatActivity {

    private TextView tvQuizTitle, tvScore, tvPercentage, tvFeedback;
    private Button btnRetake, btnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        initViews();
        displayResults();
        setupClickListeners();
    }

    private void initViews() {
        tvQuizTitle = findViewById(R.id.tvQuizTitle);
        tvScore = findViewById(R.id.tvScore);
        tvPercentage = findViewById(R.id.tvPercentage);
        tvFeedback = findViewById(R.id.tvFeedback);
        btnRetake = findViewById(R.id.btnRetake);
        btnHome = findViewById(R.id.btnHome);
    }

    private void displayResults() {
        String quizTitle = getIntent().getStringExtra("quizTitle");
        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);
        int percentage = getIntent().getIntExtra("percentage", 0);

        tvQuizTitle.setText(quizTitle);
        tvScore.setText(score + " / " + total);
        tvPercentage.setText(percentage + "%");

        String feedback;
        if (percentage >= 90) {
            feedback = "Excellent! Outstanding performance!";
        } else if (percentage >= 70) {
            feedback = "Good job! Keep up the good work!";
        } else if (percentage >= 50) {
            feedback = "Fair effort. Review the material and try again.";
        } else {
            feedback = "Needs improvement. Please review the lecture and retake the quiz.";
        }
        tvFeedback.setText(feedback);
    }

    private void setupClickListeners() {
        btnRetake.setOnClickListener(v -> {
            // Navigate back to quiz
            finish();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(QuizResultActivity.this, StudentDashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}