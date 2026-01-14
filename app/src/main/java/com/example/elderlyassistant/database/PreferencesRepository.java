package com.example.elderlyassistant.database;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import com.example.elderlyassistant.models.UserPreference;

/**
 * Repository for managing user preferences
 * Provides a clean API over DatabaseHelper
 */
public class PreferencesRepository {

    private static final String TAG = "PreferencesRepo";
    private DatabaseHelper dbHelper;

    public PreferencesRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * Get user preferences (should be only one record)
     */
    public UserPreference getUserPreferences() {
        Cursor cursor = dbHelper.getUserPreferences();
        UserPreference preference = null;

        if (cursor != null && cursor.moveToFirst()) {
            try {
                int idIndex = cursor.getColumnIndex(DatabaseHelper.COL_PREF_ID);
                int speechRateIndex = cursor.getColumnIndex(DatabaseHelper.COL_SPEECH_RATE);
                int pitchIndex = cursor.getColumnIndex(DatabaseHelper.COL_VOICE_PITCH);
                int languageIndex = cursor.getColumnIndex(DatabaseHelper.COL_LANGUAGE);
                int reminderIndex = cursor.getColumnIndex(DatabaseHelper.COL_REMINDER_ENABLED);
                int locationIndex = cursor.getColumnIndex(DatabaseHelper.COL_LOCATION_ENABLED);
                int createdIndex = cursor.getColumnIndex(DatabaseHelper.COL_CREATED_AT);

                preference = new UserPreference(
                        cursor.getInt(idIndex),
                        cursor.getFloat(speechRateIndex),
                        cursor.getFloat(pitchIndex),
                        cursor.getString(languageIndex),
                        cursor.getInt(reminderIndex) == 1,
                        cursor.getInt(locationIndex) == 1,
                        cursor.getString(createdIndex)
                );

                Log.d(TAG, "Preferences loaded: " + preference.toString());
            } finally {
                cursor.close();
            }
        }

        return preference;
    }

    /**
     * Update user preferences
     */
    public boolean updatePreferences(UserPreference preference) {
        int rowsUpdated = dbHelper.updatePreferences(
                preference.getSpeechRate(),
                preference.getVoicePitch(),
                preference.isReminderEnabled(),
                preference.isLocationEnabled()
        );

        boolean success = rowsUpdated > 0;
        Log.d(TAG, "Preferences updated: " + success);
        return success;
    }

    /**
     * Update only speech rate
     */
    public boolean updateSpeechRate(float rate) {
        UserPreference current = getUserPreferences();
        if (current != null) {
            current.setSpeechRate(rate);
            return updatePreferences(current);
        }
        return false;
    }

    /**
     * Update only voice pitch
     */
    public boolean updateVoicePitch(float pitch) {
        UserPreference current = getUserPreferences();
        if (current != null) {
            current.setVoicePitch(pitch);
            return updatePreferences(current);
        }
        return false;
    }

    /**
     * Toggle reminder enabled/disabled
     */
    public boolean toggleReminders(boolean enabled) {
        UserPreference current = getUserPreferences();
        if (current != null) {
            current.setReminderEnabled(enabled);
            return updatePreferences(current);
        }
        return false;
    }

    /**
     * Toggle location tracking enabled/disabled
     */
    public boolean toggleLocationTracking(boolean enabled) {
        UserPreference current = getUserPreferences();
        if (current != null) {
            current.setLocationEnabled(enabled);
            return updatePreferences(current);
        }
        return false;
    }
}