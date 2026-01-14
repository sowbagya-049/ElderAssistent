package com.example.elderlyassistant.models;

/**
 * Model class for reminders
 */
public class Reminder {

    private int id;
    private String title;
    private String message;
    private int timeHour;      // 0-23
    private int timeMinute;    // 0-59
    private String repeatDays; // JSON array: "[1,2,3,4,5]" for Mon-Fri
    private boolean isActive;
    private String createdAt;
    private int notificationId;

    // Default constructor
    public Reminder() {
        this.isActive = true;
    }

    // Full constructor
    public Reminder(int id, String title, String message, int timeHour,
                    int timeMinute, String repeatDays, boolean isActive,
                    String createdAt, int notificationId) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.timeHour = timeHour;
        this.timeMinute = timeMinute;
        this.repeatDays = repeatDays;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.notificationId = notificationId;
    }

    // Constructor without ID (for new reminders)
    public Reminder(String title, String message, int timeHour, int timeMinute,
                    String repeatDays, int notificationId) {
        this.title = title;
        this.message = message;
        this.timeHour = timeHour;
        this.timeMinute = timeMinute;
        this.repeatDays = repeatDays;
        this.notificationId = notificationId;
        this.isActive = true;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getTimeHour() {
        return timeHour;
    }

    public void setTimeHour(int timeHour) {
        this.timeHour = timeHour;
    }

    public int getTimeMinute() {
        return timeMinute;
    }

    public void setTimeMinute(int timeMinute) {
        this.timeMinute = timeMinute;
    }

    public String getRepeatDays() {
        return repeatDays;
    }

    public void setRepeatDays(String repeatDays) {
        this.repeatDays = repeatDays;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    /**
     * Get formatted time string (e.g., "09:30")
     */
    public String getFormattedTime() {
        return String.format("%02d:%02d", timeHour, timeMinute);
    }

    @Override
    public String toString() {
        return "Reminder{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", time=" + getFormattedTime() +
                ", isActive=" + isActive +
                '}';
    }
}