package com.example.sqltest.model;

public class ExerciseRepetition {
    private int repetitions_id;
    private int session_id;
    private int rep_number;
    private String assessment;
    private float speed;

    public ExerciseRepetition() {}

    public ExerciseRepetition(int repetitions_id, int session_id, int rep_number, String assessment, float speed) {
        this.repetitions_id = repetitions_id;
        this.session_id = session_id;
        this.rep_number = rep_number;
        this.assessment = assessment;
        this.speed = speed;
    }

    // Getters and Setters
    public int getRepetitions_id() {
        return repetitions_id;
    }

    public void setRepetitions_id(int repetitions_id) {
        this.repetitions_id = repetitions_id;
    }

    public int getSession_id() {
        return session_id;
    }

    public void setSession_id(int session_id) {
        this.session_id = session_id;
    }

    public int getRep_number() {
        return rep_number;
    }

    public void setRep_number(int rep_number) {
        this.rep_number = rep_number;
    }

    public String getAssessment() {
        return assessment;
    }

    public void setAssessment(String assessment) {
        this.assessment = assessment;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }
}