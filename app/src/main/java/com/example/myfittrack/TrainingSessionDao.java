package com.example.myfittrack;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TrainingSessionDao {

    @Insert
    void insert(TrainingSession session);

    @Query("SELECT * FROM training_sessions ORDER BY id DESC")
    List<TrainingSession> getAllSessions();

    @Query("SELECT * FROM training_sessions ORDER BY id DESC")
    List<TrainingSession> getAll();

    @Query("DELETE FROM training_sessions")
    void clearAll();

    @Query("DELETE FROM training_sessions WHERE id = :id")
    void deleteById(int id);


}
