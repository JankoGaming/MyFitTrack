package com.example.myfittrack;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// Dodat Workout.class u listu entiteta
@Database(entities = {TrainingSession.class, Workout.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract TrainingSessionDao trainingSessionDao();
    public abstract WorkoutDao workoutDao(); // Dodat DAO pristup

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "fittrack_db" // OVO IME MORA BITI ISTO SVUDA
                    ).allowMainThreadQueries()
                    .fallbackToDestructiveMigration() // Dodato da ne puca ako menjas strukturu baze dok testiras
                    .build();
        }
        return instance;
    }
}