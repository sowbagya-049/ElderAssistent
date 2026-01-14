package com.example.elderlyassistant.database;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import com.example.elderlyassistant.models.AssistanceHistory;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing assistance history
 */
public class HistoryRepository {

    private static final String TAG = "HistoryRepo";
    private DatabaseHelper dbHelper;

    public HistoryRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * Save a new history record
     */
    public long saveHistory(AssistanceHistory history) {
        long id = dbHelper.insertHistory(
                history.getTaskName(),
                history.getCommandSpoken(),
                history.getStepsCompleted(),
                history.isSuccess(),
                history.getDurationSeconds()
        );

        Log.d(TAG, "History saved with ID: " + id);
        return id;
    }

    /**
     * Get all history records
     */
    public List<AssistanceHistory> getAllHistory() {
        List<AssistanceHistory> historyList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllHistory();

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    int idIndex = cursor.getColumnIndex(DatabaseHelper.COL_HIST_ID);
                    int taskIndex = cursor.getColumnIndex(DatabaseHelper.COL_TASK_NAME);
                    int commandIndex = cursor.getColumnIndex(DatabaseHelper.COL_COMMAND_SPOKEN);
                    int stepsIndex = cursor.getColumnIndex(DatabaseHelper.COL_STEPS_COMPLETED);
                    int successIndex = cursor.getColumnIndex(DatabaseHelper.COL_SUCCESS);
                    int timestampIndex = cursor.getColumnIndex(DatabaseHelper.COL_TIMESTAMP);
                    int durationIndex = cursor.getColumnIndex(DatabaseHelper.COL_DURATION);

                    AssistanceHistory history = new AssistanceHistory(
                            cursor.getInt(idIndex),
                            cursor.getString(taskIndex),
                            cursor.getString(commandIndex),
                            cursor.getInt(stepsIndex),
                            cursor.getInt(successIndex) == 1,
                            cursor.getString(timestampIndex),
                            cursor.getInt(durationIndex)
                    );

                    historyList.add(history);
                }

                Log.d(TAG, "Loaded " + historyList.size() + " history records");
            } finally {
                cursor.close();
            }
        }

        return historyList;
    }

    /**
     * Get recent history (last N records)
     */
    public List<AssistanceHistory> getRecentHistory(int limit) {
        List<AssistanceHistory> allHistory = getAllHistory();

        if (allHistory.size() <= limit) {
            return allHistory;
        }

        return allHistory.subList(0, limit);
    }

    /**
     * Get successful tasks count
     */
    public int getSuccessfulTasksCount() {
        List<AssistanceHistory> allHistory = getAllHistory();
        int count = 0;

        for (AssistanceHistory history : allHistory) {
            if (history.isSuccess()) {
                count++;
            }
        }

        return count;
    }

    /**
     * Get total tasks attempted
     */
    public int getTotalTasksCount() {
        return getAllHistory().size();
    }

    /**
     * Get most performed task
     */
    public String getMostPerformedTask() {
        List<AssistanceHistory> allHistory = getAllHistory();

        if (allHistory.isEmpty()) {
            return "None";
        }

        // Count task occurrences
        java.util.Map<String, Integer> taskCounts = new java.util.HashMap<>();

        for (AssistanceHistory history : allHistory) {
            String task = history.getTaskName();
            taskCounts.put(task, taskCounts.getOrDefault(task, 0) + 1);
        }

        // Find most common
        String mostPerformed = "";
        int maxCount = 0;

        for (java.util.Map.Entry<String, Integer> entry : taskCounts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostPerformed = entry.getKey();
            }
        }

        return mostPerformed;
    }

    /**
     * Clear all history
     */
    public void clearAllHistory() {
        dbHelper.clearHistory();
        Log.d(TAG, "All history cleared");
    }
}