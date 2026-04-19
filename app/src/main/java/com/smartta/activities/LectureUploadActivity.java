package com.smartta.activities;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;
import com.smartta.R;
import com.smartta.utils.SessionManager;

import java.util.HashMap;
import java.util.Map;

public class LectureUploadActivity extends AppCompatActivity {

    private static final int PICK_FILE_REQUEST = 1;

    private TextView tvFileName, tvFileSize;
    private Button btnSelectFile, btnUpload;
    private ProgressBar progressBar;

    private Uri selectedFileUri;
    private String fileName;
    private long fileSize;

    private FirebaseStorage storage;
    private StorageReference storageReference;
    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecture_upload);

        initFirebase();
        initViews();
        setupClickListeners();
    }

    private void initFirebase() {
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();
        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);
    }

    private void initViews() {
        tvFileName = findViewById(R.id.tvFileName);
        tvFileSize = findViewById(R.id.tvFileSize);
        btnSelectFile = findViewById(R.id.btnSelectFile);
        btnUpload = findViewById(R.id.btnUpload);
        progressBar = findViewById(R.id.progressBar);

        btnUpload.setEnabled(false);
    }

    private void setupClickListeners() {
        btnSelectFile.setOnClickListener(v -> checkPermissionAndPickFile());
        btnUpload.setOnClickListener(v -> uploadFile());
    }

    private void checkPermissionAndPickFile() {
        Dexter.withContext(this)
                .withPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                .withListener(new PermissionListener() {
                    @Override
                    public void onPermissionGranted(PermissionGrantedResponse response) {
                        pickFile();
                    }

                    @Override
                    public void onPermissionDenied(PermissionDeniedResponse response) {
                        Toast.makeText(LectureUploadActivity.this,
                                "Storage permission is required to upload files",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                })
                .check();
    }

    private void pickFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        String[] mimeTypes = {"audio/mpeg", "audio/mp4", "video/mp4", "application/pdf", "text/plain"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(Intent.createChooser(intent, "Select Lecture File"), PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedFileUri = data.getData();
            fileName = getFileName(selectedFileUri);
            fileSize = getFileSize(selectedFileUri);

            tvFileName.setText(fileName);
            tvFileSize.setText(formatFileSize(fileSize));
            btnUpload.setEnabled(true);
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    result = cursor.getString(nameIndex);
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private long getFileSize(Uri uri) {
        long size = 0;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                    size = cursor.getLong(sizeIndex);
                }
            }
        }
        return size;
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        int z = (63 - Long.numberOfLeadingZeros(size)) / 10;
        return String.format("%.1f %sB", (double) size / (1L << (z * 10)), " KMGTPE".charAt(z));
    }

    private void uploadFile() {
        if (selectedFileUri == null) return;

        showLoading(true);

        String userId = firebaseAuth.getCurrentUser().getUid();
        String lectureId = System.currentTimeMillis() + "_" + fileName;
        StorageReference fileReference = storageReference.child("lectures/" + userId + "/" + lectureId);

        fileReference.putFile(selectedFileUri)
                .addOnSuccessListener(taskSnapshot -> {
                    fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        saveLectureToFirestore(lectureId, fileName, uri.toString(), fileSize);
                    });
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(LectureUploadActivity.this,
                            "Upload failed: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                })
                .addOnProgressListener(snapshot -> {
                    double progress = (100.0 * snapshot.getBytesTransferred() / snapshot.getTotalByteCount());
                    progressBar.setProgress((int) progress);
                });
    }

    private void saveLectureToFirestore(String lectureId, String name, String downloadUrl, long size) {
        String userId = firebaseAuth.getCurrentUser().getUid();

        Map<String, Object> lecture = new HashMap<>();
        lecture.put("id", lectureId);
        lecture.put("name", name);
        lecture.put("url", downloadUrl);
        lecture.put("size", size);
        lecture.put("instructorId", userId);
        lecture.put("instructorName", sessionManager.getUserName());
        lecture.put("uploadedAt", System.currentTimeMillis());
        lecture.put("transcribed", false);

        firestore.collection("lectures").document(lectureId)
                .set(lecture)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Toast.makeText(LectureUploadActivity.this,
                            "Lecture uploaded successfully!",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(LectureUploadActivity.this,
                            "Failed to save lecture info: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSelectFile.setEnabled(!isLoading);
        btnUpload.setEnabled(!isLoading);
    }
}