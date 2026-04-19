package com.smartta.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.smartta.R;
import com.smartta.models.Question;
import com.smartta.models.Quiz;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class TakeQuizActivity extends AppCompatActivity {

    private static final String TAG = "TakeQuizActivity";

    private TextView tvQuizTitle, tvQuestionText, tvQuestionNumber, tvTimer;
    private RadioGroup radioGroup;
    private RadioButton rbOption1, rbOption2, rbOption3, rbOption4;
    private Button btnNext, btnSubmit;
    private ProgressBar progressBar;

    private Quiz quiz;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int[] userAnswers;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 1800000; // 30 minutes default

    private FirebaseFirestore firestore;
    private String quizId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_quiz);

        firestore = FirebaseFirestore.getInstance();

        // Get data from intent
        quizId = getIntent().getStringExtra("quiz_id");
        quiz = (Quiz) getIntent().getSerializableExtra("quiz");

        // Initialize views
        initViews();

        // Load quiz data
        if (quiz != null && quiz.getQuestions() != null && !quiz.getQuestions().isEmpty()) {
            // Quiz passed directly from intent
            questions = quiz.getQuestions();
            userAnswers = new int[questions.size()];
            for (int i = 0; i < userAnswers.length; i++) {
                userAnswers[i] = -1;
            }
            tvQuizTitle.setText(quiz.getTitle());
            displayQuestion();
            startTimer();
        } else if (quizId != null && !quizId.isEmpty()) {
            // Load quiz from Firestore
            loadQuizFromFirestore();
        } else {
            Toast.makeText(this, "No quiz data found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        tvQuizTitle = findViewById(R.id.tvQuizTitle);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvTimer = findViewById(R.id.tvTimer);
        radioGroup = findViewById(R.id.radioGroup);
        rbOption1 = findViewById(R.id.rbOption1);
        rbOption2 = findViewById(R.id.rbOption2);
        rbOption3 = findViewById(R.id.rbOption3);
        rbOption4 = findViewById(R.id.rbOption4);
        btnNext = findViewById(R.id.btnNext);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);

        // Set click listeners
        btnNext.setOnClickListener(v -> nextQuestion());
        btnSubmit.setOnClickListener(v -> submitQuiz());

        // Initial button visibility
        btnSubmit.setVisibility(View.GONE);
        btnNext.setVisibility(View.VISIBLE);
    }

    private void loadQuizFromFirestore() {
        showLoading(true);

        // First get quiz details
        firestore.collection("quizzes").document(quizId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        quiz = document.toObject(Quiz.class);
                        if (quiz != null) {
                            quiz.setId(document.getId());
                            tvQuizTitle.setText(quiz.getTitle());
                        }

                        // Then get questions
                        firestore.collection("quizzes").document(quizId)
                                .collection("questions")
                                .orderBy("order")
                                .get()
                                .addOnSuccessListener(queryDocuments -> {
                                    questions = new ArrayList<>();
                                    for (QueryDocumentSnapshot doc : queryDocuments) {
                                        Question q = new Question();

                                        // Handle both possible field names
                                        String questionText = doc.getString("text");
                                        if (questionText == null) {
                                            questionText = doc.getString("questionText");
                                        }
                                        q.setQuestionText(questionText);

                                        // Get options
                                        List<String> options = (List<String>) doc.get("options");
                                        q.setOptions(options);

                                        // Get correct answer
                                        Long correctAnswer = doc.getLong("correctAnswer");
                                        if (correctAnswer != null) {
                                            q.setCorrectAnswer(correctAnswer.intValue());
                                        } else {
                                            q.setCorrectAnswer(0);
                                        }

                                        questions.add(q);

                                        // Debug log
                                        Log.d(TAG, "Loaded question: " + q.getQuestionText());
                                        Log.d(TAG, "Options: " + q.getOptions());
                                    }

                                    if (quiz != null) {
                                        quiz.setQuestions(questions);
                                    }

                                    userAnswers = new int[questions.size()];
                                    for (int i = 0; i < userAnswers.length; i++) {
                                        userAnswers[i] = -1;
                                    }

                                    showLoading(false);
                                    displayQuestion();
                                    startTimer();
                                })
                                .addOnFailureListener(e -> {
                                    showLoading(false);
                                    Log.e(TAG, "Error loading questions", e);
                                    Toast.makeText(TakeQuizActivity.this,
                                            "Failed to load questions: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                    } else {
                        showLoading(false);
                        Toast.makeText(TakeQuizActivity.this, "Quiz not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Error loading quiz", e);
                    Toast.makeText(TakeQuizActivity.this,
                            "Failed to load quiz: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void displayQuestion() {
        if (questions == null || questions.isEmpty()) {
            Toast.makeText(this, "No questions available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (currentQuestionIndex >= questions.size()) {
            // All questions answered, submit automatically
            submitQuiz();
            return;
        }

        Question question = questions.get(currentQuestionIndex);

        // Display question text
        String questionText = question.getQuestionText();
        if (questionText != null && !questionText.isEmpty()) {
            tvQuestionText.setText(questionText);
        } else {
            tvQuestionText.setText("Question " + (currentQuestionIndex + 1));
        }

        // Display question number
        tvQuestionNumber.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());

        // Display options
        List<String> options = question.getOptions();
        if (options != null && options.size() >= 4) {
            rbOption1.setText(options.get(0));
            rbOption2.setText(options.get(1));
            rbOption3.setText(options.get(2));
            rbOption4.setText(options.get(3));
        } else {
            // Fallback options
            rbOption1.setText("Option A");
            rbOption2.setText("Option B");
            rbOption3.setText("Option C");
            rbOption4.setText("Option D");
        }

        // Restore previously selected answer
        if (userAnswers[currentQuestionIndex] != -1) {
            switch (userAnswers[currentQuestionIndex]) {
                case 0:
                    rbOption1.setChecked(true);
                    break;
                case 1:
                    rbOption2.setChecked(true);
                    break;
                case 2:
                    rbOption3.setChecked(true);
                    break;
                case 3:
                    rbOption4.setChecked(true);
                    break;
            }
        } else {
            radioGroup.clearCheck();
        }

        // Update button visibility
        if (currentQuestionIndex == questions.size() - 1) {
            btnNext.setVisibility(View.GONE);
            btnSubmit.setVisibility(View.VISIBLE);
        } else {
            btnNext.setVisibility(View.VISIBLE);
            btnSubmit.setVisibility(View.GONE);
        }
    }

    private void nextQuestion() {
        saveCurrentAnswer();

        if (currentQuestionIndex < questions.size() - 1) {
            currentQuestionIndex++;
            displayQuestion();
        }
    }

    private void saveCurrentAnswer() {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            // No answer selected, keep previous value
            return;
        }

        if (selectedId == rbOption1.getId()) {
            userAnswers[currentQuestionIndex] = 0;
        } else if (selectedId == rbOption2.getId()) {
            userAnswers[currentQuestionIndex] = 1;
        } else if (selectedId == rbOption3.getId()) {
            userAnswers[currentQuestionIndex] = 2;
        } else if (selectedId == rbOption4.getId()) {
            userAnswers[currentQuestionIndex] = 3;
        }
    }

    private void submitQuiz() {
        // Save the last answer
        saveCurrentAnswer();

        // Calculate score
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers[i] == questions.get(i).getCorrectAnswer()) {
                score++;
            }
        }

        int percentage = (score * 100) / questions.size();

        // Cancel timer
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        // Save result to Firestore (optional)
        saveQuizResult(score, percentage);

        // Go to result screen
        Intent intent = new Intent(TakeQuizActivity.this, QuizResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questions.size());
        intent.putExtra("percentage", percentage);
        intent.putExtra("quizTitle", quiz != null ? quiz.getTitle() : "Quiz");
        startActivity(intent);
        finish();
    }

    private void saveQuizResult(int score, int percentage) {
        // Optional: Save result to Firestore
        // You can implement this if needed
        Log.d(TAG, "Quiz completed - Score: " + score + "/" + questions.size() + " (" + percentage + "%)");
    }

    private void startTimer() {
        // Get time limit from quiz if available (default 30 minutes)
        long timeLimit = 1800000; // 30 minutes in milliseconds

        countDownTimer = new CountDownTimer(timeLimit, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerDisplay();
            }

            @Override
            public void onFinish() {
                // Time's up - auto submit
                Toast.makeText(TakeQuizActivity.this, "Time's up! Submitting quiz...", Toast.LENGTH_LONG).show();
                submitQuiz();
            }
        }.start();
    }

    private void updateTimerDisplay() {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeftInMillis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(timeLeftInMillis) % 60;

        String timeString = String.format("%02d:%02d", minutes, seconds);
        tvTimer.setText(timeString);
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        btnNext.setEnabled(!isLoading);
        btnSubmit.setEnabled(!isLoading);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    @Override
    public void onBackPressed() {
        // Confirm before going back
        if (questions != null && currentQuestionIndex < questions.size()) {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Exit Quiz");
            builder.setMessage("Are you sure you want to exit? Your progress will be lost.");
            builder.setPositiveButton("Exit", (dialog, which) -> {
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                finish();
            });
            builder.setNegativeButton("Continue", null);
            builder.show();
        } else {
            super.onBackPressed();
        }
    }
}