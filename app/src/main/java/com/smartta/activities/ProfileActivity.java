package com.smartta.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartta.R;
import com.smartta.utils.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfile;
    private TextView tvName, tvEmail, tvRole, tvMemberSince;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        sessionManager = new SessionManager(this);

        initViews();
        loadUserProfile();
    }

    private void initViews() {
        ivProfile = findViewById(R.id.ivProfile);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvRole = findViewById(R.id.tvRole);
        tvMemberSince = findViewById(R.id.tvMemberSince);
    }

    private void loadUserProfile() {
        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user != null) {
            tvName.setText(sessionManager.getUserName() != null ? sessionManager.getUserName() : user.getDisplayName());
            tvEmail.setText(user.getEmail());

            String role = sessionManager.getUserRole();
            tvRole.setText(role != null ? role.substring(0, 1).toUpperCase() + role.substring(1) : "Student");

            if (user.getPhotoUrl() != null) {
                Glide.with(this)
                        .load(user.getPhotoUrl())
                        .circleCrop()
                        .into(ivProfile);
            }

            // Load member since from Firestore
            firestore.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            Long createdAt = document.getLong("createdAt");
                            if (createdAt != null) {
                                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault());
                                tvMemberSince.setText("Member since " + sdf.format(new java.util.Date(createdAt)));
                            }
                        }
                    });
        }
    }
}