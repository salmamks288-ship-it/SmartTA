package com.smartta.utils;

public class Constants {

    // Shared Preferences Keys
    public static final String PREF_NAME = "SmartTA_Prefs";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_ROLE = "user_role";

    // Firestore Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_QUIZZES = "quizzes";
    public static final String COLLECTION_QUESTIONS = "questions";
    public static final String COLLECTION_LECTURES = "lectures";
    public static final String COLLECTION_SUMMARIES = "summaries";
    public static final String COLLECTION_EVENTS = "events";
    public static final String COLLECTION_QUIZ_RESULTS = "quiz_results";

    // Storage Paths
    public static final String STORAGE_LECTURES = "lectures/";
    public static final String STORAGE_SUMMARIES = "summaries/";

    // Intent Extras
    public static final String EXTRA_QUIZ_ID = "quiz_id";
    public static final String EXTRA_QUIZ = "quiz";
    public static final String EXTRA_LECTURE_ID = "lecture_id";
    public static final String EXTRA_SUMMARY_ID = "summary_id";

    // API
    public static final String API_BASE_URL = "https://smartta-backend.onrender.com/api/";
    public static final int API_TIMEOUT_SECONDS = 60;

    // File Upload
    public static final int MAX_FILE_SIZE_MB = 50;
    public static final int PICK_FILE_REQUEST = 1001;

    // Quiz Defaults
    public static final int DEFAULT_QUIZ_QUESTIONS = 10;
    public static final int MAX_QUIZ_QUESTIONS = 50;

    // Notification
    public static final String NOTIFICATION_CHANNEL_ID = "smartta_channel";
    public static final String NOTIFICATION_CHANNEL_NAME = "SmartTA Notifications";
    public static final int NOTIFICATION_ID = 1000;
}