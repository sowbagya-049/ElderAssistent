package com.example.elderlyassistant.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.elderlyassistant.services.ReminderNotificationService;

/**
 * Receives alarm broadcasts for scheduled reminders
 */
public class ReminderBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "ReminderReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Reminder alarm received");

        String action = intent.getAction();
        if ("com.example.elderlyassistant.REMINDER_ALARM".equals(action)) {

            // Extract reminder details
            String title = intent.getStringExtra("title");
            String message = intent.getStringExtra("message");
            String type = intent.getStringExtra("type");
            int notificationId = intent.getIntExtra("notification_id", 0);

            // Start service to show notification
            Intent serviceIntent = new Intent(context, ReminderNotificationService.class);
            serviceIntent.setAction("SHOW_REMINDER");
            serviceIntent.putExtra("title", title);
            serviceIntent.putExtra("message", message);
            serviceIntent.putExtra("type", type);
            serviceIntent.putExtra("notification_id", notificationId);

            context.startService(serviceIntent);

            // If repeating reminder, reschedule
            boolean isRepeating = intent.getBooleanExtra("repeating", false);
            if (isRepeating) {
                int hour = intent.getIntExtra("hour", 0);
                int minute = intent.getIntExtra("minute", 0);

                ReminderNotificationService.scheduleRepeatingReminder(
                        context, title, message, type, hour, minute, notificationId);
            }

            Log.d(TAG, "Reminder notification triggered: " + title);
        }
    }
}