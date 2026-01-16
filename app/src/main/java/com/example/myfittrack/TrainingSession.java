package com.example.myfittrack;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "training_sessions")
public class TrainingSession {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String date; // datum treninga
    public int steps;
    public double calories;

    public TrainingSession(String date, int steps, double calories) {
        this.date = date;
        this.steps = steps;
        this.calories = calories;
    }
}
