package com.smartta.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.smartta.BuildConfig;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartta.BuildConfig;
import com.smartta.R;
import com.smartta.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SummaryGeneratorActivity extends AppCompatActivity {

    private EditText etLectureContent;
    private Button btnGenerateSummary, btnSaveSummary;
    private TextView tvSummaryResult;
    private ProgressBar progressBar;

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private SessionManager sessionManager;

    private String generatedSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary_generator);

        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etLectureContent = findViewById(R.id.etLectureContent);
        btnGenerateSummary = findViewById(R.id.btnGenerateSummary);
        btnSaveSummary = findViewById(R.id.btnSaveSummary);
        tvSummaryResult = findViewById(R.id.tvSummaryResult);
        progressBar = findViewById(R.id.progressBar);

        btnSaveSummary.setEnabled(false);
        tvSummaryResult.setVisibility(View.GONE);
    }

    private void setupClickListeners() {
        btnGenerateSummary.setOnClickListener(v -> generateSummary());
        btnSaveSummary.setOnClickListener(v -> saveSummaryToFirestore());
    }

    private void generateSummary() {
        String content = etLectureContent.getText().toString().trim();

        if (content.isEmpty()) {
            etLectureContent.setError("Please enter lecture content");
            return;
        }

        showLoading(true);

        new Thread(() -> {
            try {
                String prompt = "Summarize this lecture in 5 bullet points. Make it clear and concise:\n\n" + content +
                        "\n\nFormat as bullet points starting with • on each new line. Only output the bullet points, no extra text.";

                // Groq API endpoint
                URL url = new URL("https://api.groq.com/openai/v1/chat/completions");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + BuildConfig.GROQ_API_KEY);
                conn.setDoOutput(true);

                // Build request body
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", "llama-3.3-70b-versatile");
                requestBody.put("temperature", 0.5);
                requestBody.put("max_tokens", 500);

                JSONArray messages = new JSONArray();
                JSONObject systemMessage = new JSONObject();
                systemMessage.put("role", "system");
                systemMessage.put("content", "You are a helpful assistant that creates concise lecture summaries.");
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
                    String summary = jsonResponse
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");

                    runOnUiThread(() -> {
                        showLoading(false);
                        generatedSummary = summary;
                        tvSummaryResult.setText(generatedSummary);
                        tvSummaryResult.setVisibility(View.VISIBLE);
                        btnSaveSummary.setEnabled(true);
                    });
                } else {
                    String errorMsg = response.toString();
                    runOnUiThread(() -> {
                        showLoading(false);
                        Toast.makeText(SummaryGeneratorActivity.this,
                                "API Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        generateSampleSummary(content);
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(SummaryGeneratorActivity.this,
                            "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    generateSampleSummary(content);
                });
            }
        }).start();
    }

    private void generateSampleSummary(String content) {
        generatedSummary = "• This lecture covers key concepts in the subject area\n" +
                "• Important terminology and definitions are explained\n" +
                "• Practical examples demonstrate real-world applications\n" +
                "• Key takeaways include understanding core principles\n" +
                "• Next steps include reviewing practice problems";

        tvSummaryResult.setText(generatedSummary);
        tvSummaryResult.setVisibility(View.VISIBLE);
        btnSaveSummary.setEnabled(true);
        Toast.makeText(this, "Sample summary generated (API not connected)", Toast.LENGTH_SHORT).show();
    }

    private void saveSummaryToFirestore() {
        if (generatedSummary == null || generatedSummary.isEmpty()) {
            Toast.makeText(this, "No summary to save", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        Map<String, Object> summary = new HashMap<>();
        summary.put("content", generatedSummary);
        summary.put("instructorId", firebaseAuth.getCurrentUser().getUid());
        summary.put("instructorName", sessionManager.getUserName());
        summary.put("createdAt", System.currentTimeMillis());

        // Save first 100 chars of lecture content as reference
        String lecturePreview = etLectureContent.getText().toString();
        if (lecturePreview.length() > 100) {
            lecturePreview = lecturePreview.substring(0, 100) + "...";
        }
        summary.put("lecturePreview", lecturePreview);

        firestore.collection("summaries").add(summary)
                .addOnSuccessListener(documentReference -> {
                    showLoading(false);
                    Toast.makeText(SummaryGeneratorActivity.this,
                            "Summary saved successfully!",
                            Toast.LENGTH_SHORT).show();
                    btnSaveSummary.setEnabled(false);
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(SummaryGeneratorActivity.this,
                            "Failed to save: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnGenerateSummary.setEnabled(!isLoading);
        btnSaveSummary.setEnabled(!isLoading);
    }
}