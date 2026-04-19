package com.smartta.activities;
import com.smartta.BuildConfig;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartta.BuildConfig;
import com.smartta.R;
import com.smartta.models.Question;
import com.smartta.models.Quiz;
import com.smartta.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class QuizGeneratorActivity extends AppCompatActivity {

    private EditText etLectureContent, etQuizTitle;
    private Spinner spinnerDifficulty, spinnerNumQuestions;
    private Button btnGenerateQuiz, btnSaveQuiz;
    private ProgressBar progressBar;

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private SessionManager sessionManager;

    private Quiz generatedQuiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_generator);

        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);

        initViews();
        setupSpinners();
        setupClickListeners();
    }

    private void initViews() {
        etLectureContent = findViewById(R.id.etLectureContent);
        etQuizTitle = findViewById(R.id.etQuizTitle);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        spinnerNumQuestions = findViewById(R.id.spinnerNumQuestions);
        btnGenerateQuiz = findViewById(R.id.btnGenerateQuiz);
        btnSaveQuiz = findViewById(R.id.btnSaveQuiz);
        progressBar = findViewById(R.id.progressBar);

        btnSaveQuiz.setEnabled(false);
    }

    private void setupSpinners() {
        String[] difficulties = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> difficultyAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, difficulties);
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(difficultyAdapter);

        String[] numQuestions = {"5", "10", "15", "20"};
        ArrayAdapter<String> numAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, numQuestions);
        numAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNumQuestions.setAdapter(numAdapter);
    }

    private void setupClickListeners() {
        btnGenerateQuiz.setOnClickListener(v -> generateQuiz());
        btnSaveQuiz.setOnClickListener(v -> saveQuizToFirestore());
    }

    private void generateQuiz() {
        String content = etLectureContent.getText().toString().trim();
        String title = etQuizTitle.getText().toString().trim();
        String difficulty = spinnerDifficulty.getSelectedItem().toString();
        int numQuestions = Integer.parseInt(spinnerNumQuestions.getSelectedItem().toString());

        if (title.isEmpty()) {
            etQuizTitle.setError("Quiz title is required");
            return;
        }

        if (content.isEmpty()) {
            etLectureContent.setError("Please enter lecture content");
            return;
        }

        showLoading(true);

        new Thread(() -> {
            try {
                String prompt = "Generate a " + difficulty.toLowerCase() + " difficulty quiz with " + numQuestions +
                        " multiple choice questions based on this lecture:\n\n" + content +
                        "\n\nFormat each question exactly like this:\n" +
                        "Q: [question text]\n" +
                        "A) [option 1]\n" +
                        "B) [option 2]\n" +
                        "C) [option 3]\n" +
                        "D) [option 4]\n" +
                        "Correct: [letter]\n\n" +
                        "Separate each question with '---'\n\n" +
                        "Only output the questions in the specified format, no extra text.";

                // Groq API endpoint
                URL url = new URL("https://api.groq.com/openai/v1/chat/completions");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + BuildConfig.GROQ_API_KEY);
                conn.setDoOutput(true);

                // Build request body for Groq
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", "llama-3.3-70b-versatile");
                requestBody.put("temperature", 0.7);
                requestBody.put("max_tokens", 2000);

                JSONArray messages = new JSONArray();
                JSONObject systemMessage = new JSONObject();
                systemMessage.put("role", "system");
                systemMessage.put("content", "You are a helpful assistant that creates educational quizzes.");
                messages.put(systemMessage);

                JSONObject userMessage = new JSONObject();
                userMessage.put("role", "user");
                userMessage.put("content", prompt);
                messages.put(userMessage);

                requestBody.put("messages", messages);

                // Send request
                OutputStream os = conn.getOutputStream();
                os.write(requestBody.toString().getBytes());
                os.flush();
                os.close();

                // Read response
                int responseCode = conn.getResponseCode();
                BufferedReader br;
                if (responseCode == 200) {
                    br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                } else {
                    br = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();

                if (responseCode == 200) {
                    // Parse Groq response
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    String quizText = jsonResponse
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");

                    List<Question> questions = parseQuestionsFromText(quizText);

                    runOnUiThread(() -> {
                        showLoading(false);
                        if (questions.isEmpty()) {
                            Toast.makeText(this, "Failed to parse quiz. Using sample.", Toast.LENGTH_SHORT).show();
                            generateSampleQuiz(title, difficulty, numQuestions);
                        } else {
                            generatedQuiz = new Quiz();
                            generatedQuiz.setTitle(title);
                            generatedQuiz.setDifficulty(difficulty);
                            generatedQuiz.setQuestions(questions);
                            generatedQuiz.setInstructorId(firebaseAuth.getCurrentUser().getUid());
                            generatedQuiz.setInstructorName(sessionManager.getUserName());
                            generatedQuiz.setCreatedAt(System.currentTimeMillis());
                            generatedQuiz.setPublished(false);

                            Intent intent = new Intent(QuizGeneratorActivity.this, QuizPreviewActivity.class);
                            intent.putExtra("quiz", generatedQuiz);
                            startActivity(intent);
                        }
                    });
                } else {
                    String errorMsg = response.toString();
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(this, "API Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        generateSampleQuiz(title, difficulty, numQuestions);
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    generateSampleQuiz(title, difficulty, numQuestions);
                });
            }
        }).start();
    }

    private List<Question> parseQuestionsFromText(String text) {
        List<Question> questions = new ArrayList<>();
        String[] questionBlocks = text.split("---");

        for (String block : questionBlocks) {
            Question question = new Question();
            List<String> options = new ArrayList<>();
            String[] lines = block.trim().split("\n");

            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("Q:")) {
                    question.setQuestionText(line.substring(2).trim());
                } else if (line.startsWith("A)")) {
                    options.add(line.substring(2).trim());
                } else if (line.startsWith("B)")) {
                    options.add(line.substring(2).trim());
                } else if (line.startsWith("C)")) {
                    options.add(line.substring(2).trim());
                } else if (line.startsWith("D)")) {
                    options.add(line.substring(2).trim());
                } else if (line.startsWith("Correct:")) {
                    String correctLetter = line.substring(8).trim();
                    int correctIndex = -1;
                    switch (correctLetter) {
                        case "A": correctIndex = 0; break;
                        case "B": correctIndex = 1; break;
                        case "C": correctIndex = 2; break;
                        case "D": correctIndex = 3; break;
                    }
                    question.setCorrectAnswer(correctIndex);
                }
            }
            question.setOptions(options);
            if (question.getQuestionText() != null && !options.isEmpty()) {
                questions.add(question);
            }
        }
        return questions;
    }

    private void generateSampleQuiz(String title, String difficulty, int numQuestions) {
        List<Question> questions = new ArrayList<>();
        for (int i = 1; i <= Math.min(numQuestions, 5); i++) {
            Question q = new Question();
            q.setQuestionText("Sample Question " + i + ": What is the main topic?");
            List<String> options = new ArrayList<>();
            options.add("Option A");
            options.add("Option B");
            options.add("Option C");
            options.add("Option D");
            q.setOptions(options);
            q.setCorrectAnswer(0);
            questions.add(q);
        }

        generatedQuiz = new Quiz();
        generatedQuiz.setTitle(title);
        generatedQuiz.setDifficulty(difficulty);
        generatedQuiz.setQuestions(questions);
        generatedQuiz.setInstructorId(firebaseAuth.getCurrentUser().getUid());
        generatedQuiz.setInstructorName(sessionManager.getUserName());
        generatedQuiz.setCreatedAt(System.currentTimeMillis());
        generatedQuiz.setPublished(false);

        Intent intent = new Intent(QuizGeneratorActivity.this, QuizPreviewActivity.class);
        intent.putExtra("quiz", generatedQuiz);
        startActivity(intent);
    }

    private void saveQuizToFirestore() {
        if (generatedQuiz == null) return;

        showLoading(true);
        String quizId = firestore.collection("quizzes").document().getId();

        java.util.Map<String, Object> quizMap = new java.util.HashMap<>();
        quizMap.put("id", quizId);
        quizMap.put("title", generatedQuiz.getTitle());
        quizMap.put("difficulty", generatedQuiz.getDifficulty());
        quizMap.put("instructorId", generatedQuiz.getInstructorId());
        quizMap.put("instructorName", generatedQuiz.getInstructorName());
        quizMap.put("createdAt", generatedQuiz.getCreatedAt());
        quizMap.put("published", false);

        firestore.collection("quizzes").document(quizId)
                .set(quizMap)
                .addOnSuccessListener(aVoid -> {
                    for (int i = 0; i < generatedQuiz.getQuestions().size(); i++) {
                        Question q = generatedQuiz.getQuestions().get(i);
                        java.util.Map<String, Object> qMap = new java.util.HashMap<>();
                        qMap.put("text", q.getQuestionText());
                        qMap.put("options", q.getOptions());
                        qMap.put("correctAnswer", q.getCorrectAnswer());
                        qMap.put("order", i);
                        firestore.collection("quizzes").document(quizId)
                                .collection("questions").document(String.valueOf(i)).set(qMap);
                    }
                    showLoading(false);
                    Toast.makeText(this, "Quiz saved!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnGenerateQuiz.setEnabled(!isLoading);
        btnSaveQuiz.setEnabled(!isLoading);
    }
}