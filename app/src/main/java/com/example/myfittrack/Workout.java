package com.example.myfittrack;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Workout {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String type;
    public int durationMinutes;
    public int calories;
}
