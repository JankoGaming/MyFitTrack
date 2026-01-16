package com.example.myfittrack;

public class Training {
    private int id;
    private String date;
    private int steps;

    public Training(int id, String date, int steps) {
        this.id = id;
        this.date = date;
        this.steps = steps;
    }

    public int getId() { return id; }
    public String getDate() { return date; }
    public int getSteps() { return steps; }
}
