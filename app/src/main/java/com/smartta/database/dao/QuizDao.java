package com.smartta.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartta.database.entities.QuizEntity;

import java.util.List;

@Dao
public interface QuizDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertQuiz(QuizEntity quiz);

    @Query("SELECT * FROM quizzes WHERE instructorId = :instructorId ORDER BY createdAt DESC")
    List<QuizEntity> getQuizzesByInstructor(String instructorId);

    @Query("SELECT * FROM quizzes WHERE published = 1 ORDER BY createdAt DESC")
    List<QuizEntity> getPublishedQuizzes();

    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    QuizEntity getQuizById(String quizId);

    @Query("UPDATE quizzes SET published = 1 WHERE id = :quizId")
    void publishQuiz(String quizId);

    @Query("DELETE FROM quizzes WHERE id = :quizId")
    void deleteQuiz(String quizId);
}