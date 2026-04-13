package com.example.sqltest.model;

public class ExerciseSession {
    private int id;
    private int exercise_type_id;
    private String date;
    private String note;
    private String exercise_name;
    private String exercise_description;

    public ExerciseSession() {}

    public ExerciseSession(int id, int exercise_type_id, String date, String note, String exercise_name, String exercise_description) {
        this.id = id;
        this.exercise_type_id = exercise_type_id;
        this.date = date;
        this.note = note;
        this.exercise_name = exercise_name;
        this.exercise_description = exercise_description;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getExercise_type_id() {
        return exercise_type_id;
    }

    public void setExercise_type_id(int exercise_type_id) {
        this.exercise_type_id = exercise_type_id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getExercise_name() {
        return exercise_name;
    }

    public void setExercise_name(String exercise_name) {
        this.exercise_name = exercise_name;
    }

    public String getExercise_description() {
        return exercise_description;
    }

    public void setExercise_description(String exercise_description) {
        this.exercise_description = exercise_description;
    }
}