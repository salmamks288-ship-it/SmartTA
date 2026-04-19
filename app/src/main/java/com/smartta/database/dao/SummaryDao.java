package com.smartta.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartta.database.entities.SummaryEntity;

import java.util.List;

@Dao
public interface SummaryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSummary(SummaryEntity summary);

    @Query("SELECT * FROM summaries ORDER BY createdAt DESC")
    List<SummaryEntity> getAllSummaries();

    @Query("SELECT * FROM summaries WHERE instructorId = :instructorId ORDER BY createdAt DESC")
    List<SummaryEntity> getSummariesByInstructor(String instructorId);

    @Query("SELECT * FROM summaries WHERE id = :summaryId")
    SummaryEntity getSummaryById(String summaryId);

    @Query("DELETE FROM summaries WHERE id = :summaryId")
    void deleteSummary(String summaryId);
}