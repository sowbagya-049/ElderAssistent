package com.example.elderlyassistant.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

/**
 * SQLite Database Helper for Elderly Assistant App
 * Manages all local data storage including preferences, history, and reminders
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    // Database Configuration
    private static final String DATABASE_NAME = "elderly_assistant.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    public static final String TABLE_PREFERENCES = "user_preferences";
    public static final String TABLE_HISTORY = "assistance_history";
    public static final String TABLE_REMINDERS = "reminders";
    public static final String TABLE_GEOFENCES = "geofence_locations";

    // User Preferences Columns
    public static final String COL_PREF_ID = "id";
    public static final String COL_SPEECH_RATE = "speech_rate";
    public static final String COL_VOICE_PITCH = "voice_pitch";
    public static final String COL_LANGUAGE = "language_code";
    public static final String COL_REMINDER_ENABLED = "reminder_enabled";
    public static final String COL_LOCATION_ENABLED = "location_tracking_enabled";
    public static final String COL_CREATED_AT = "created_at";

    // Assistance History Columns
    public static final String COL_HIST_ID = "id";
    public static final String COL_TASK_NAME = "task_name";
    public static final String COL_COMMAND_SPOKEN = "command_spoken";
    public static final String COL_STEPS_COMPLETED = "steps_completed";
    public static final String COL_SUCCESS = "success";
    public static final String COL_TIMESTAMP = "timestamp";
    public static final String COL_DURATION = "duration_seconds";

    // Reminders Columns
    public static final String COL_REM_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_MESSAGE = "message";
    public static final String COL_TIME_HOUR = "time_hour";
    public static final String COL_TIME_MINUTE = "time_minute";
    public static final String COL_REPEAT_DAYS = "repeat_days";
    public static final String COL_IS_ACTIVE = "is_active";
    public static final String COL_NOTIFICATION_ID = "notification_id";

    // Geofence Columns
    public static final String COL_GEO_ID = "id";
    public static final String COL_LOCATION_TYPE = "location_type";
    public static final String COL_NAME = "name";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_RADIUS = "radius_meters";
    public static final String COL_GEO_MESSAGE = "message";

    // Singleton instance
    private static DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Get singleton instance of DatabaseHelper
     */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Creating database tables...");

        // Create User Preferences Table
        String createPreferencesTable = "CREATE TABLE " + TABLE_PREFERENCES + " ("
                + COL_PREF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SPEECH_RATE + " REAL DEFAULT 0.8, "
                + COL_VOICE_PITCH + " REAL DEFAULT 1.0, "
                + COL_LANGUAGE + " TEXT DEFAULT 'en-US', "
                + COL_REMINDER_ENABLED + " INTEGER DEFAULT 1, "
                + COL_LOCATION_ENABLED + " INTEGER DEFAULT 1, "
                + COL_CREATED_AT + " TEXT DEFAULT CURRENT_TIMESTAMP"
                + ")";

        // Create Assistance History Table
        String createHistoryTable = "CREATE TABLE " + TABLE_HISTORY + " ("
                + COL_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TASK_NAME + " TEXT NOT NULL, "
                + COL_COMMAND_SPOKEN + " TEXT, "
                + COL_STEPS_COMPLETED + " INTEGER DEFAULT 0, "
                + COL_SUCCESS + " INTEGER DEFAULT 0, "
                + COL_TIMESTAMP + " TEXT DEFAULT CURRENT_TIMESTAMP, "
                + COL_DURATION + " INTEGER DEFAULT 0"
                + ")";

        // Create Reminders Table
        String createRemindersTable = "CREATE TABLE " + TABLE_REMINDERS + " ("
                + COL_REM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_MESSAGE + " TEXT, "
                + COL_TIME_HOUR + " INTEGER NOT NULL, "
                + COL_TIME_MINUTE + " INTEGER NOT NULL, "
                + COL_REPEAT_DAYS + " TEXT, "
                + COL_IS_ACTIVE + " INTEGER DEFAULT 1, "
                + COL_CREATED_AT + " TEXT DEFAULT CURRENT_TIMESTAMP, "
                + COL_NOTIFICATION_ID + " INTEGER UNIQUE"
                + ")";

        // Create Geofence Locations Table
        String createGeofencesTable = "CREATE TABLE " + TABLE_GEOFENCES + " ("
                + COL_GEO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_LOCATION_TYPE + " TEXT NOT NULL, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_LATITUDE + " REAL NOT NULL, "
                + COL_LONGITUDE + " REAL NOT NULL, "
                + COL_RADIUS + " REAL DEFAULT 200.0, "
                + COL_GEO_MESSAGE + " TEXT, "
                + COL_IS_ACTIVE + " INTEGER DEFAULT 1, "
                + COL_CREATED_AT + " TEXT DEFAULT CURRENT_TIMESTAMP"
                + ")";

        db.execSQL(createPreferencesTable);
        db.execSQL(createHistoryTable);
        db.execSQL(createRemindersTable);
        db.execSQL(createGeofencesTable);

        // Insert default preferences
        insertDefaultPreferences(db);

        Log.d(TAG, "Database tables created successfully");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);

        // Drop old tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PREFERENCES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REMINDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GEOFENCES);

        // Recreate tables
        onCreate(db);
    }

    /**
     * Insert default user preferences on first launch
     */
    private void insertDefaultPreferences(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COL_SPEECH_RATE, 0.8); // Slower speech for elderly
        values.put(COL_VOICE_PITCH, 1.0); // Normal pitch
        values.put(COL_LANGUAGE, "en-US");
        values.put(COL_REMINDER_ENABLED, 1);
        values.put(COL_LOCATION_ENABLED, 1);

        db.insert(TABLE_PREFERENCES, null, values);
        Log.d(TAG, "Default preferences inserted");
    }

    // ==================== CRUD Operations ====================

    /**
     * Insert assistance history record
     */
    public long insertHistory(String taskName, String commandSpoken,
                              int stepsCompleted, boolean success, int durationSeconds) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_TASK_NAME, taskName);
        values.put(COL_COMMAND_SPOKEN, commandSpoken);
        values.put(COL_STEPS_COMPLETED, stepsCompleted);
        values.put(COL_SUCCESS, success ? 1 : 0);
        values.put(COL_DURATION, durationSeconds);

        long id = db.insert(TABLE_HISTORY, null, values);
        Log.d(TAG, "History inserted: " + taskName + " (ID: " + id + ")");
        return id;
    }

    /**
     * Get all assistance history (most recent first)
     */
    public Cursor getAllHistory() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_HISTORY, null, null, null, null, null,
                COL_TIMESTAMP + " DESC");
    }

    /**
     * Insert a new reminder
     */
    public long insertReminder(String title, String message, int hour, int minute,
                               String repeatDays, int notificationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_TITLE, title);
        values.put(COL_MESSAGE, message);
        values.put(COL_TIME_HOUR, hour);
        values.put(COL_TIME_MINUTE, minute);
        values.put(COL_REPEAT_DAYS, repeatDays);
        values.put(COL_IS_ACTIVE, 1);
        values.put(COL_NOTIFICATION_ID, notificationId);

        long id = db.insert(TABLE_REMINDERS, null, values);
        Log.d(TAG, "Reminder inserted: " + title + " (ID: " + id + ")");
        return id;
    }

    /**
     * Get all active reminders
     */
    public Cursor getActiveReminders() {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_IS_ACTIVE + " = ?";
        String[] selectionArgs = {"1"};
        return db.query(TABLE_REMINDERS, null, selection, selectionArgs,
                null, null, COL_TIME_HOUR + ", " + COL_TIME_MINUTE);
    }

    /**
     * Update reminder active status
     */
    public int updateReminderStatus(long reminderId, boolean isActive) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_ACTIVE, isActive ? 1 : 0);

        String whereClause = COL_REM_ID + " = ?";
        String[] whereArgs = {String.valueOf(reminderId)};

        return db.update(TABLE_REMINDERS, values, whereClause, whereArgs);
    }

    /**
     * Delete a reminder
     */
    public int deleteReminder(long reminderId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COL_REM_ID + " = ?";
        String[] whereArgs = {String.valueOf(reminderId)};
        return db.delete(TABLE_REMINDERS, whereClause, whereArgs);
    }

    /**
     * Insert a geofence location
     */
    public long insertGeofence(String locationType, String name, double lat,
                               double lng, double radius, String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_LOCATION_TYPE, locationType);
        values.put(COL_NAME, name);
        values.put(COL_LATITUDE, lat);
        values.put(COL_LONGITUDE, lng);
        values.put(COL_RADIUS, radius);
        values.put(COL_GEO_MESSAGE, message);
        values.put(COL_IS_ACTIVE, 1);

        long id = db.insert(TABLE_GEOFENCES, null, values);
        Log.d(TAG, "Geofence inserted: " + name + " (ID: " + id + ")");
        return id;
    }

    /**
     * Get all active geofences
     */
    public Cursor getActiveGeofences() {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_IS_ACTIVE + " = ?";
        String[] selectionArgs = {"1"};
        return db.query(TABLE_GEOFENCES, null, selection, selectionArgs,
                null, null, null);
    }

    /**
     * Get user preferences (should only be one row)
     */
    public Cursor getUserPreferences() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PREFERENCES, null, null, null, null, null, null);
    }

    /**
     * Update user preferences
     */
    public int updatePreferences(float speechRate, float voicePitch,
                                 boolean reminderEnabled, boolean locationEnabled) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_SPEECH_RATE, speechRate);
        values.put(COL_VOICE_PITCH, voicePitch);
        values.put(COL_REMINDER_ENABLED, reminderEnabled ? 1 : 0);
        values.put(COL_LOCATION_ENABLED, locationEnabled ? 1 : 0);

        // Update the first (and should be only) row
        String whereClause = COL_PREF_ID + " = ?";
        String[] whereArgs = {"1"};

        return db.update(TABLE_PREFERENCES, values, whereClause, whereArgs);
    }

    /**
     * Clear all history records
     */
    public void clearHistory() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HISTORY, null, null);
        Log.d(TAG, "All history cleared");
    }
}