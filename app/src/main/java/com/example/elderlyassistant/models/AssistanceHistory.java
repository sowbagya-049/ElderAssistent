package com.example.elderlyassistant.models;

/**
 * Model class for assistance history records
 */
public class AssistanceHistory {

    private int id;
    private String taskName;
    private String commandSpoken;
    private int stepsCompleted;
    private boolean success;
    private String timestamp;
    private int durationSeconds;

    // Default constructor
    public AssistanceHistory() {
    }

    // Full constructor
    public AssistanceHistory(int id, String taskName, String commandSpoken,
                             int stepsCompleted, boolean success,
                             String timestamp, int durationSeconds) {
        this.id = id;
        this.taskName = taskName;
        this.commandSpoken = commandSpoken;
        this.stepsCompleted = stepsCompleted;
        this.success = success;
        this.timestamp = timestamp;
        this.durationSeconds = durationSeconds;
    }

    // Constructor without ID (for new records)
    public AssistanceHistory(String taskName, String commandSpoken,
                             int stepsCompleted, boolean success, int durationSeconds) {
        this.taskName = taskName;
        this.commandSpoken = commandSpoken;
        this.stepsCompleted = stepsCompleted;
        this.success = success;
        this.durationSeconds = durationSeconds;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getCommandSpoken() {
        return commandSpoken;
    }

    public void setCommandSpoken(String commandSpoken) {
        this.commandSpoken = commandSpoken;
    }

    public int getStepsCompleted() {
        return stepsCompleted;
    }

    public void setStepsCompleted(int stepsCompleted) {
        this.stepsCompleted = stepsCompleted;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    @Override
    public String toString() {
        return "AssistanceHistory{" +
                "id=" + id +
                ", taskName='" + taskName + '\'' +
                ", stepsCompleted=" + stepsCompleted +
                ", success=" + success +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }
}