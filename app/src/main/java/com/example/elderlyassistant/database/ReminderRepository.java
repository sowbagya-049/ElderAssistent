package com.example.elderlyassistant.database;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import com.example.elderlyassistant.models.Reminder;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing reminders
 */
public class ReminderRepository {

    private static final String TAG = "ReminderRepo";
    private DatabaseHelper dbHelper;

    public ReminderRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * Save a new reminder
     */
    public long saveReminder(Reminder reminder) {
        long id = dbHelper.insertReminder(
                reminder.getTitle(),
                reminder.getMessage(),
                reminder.getTimeHour(),
                reminder.getTimeMinute(),
                reminder.getRepeatDays(),
                reminder.getNotificationId()
        );

        Log.d(TAG, "Reminder saved with ID: " + id);
        return id;
    }

    /**
     * Get all active reminders
     */
    public List<Reminder> getActiveReminders() {
        List<Reminder> reminderList = new ArrayList<>();
        Cursor cursor = dbHelper.getActiveReminders();

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    Reminder reminder = cursorToReminder(cursor);
                    reminderList.add(reminder);
                }

                Log.d(TAG, "Loaded " + reminderList.size() + " active reminders");
            } finally {
                cursor.close();
            }
        }

        return reminderList;
    }

    /**
     * Get reminder by ID
     */
    public Reminder getReminderById(int id) {
        List<Reminder> allReminders = getActiveReminders();

        for (Reminder reminder : allReminders) {
            if (reminder.getId() == id) {
                return reminder;
            }
        }

        return null;
    }

    /**
     * Update reminder status (active/inactive)
     */
    public boolean updateReminderStatus(int reminderId, boolean isActive) {
        int rowsUpdated = dbHelper.updateReminderStatus(reminderId, isActive);
        boolean success = rowsUpdated > 0;
        Log.d(TAG, "Reminder " + reminderId + " status updated: " + success);
        return success;
    }

    /**
     * Delete a reminder
     */
    public boolean deleteReminder(int reminderId) {
        int rowsDeleted = dbHelper.deleteReminder(reminderId);
        boolean success = rowsDeleted > 0;
        Log.d(TAG, "Reminder " + reminderId + " deleted: " + success);
        return success;
    }

    /**
     * Get reminders for a specific time (hour and minute)
     */
    public List<Reminder> getRemindersForTime(int hour, int minute) {
        List<Reminder> allReminders = getActiveReminders();
        List<Reminder> matchingReminders = new ArrayList<>();

        for (Reminder reminder : allReminders) {
            if (reminder.getTimeHour() == hour && reminder.getTimeMinute() == minute) {
                matchingReminders.add(reminder);
            }
        }

        return matchingReminders;
    }

    /**
     * Get count of active reminders
     */
    public int getActiveRemindersCount() {
        return getActiveReminders().size();
    }

    /**
     * Convert cursor to Reminder object
     */
    private Reminder cursorToReminder(Cursor cursor) {
        int idIndex = cursor.getColumnIndex(DatabaseHelper.COL_REM_ID);
        int titleIndex = cursor.getColumnIndex(DatabaseHelper.COL_TITLE);
        int messageIndex = cursor.getColumnIndex(DatabaseHelper.COL_MESSAGE);
        int hourIndex = cursor.getColumnIndex(DatabaseHelper.COL_TIME_HOUR);
        int minuteIndex = cursor.getColumnIndex(DatabaseHelper.COL_TIME_MINUTE);
        int repeatIndex = cursor.getColumnIndex(DatabaseHelper.COL_REPEAT_DAYS);
        int activeIndex = cursor.getColumnIndex(DatabaseHelper.COL_IS_ACTIVE);
        int createdIndex = cursor.getColumnIndex(DatabaseHelper.COL_CREATED_AT);
        int notificationIndex = cursor.getColumnIndex(DatabaseHelper.COL_NOTIFICATION_ID);

        return new Reminder(
                cursor.getInt(idIndex),
                cursor.getString(titleIndex),
                cursor.getString(messageIndex),
                cursor.getInt(hourIndex),
                cursor.getInt(minuteIndex),
                cursor.getString(repeatIndex),
                cursor.getInt(activeIndex) == 1,
                cursor.getString(createdIndex),
                cursor.getInt(notificationIndex)
        );
    }
}