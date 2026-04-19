package com.smartta;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import com.google.firebase.FirebaseApp;
import com.smartta.database.AppDatabase;
import com.smartta.utils.SessionManager;

public class SmartTAApplication extends Application {

    private static SmartTAApplication instance;
    private AppDatabase database;
    private SessionManager sessionManager;

    public static final String CHANNEL_ID = "smartta_channel";
    public static final String CHANNEL_NAME = "SmartTA Notifications";

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // Initialize Firebase
        FirebaseApp.initializeApp(this);

        // Initialize Database
        database = AppDatabase.getInstance(this);

        // Initialize Session Manager
        sessionManager = new SessionManager(this);

        // Create Notification Channel
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("SmartTA Quiz and Assignment Notifications");
            channel.enableVibration(true);
            channel.enableLights(true);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static SmartTAApplication getInstance() {
        return instance;
    }

    public AppDatabase getDatabase() {
        return database;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }
}