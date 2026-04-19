package com.smartta.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.smartta.R;
import com.smartta.adapters.EventAdapter;
import com.smartta.models.CalendarEvent;
import com.smartta.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private RecyclerView rvEvents;
    private TextView tvSelectedDate, tvNoEvents;
    private Button btnAddEvent;

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private SessionManager sessionManager;
    private EventAdapter eventAdapter;
    private List<CalendarEvent> eventList;

    private long selectedDateMillis;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);
        dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());

        initViews();
        setupCalendar();
        setupClickListeners();

        selectedDateMillis = System.currentTimeMillis();
        updateSelectedDateText();
        loadEventsForDate(selectedDateMillis);
    }

    private void initViews() {
        calendarView = findViewById(R.id.calendarView);
        rvEvents = findViewById(R.id.rvEvents);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvNoEvents = findViewById(R.id.tvNoEvents);
        btnAddEvent = findViewById(R.id.btnAddEvent);

        eventList = new ArrayList<>();
        eventAdapter = new EventAdapter(this, eventList);
        rvEvents.setLayoutManager(new LinearLayoutManager(this));
        rvEvents.setAdapter(eventAdapter);
    }

    private void setupCalendar() {
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(year, month, dayOfMonth, 0, 0, 0);
            selectedDateMillis = cal.getTimeInMillis();
            updateSelectedDateText();
            loadEventsForDate(selectedDateMillis);
        });
    }

    private void setupClickListeners() {
        btnAddEvent.setOnClickListener(v -> showAddEventDialog());
    }

    private void updateSelectedDateText() {
        String dateString = dateFormat.format(new Date(selectedDateMillis));
        tvSelectedDate.setText(dateString);
    }

    private void loadEventsForDate(long dateMillis) {
        if (firebaseAuth.getCurrentUser() == null) {
            return;
        }

        String userId = firebaseAuth.getCurrentUser().getUid();
        String userRole = sessionManager.getUserRole();

        // Get start and end of day
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(dateMillis);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        long startOfDay = cal.getTimeInMillis();

        cal.set(java.util.Calendar.HOUR_OF_DAY, 23);
        cal.set(java.util.Calendar.MINUTE, 59);
        cal.set(java.util.Calendar.SECOND, 59);
        long endOfDay = cal.getTimeInMillis();

        firestore.collection("events")
                .whereEqualTo(userRole + "Id", userId)
                .whereGreaterThanOrEqualTo("date", startOfDay)
                .whereLessThanOrEqualTo("date", endOfDay)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    eventList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        CalendarEvent event = doc.toObject(CalendarEvent.class);
                        event.setId(doc.getId());
                        eventList.add(event);
                    }
                    eventAdapter.notifyDataSetChanged();

                    if (eventList.isEmpty()) {
                        tvNoEvents.setVisibility(View.VISIBLE);
                        rvEvents.setVisibility(View.GONE);
                    } else {
                        tvNoEvents.setVisibility(View.GONE);
                        rvEvents.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load events: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showAddEventDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_event, null);

        EditText etEventTitle = dialogView.findViewById(R.id.etEventTitle);
        EditText etEventTime = dialogView.findViewById(R.id.etEventTime);
        EditText etEventDescription = dialogView.findViewById(R.id.etEventDescription);

        builder.setTitle("Add Event")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String title = etEventTitle.getText().toString().trim();
                    String time = etEventTime.getText().toString().trim();
                    String description = etEventDescription.getText().toString().trim();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Event title is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    saveEventToFirestore(title, time, description);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveEventToFirestore(String title, String time, String description) {
        if (firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = firebaseAuth.getCurrentUser().getUid();
        String userRole = sessionManager.getUserRole();

        Map<String, Object> event = new HashMap<>();
        event.put("title", title);
        event.put("time", time);
        event.put("description", description);
        event.put("date", selectedDateMillis);
        event.put(userRole + "Id", userId);
        event.put(userRole + "Name", sessionManager.getUserName());
        event.put("createdAt", System.currentTimeMillis());

        firestore.collection("events").add(event)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(CalendarActivity.this, "Event added successfully", Toast.LENGTH_SHORT).show();
                    loadEventsForDate(selectedDateMillis);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(CalendarActivity.this, "Failed to add event: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}