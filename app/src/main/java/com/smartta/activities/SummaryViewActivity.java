package com.smartta.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.smartta.R;
import com.smartta.adapters.SummaryListAdapter;
import com.smartta.models.Summary;

import java.util.ArrayList;
import java.util.List;

public class SummaryViewActivity extends AppCompatActivity {

    private RecyclerView rvSummaries;
    private TextView tvNoSummaries;
    private Button btnBack;

    private FirebaseFirestore firestore;
    private SummaryListAdapter adapter;
    private List<Summary> summaryList;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary_view);

        firestore = FirebaseFirestore.getInstance();

        initViews();
        setupClickListeners();
        loadSummaries();
    }

    private void initViews() {
        rvSummaries = findViewById(R.id.rvSummaries);
        tvNoSummaries = findViewById(R.id.tvNoSummaries);
        btnBack = findViewById(R.id.btnBack);

        summaryList = new ArrayList<>();
        adapter = new SummaryListAdapter(this, summaryList);
        rvSummaries.setLayoutManager(new LinearLayoutManager(this));
        rvSummaries.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadSummaries() {
        firestore.collection("summaries")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    summaryList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Summary summary = doc.toObject(Summary.class);
                        summary.setId(doc.getId());
                        summaryList.add(summary);
                    }
                    adapter.notifyDataSetChanged();

                    if (summaryList.isEmpty()) {
                        tvNoSummaries.setVisibility(android.view.View.VISIBLE);
                        rvSummaries.setVisibility(android.view.View.GONE);
                    } else {
                        tvNoSummaries.setVisibility(android.view.View.GONE);
                        rvSummaries.setVisibility(android.view.View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load summaries: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}