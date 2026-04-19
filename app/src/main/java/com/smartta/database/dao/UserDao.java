package com.smartta.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartta.database.entities.UserEntity;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(UserEntity user);

    @Query("SELECT * FROM users WHERE uid = :userId")
    UserEntity getUserById(String userId);

    @Query("DELETE FROM users WHERE uid = :userId")
    void deleteUser(String userId);

    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();
}