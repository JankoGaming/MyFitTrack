package com.example.myfittrack;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TrainingAdapter adapter;
    private AppDatabase db; // Koristimo tvoju AppDatabase klasu
    private Button btnClearAll;
    private LineChart lineChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnClearAll = findViewById(R.id.btnClearAll);
        lineChart = findViewById(R.id.lineChart);

        // --- KLJUČNA IZMENA: KORISTI ISTU INSTANCU BAZE KAO MAINACTIVITY ---
        db = AppDatabase.getInstance(this);

        loadSessions();

        btnClearAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.trainingSessionDao().clearAll();
                loadSessions();
            }
        });
    }

    private void loadSessions() {
        // Učitavanje iz baze (može na glavnom threadu jer si stavio allowMainThreadQueries)
        List<TrainingSession> sessions = db.trainingSessionDao().getAll();

        adapter = new TrainingAdapter(sessions);
        recyclerView.setAdapter(adapter);

        showChart(sessions);
    }

    private void showChart(List<TrainingSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            lineChart.clear();
            return;
        }

        ArrayList<Entry> entries = new ArrayList<>();

        for (int i = 0; i < sessions.size(); i++) {
            // X osa je redni broj treninga, Y osa su koraci
            entries.add(new Entry(i, sessions.get(i).steps));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Koraci po treningu");
        // Koristim Android boje da ne puca ako tvoje nisu definisane
        dataSet.setColor(android.graphics.Color.BLUE);
        dataSet.setValueTextColor(android.graphics.Color.BLACK);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        Description description = new Description();
        description.setText("Napredak");
        lineChart.setDescription(description);

        lineChart.invalidate(); // osveži grafikon
    }
}