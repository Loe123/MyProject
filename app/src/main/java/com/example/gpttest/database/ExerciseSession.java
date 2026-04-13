package com.example.gpttest.database;

public class ExerciseSession {
    private int id;
    private int exerciseTypeId;
    private String date;
    private String note;
    private String exerciseName;
    private String exerciseDescription;

    public ExerciseSession() {}

    public ExerciseSession(int id, int exerciseTypeId, String date, String note) {
        this.id = id;
        this.exerciseTypeId = exerciseTypeId;
        this.date = date;
        this.note = note;
    }

    // Getter 和 Setter 方法
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getExerciseTypeId() {
        return exerciseTypeId;
    }

    public void setExerciseTypeId(int exerciseTypeId) {
        this.exerciseTypeId = exerciseTypeId;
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

    public String getExerciseName() {
        return exerciseName;
    }

    public void setExerciseName(String exerciseName) {
        this.exerciseName = exerciseName;
    }

    public String getExerciseDescription() {
        return exerciseDescription;
    }

    public void setExerciseDescription(String exerciseDescription) {
        this.exerciseDescription = exerciseDescription;
    }

    @Override
    public String toString() {
        return exerciseName + " - " + date + (note != null && !note.isEmpty() ? " (" + note + ")" : "");
    }
}