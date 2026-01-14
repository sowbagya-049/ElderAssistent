package com.example.elderlyassistant.models;

/**
 * Model class for user preferences
 */
public class UserPreference {

    private int id;
    private float speechRate;
    private float voicePitch;
    private String languageCode;
    private boolean reminderEnabled;
    private boolean locationEnabled;
    private String createdAt;

    // Default constructor
    public UserPreference() {
        this.speechRate = 0.8f;
        this.voicePitch = 1.0f;
        this.languageCode = "en-US";
        this.reminderEnabled = true;
        this.locationEnabled = true;
    }

    // Full constructor
    public UserPreference(int id, float speechRate, float voicePitch,
                          String languageCode, boolean reminderEnabled,
                          boolean locationEnabled, String createdAt) {
        this.id = id;
        this.speechRate = speechRate;
        this.voicePitch = voicePitch;
        this.languageCode = languageCode;
        this.reminderEnabled = reminderEnabled;
        this.locationEnabled = locationEnabled;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public float getSpeechRate() {
        return speechRate;
    }

    public void setSpeechRate(float speechRate) {
        this.speechRate = speechRate;
    }

    public float getVoicePitch() {
        return voicePitch;
    }

    public void setVoicePitch(float voicePitch) {
        this.voicePitch = voicePitch;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    public boolean isReminderEnabled() {
        return reminderEnabled;
    }

    public void setReminderEnabled(boolean reminderEnabled) {
        this.reminderEnabled = reminderEnabled;
    }

    public boolean isLocationEnabled() {
        return locationEnabled;
    }

    public void setLocationEnabled(boolean locationEnabled) {
        this.locationEnabled = locationEnabled;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "UserPreference{" +
                "id=" + id +
                ", speechRate=" + speechRate +
                ", voicePitch=" + voicePitch +
                ", languageCode='" + languageCode + '\'' +
                ", reminderEnabled=" + reminderEnabled +
                ", locationEnabled=" + locationEnabled +
                '}';
    }
}