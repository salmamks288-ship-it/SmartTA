package com.smartta.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartta.database.entities.LectureEntity;

import java.util.List;

@Dao
public interface LectureDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertLecture(LectureEntity lecture);

    @Query("SELECT * FROM lectures WHERE instructorId = :instructorId ORDER BY uploadedAt DESC")
    List<LectureEntity> getLecturesByInstructor(String instructorId);

    @Query("SELECT * FROM lectures WHERE id = :lectureId")
    LectureEntity getLectureById(String lectureId);

    @Query("UPDATE lectures SET transcribed = 1, transcriptText = :transcript WHERE id = :lectureId")
    void updateTranscript(String lectureId, String transcript);

    @Query("DELETE FROM lectures WHERE id = :lectureId")
    void deleteLecture(String lectureId);
}