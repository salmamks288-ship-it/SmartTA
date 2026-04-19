package com.smartta.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartta.R;
import com.smartta.adapters.QuestionPreviewAdapter;
import com.smartta.models.Question;
import com.smartta.models.Quiz;
import com.smartta.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizPreviewActivity extends AppCompatActivity {

    private TextView tvQuizTitle, tvQuizDifficulty, tvQuestionCount;
    private RecyclerView rvQuestions;
    private Button btnPublishQuiz, btnEditQuiz;

    private QuestionPreviewAdapter adapter;
    private List<Question> questions;
    private Quiz quiz;

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_preview);

        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);

        initViews();
        loadQuizData();
        setupClickListeners();
    }

    private void initViews() {
        tvQuizTitle = findViewById(R.id.tvQuizTitle);
        tvQuizDifficulty = findViewById(R.id.tvQuizDifficulty);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        rvQuestions = findViewById(R.id.rvQuestions);
        btnPublishQuiz = findViewById(R.id.btnPublishQuiz);
        btnEditQuiz = findViewById(R.id.btnEditQuiz);

        questions = new ArrayList<>();
        adapter = new QuestionPreviewAdapter(this, questions);
        rvQuestions.setLayoutManager(new LinearLayoutManager(this));
        rvQuestions.setAdapter(adapter);
    }

    private void loadQuizData() {
        quiz = (Quiz) getIntent().getSerializableExtra("quiz");

        if (quiz == null) {
            String title = getIntent().getStringExtra("quiz_title");
            String difficulty = getIntent().getStringExtra("quiz_difficulty");
            questions = (ArrayList<Question>) getIntent().getSerializableExtra("quiz_questions");

            quiz = new Quiz();
            quiz.setTitle(title);
            quiz.setDifficulty(difficulty);
            quiz.setQuestions(questions);
        }

        if (quiz != null && quiz.getQuestions() != null) {
            tvQuizTitle.setText(quiz.getTitle());
            tvQuizDifficulty.setText("Difficulty: " + quiz.getDifficulty());
            tvQuestionCount.setText(quiz.getQuestions().size() + " Questions");
            adapter.updateQuestions(quiz.getQuestions());
        }
    }

    private void setupClickListeners() {
        btnPublishQuiz.setOnClickListener(v -> publishQuiz());
        btnEditQuiz.setOnClickListener(v -> finish());
    }

    private void publishQuiz() {
        String quizId = firestore.collection("quizzes").document().getId();

        Map<String, Object> quizMap = new HashMap<>();
        quizMap.put("id", quizId);
        quizMap.put("title", quiz.getTitle());
        quizMap.put("difficulty", quiz.getDifficulty());
        quizMap.put("instructorId", firebaseAuth.getCurrentUser().getUid());
        quizMap.put("instructorName", sessionManager.getUserName());
        quizMap.put("createdAt", System.currentTimeMillis());
        quizMap.put("published", true);

        firestore.collection("quizzes").document(quizId)
                .set(quizMap)
                .addOnSuccessListener(aVoid -> {
                    for (int i = 0; i < quiz.getQuestions().size(); i++) {
                        Question q = quiz.getQuestions().get(i);
                        Map<String, Object> qMap = new HashMap<>();
                        qMap.put("text", q.getQuestionText());
                        qMap.put("options", q.getOptions());
                        qMap.put("correctAnswer", q.getCorrectAnswer());
                        qMap.put("order", i);

                        firestore.collection("quizzes").document(quizId)
                                .collection("questions").document(String.valueOf(i))
                                .set(qMap);
                    }

                    Toast.makeText(QuizPreviewActivity.this,
                            "Quiz published successfully!",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(QuizPreviewActivity.this,
                            "Failed to publish: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}