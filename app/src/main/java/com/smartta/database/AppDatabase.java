package com.smartta.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.smartta.database.dao.LectureDao;
import com.smartta.database.dao.QuizDao;
import com.smartta.database.dao.SummaryDao;
import com.smartta.database.dao.UserDao;
import com.smartta.database.entities.LectureEntity;
import com.smartta.database.entities.QuizEntity;
import com.smartta.database.entities.SummaryEntity;
import com.smartta.database.entities.UserEntity;

@Database(entities = {UserEntity.class, QuizEntity.class, SummaryEntity.class, LectureEntity.class},
        version = 1,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract QuizDao quizDao();
    public abstract SummaryDao summaryDao();
    public abstract LectureDao lectureDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "smartta_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}