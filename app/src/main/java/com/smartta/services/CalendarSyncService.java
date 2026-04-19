package com.smartta.services;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.provider.CalendarContract;
import android.widget.Toast;

import java.util.TimeZone;

public class CalendarSyncService {

    private Context context;

    public CalendarSyncService(Context context) {
        this.context = context;
    }

    public boolean addEventToCalendar(String title, String description, long startTimeMillis, long endTimeMillis) {
        try {
            ContentValues values = new ContentValues();
            values.put(CalendarContract.Events.DTSTART, startTimeMillis);
            values.put(CalendarContract.Events.DTEND, endTimeMillis);
            values.put(CalendarContract.Events.TITLE, title);
            values.put(CalendarContract.Events.DESCRIPTION, description);
            values.put(CalendarContract.Events.CALENDAR_ID, getCalendarId());
            values.put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().getID());

            Uri uri = context.getContentResolver().insert(CalendarContract.Events.CONTENT_URI, values);
            return uri != null;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private long getCalendarId() {
        String[] projection = new String[]{
                CalendarContract.Calendars._ID,
                CalendarContract.Calendars.ACCOUNT_NAME,
                CalendarContract.Calendars.CALENDAR_DISPLAY_NAME
        };

        Uri uri = CalendarContract.Calendars.CONTENT_URI;
        try (android.database.Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getLong(cursor.getColumnIndex(CalendarContract.Calendars._ID));
            }
        }
        return -1;
    }
}