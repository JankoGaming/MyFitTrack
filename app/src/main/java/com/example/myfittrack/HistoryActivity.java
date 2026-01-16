package com.example.myfittrack;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.myfittrack.AppDatabase;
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
    private AppDatabase db;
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

        db = Room.databaseBuilder(getApplicationContext(),
                        AppDatabase.class, "fittrack-db")
                .allowMainThreadQueries()
                .build();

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
        List<TrainingSession> sessions = db.trainingSessionDao().getAll();
        adapter = new TrainingAdapter(sessions);
        recyclerView.setAdapter(adapter);

        showChart(sessions);
    }

    private void showChart(List<TrainingSession> sessions) {
        ArrayList<Entry> entries = new ArrayList<>();

        for (int i = 0; i < sessions.size(); i++) {
            entries.add(new Entry(i, sessions.get(i).steps));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Koraci po treningu");
        dataSet.setColor(getResources().getColor(R.color.purple_700));
        dataSet.setValueTextColor(getResources().getColor(R.color.black));

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        Description description = new Description();
        description.setText("Napredak u koracima");
        lineChart.setDescription(description);

        lineChart.invalidate(); // osveži grafikon
    }
}
