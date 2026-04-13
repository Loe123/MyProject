package com.example.gpttest.database;

public class ExerciseRepetition {
    private int repetitionsId;
    private int sessionId;
    private int repNumber;
    private String assessment;
    private float speed;

    public ExerciseRepetition() {}

    public ExerciseRepetition(int repetitionsId, int sessionId, int repNumber, String assessment, float speed) {
        this.repetitionsId = repetitionsId;
        this.sessionId = sessionId;
        this.repNumber = repNumber;
        this.assessment = assessment;
        this.speed = speed;
    }

    // Getter 和 Setter 方法
    public int getRepetitionsId() {
        return repetitionsId;
    }

    public void setRepetitionsId(int repetitionsId) {
        this.repetitionsId = repetitionsId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getRepNumber() {
        return repNumber;
    }

    public void setRepNumber(int repNumber) {
        this.repNumber = repNumber;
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

    @Override
    public String toString() {
        return "第 " + repNumber + " 次 - " + assessment + " (速度: " + speed + "s)";
    }
}