package com.example.moodtrackerv1;

public class MoodRecord {
    private int id;
    private String mood;
    private String note;
    private String date;

    public MoodRecord(int id, String mood, String note, String date) {
        this.id = id;
        this.mood = mood;
        this.note = note;
        this.date = date;
    }

    public int getId() { return id; }
    public String getMood() { return mood; }
    public String getNote() { return note; }
    public String getDate() { return date; }
}
