package com.example.myfittrack;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private static final int REQUEST_CODE_POST_NOTIFICATIONS = 101;
    private static final int REQUEST_CODE_ACTIVITY_RECOGNITION = 102;

    private TextView stepText, calorieText, tvTimer; // Pretpostavljam da imas i timer textview negde?
    private Button startButton, stopButton, resetButton, historyButton;

    private int stepCount = 0;
    private boolean isRunning = false;

    // Timer za vreme (samo meri sekunde, ne dodaje korake)
    private Handler handler = new Handler();
    private long startTime = 0;
    private Runnable timerRunnable;

    // Senzor promenljive
    private SensorManager sensorManager;
    private Sensor stepSensor;
    private float initialStepCount = -1; // Pamti stanje senzora na pocetku treninga

    NotificationManagerCompat notificationManager;
    NotificationCompat.Builder builder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Povezivanje View-ova
        stepText = findViewById(R.id.stepText);
        calorieText = findViewById(R.id.calorieText);
        startButton = findViewById(R.id.startButton);
        stopButton = findViewById(R.id.stopButton);
        resetButton = findViewById(R.id.resetButton);
        historyButton = findViewById(R.id.historyButton);
        // Ako nemas Timer TextView u layoutu, ignorisi ovu liniju ili dodaj TextView u XML
        // tvTimer = findViewById(R.id.tvTimer);

        // --- INICIJALIZACIJA SENZORA ---
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null) {
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        } else {
            Toast.makeText(this, "Senzor koraka nije dostupan!", Toast.LENGTH_LONG).show();
        }

        // Provera dozvola
        checkPermissions();

        // --- NOTIFIKACIJE ---
        setupNotifications();

        // --- TIMER LOGIKA (Samo za prikaz vremena) ---
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    // Ovde mozes azurirati vreme na ekranu ako zelis
                    handler.postDelayed(this, 1000);
                }
            }
        };

        // --- DUGMADI ---
        startButton.setOnClickListener(v -> {
            if (!isRunning) {
                isRunning = true;
                initialStepCount = -1; // Resetujemo marker za senzor
                handler.post(timerRunnable);
                sendNotification("Trening pokrenut!");
                Toast.makeText(this, "Trening počeo! Hodaj da bi se brojali koraci.", Toast.LENGTH_SHORT).show();
            }
        });

        stopButton.setOnClickListener(v -> {
            isRunning = false;
            handler.removeCallbacks(timerRunnable);
        });

        resetButton.setOnClickListener(v -> {
            // Snimanje u bazu pre gašenja
            saveTrainingSession();
            finishAffinity(); // Gasi aplikaciju
        });

        historyButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    private void saveTrainingSession() {
        double calories = stepCount * 0.04;
        String today = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        // Koristimo Singleton instancu baze!
        AppDatabase db = AppDatabase.getInstance(this);

        TrainingSession session = new TrainingSession(today, stepCount, calories);
        db.trainingSessionDao().insert(session);

        Toast.makeText(this, "Trening sačuvan!", Toast.LENGTH_SHORT).show();
    }

    private void updateUI() {
        stepText.setText("Koraci: " + stepCount);
        double calories = stepCount * 0.04;
        calorieText.setText("Kalorije: " + String.format("%.2f", calories));
    }

    // --- SENZOR METODE ---

    @Override
    protected void onResume() {
        super.onResume();
        if (stepSensor != null) {
            sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Ako zelis da broji i u pozadini, zakomentarisi sledecu liniju:
        // sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (isRunning && event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            float totalStepsSinceReboot = event.values[0];

            if (initialStepCount == -1) {
                // Prvo očitavanje nakon klika na Start
                initialStepCount = totalStepsSinceReboot;
            }

            // Razlika između trenutnog stanja i početka treninga
            int currentSessionSteps = (int) (totalStepsSinceReboot - initialStepCount);

            // Dodajemo na eventualne prethodne korake ako smo pauzirali pa nastavili
            // (U ovoj jednostavnoj verziji resetujemo svaki put kad kliknemo start,
            // ali ovo je ispravan nacin za sesiju)
            if (currentSessionSteps < 0) currentSessionSteps = 0;

            stepCount = currentSessionSteps;
            updateUI();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Nije potrebno
    }

    // --- DOZVOLE I NOTIFIKACIJE ---

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                        REQUEST_CODE_ACTIVITY_RECOGNITION);
            }
        }
    }

    private void setupNotifications() {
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
    }

    private void sendNotification(String text) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            try {
                notificationManager.notify(1, builder.setContentText(text).build());
            } catch (SecurityException e) {
                Log.e("FitTrack", "Nema dozvole za notifikacije");
            }
        }
    }
}