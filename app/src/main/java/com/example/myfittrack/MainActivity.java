package com.example.myfittrack;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_POST_NOTIFICATIONS = 101;

    private TextView stepText, calorieText;
    private Button startButton, stopButton, resetButton, historyButton;

    private int stepCount = 0;
    private boolean isRunning = false;

    private Handler handler = new Handler();
    private Runnable stepRunnable;

    NotificationManagerCompat notificationManager;
    NotificationCompat.Builder builder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        stepText = findViewById(R.id.stepText);
        calorieText = findViewById(R.id.calorieText);
        startButton = findViewById(R.id.startButton);
        stopButton = findViewById(R.id.stopButton);
        resetButton = findViewById(R.id.resetButton);
        historyButton = findViewById(R.id.historyButton);

        // ✅ Notification channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "fittrack_channel",
                    "FitTrack Notifikacije",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        builder = new NotificationCompat.Builder(this, "fittrack_channel")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("FitTrack")
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        notificationManager = NotificationManagerCompat.from(this);

        // ✅ Runnable simulacija koraka
        stepRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    stepCount += 4; // svake sekunde +4 koraka
                    updateUI();
                    handler.postDelayed(this, 1000);
                }
            }
        };

        // ✅ Start
        startButton.setOnClickListener(v -> {
            if (!isRunning) {
                isRunning = true;
                handler.post(stepRunnable);
                sendNotification("Brojač pokrenut!");
            }
        });

        // ✅ Stop
        stopButton.setOnClickListener(v -> {
            isRunning = false;
        });

        // ✅ Reset (snimi u bazu i ugasi aplikaciju)
        resetButton.setOnClickListener(v -> {
            double calories = stepCount * 0.04;
            String today = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
            TrainingSession session = new TrainingSession(today, stepCount, calories);

            AppDatabase db = AppDatabase.getInstance(this);
            db.trainingSessionDao().insert(session);

            finishAffinity(); // ugasi aplikaciju
        });

        // ✅ History
        historyButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    private void updateUI() {
        stepText.setText("Koraci: " + stepCount);
        double calories = stepCount * 0.04;
        calorieText.setText("Kalorije: " + String.format("%.2f", calories));
    }

    private void sendNotification(String text) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(1, builder.setContentText(text).build());
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_POST_NOTIFICATIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendNotification("Dozvoljene notifikacije");
            } else {
                Log.d("FitTrack", "Korisnik je odbio notifikacije.");
            }
        }
    }
}
