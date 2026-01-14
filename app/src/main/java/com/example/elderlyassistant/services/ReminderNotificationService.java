package com.example.elderlyassistant.services;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.example.elderlyassistant.receivers.ReminderBroadcastReceiver;

import java.util.Calendar;

/**
 * Reminder & Notification Service
 * Manages scheduled reminders (medicine, appointments, etc.)
 * Uses AlarmManager for precise timing
 */
public class ReminderNotificationService extends Service {

    private static final String TAG = "ReminderService";

    // Notification channels
    private static final String CHANNEL_MEDICINE = "medicine_reminders";
    private static final String CHANNEL_APPOINTMENT = "appointment_reminders";
    private static final String CHANNEL_GENERAL = "general_reminders";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Reminder service created");
        createNotificationChannels();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();

            if ("SHOW_REMINDER".equals(action)) {
                // Extract reminder details
                String title = intent.getStringExtra("title");
                String message = intent.getStringExtra("message");
                String type = intent.getStringExtra("type");
                int notificationId = intent.getIntExtra("notification_id", 0);

                // Show notification
                showReminderNotification(title, message, type, notificationId);
            }
        }

        return START_NOT_STICKY;
    }

    /**
     * Create notification channels for different reminder types
     */
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);

            // Medicine reminders (high priority)
            NotificationChannel medicineChannel = new NotificationChannel(
                    CHANNEL_MEDICINE,
                    "Medicine Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            medicineChannel.setDescription("Reminders to take medicine");
            medicineChannel.enableVibration(true);
            medicineChannel.setVibrationPattern(new long[]{0, 500, 200, 500});

            // Appointment reminders (high priority)
            NotificationChannel appointmentChannel = new NotificationChannel(
                    CHANNEL_APPOINTMENT,
                    "Appointment Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            appointmentChannel.setDescription("Reminders for appointments");
            appointmentChannel.enableVibration(true);

            // General reminders (default priority)
            NotificationChannel generalChannel = new NotificationChannel(
                    CHANNEL_GENERAL,
                    "General Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            generalChannel.setDescription("General reminder notifications");

            if (manager != null) {
                manager.createNotificationChannel(medicineChannel);
                manager.createNotificationChannel(appointmentChannel);
                manager.createNotificationChannel(generalChannel);
            }

            Log.d(TAG, "Notification channels created");
        }
    }

    /**
     * Show a reminder notification
     */
    private void showReminderNotification(String title, String message,
                                          String type, int notificationId) {
        NotificationManager manager = getSystemService(NotificationManager.class);

        // Choose channel based on reminder type
        String channelId = CHANNEL_GENERAL;
        if ("medicine".equals(type)) {
            channelId = CHANNEL_MEDICINE;
        } else if ("appointment".equals(type)) {
            channelId = CHANNEL_APPOINTMENT;
        }

        // Create notification sound
        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(soundUri)
                .setVibrate(new long[]{0, 500, 200, 500})
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER);

        // Add action button to dismiss
        Intent dismissIntent = new Intent(this, ReminderNotificationService.class);
        dismissIntent.setAction("DISMISS_REMINDER");
        PendingIntent dismissPendingIntent = PendingIntent.getService(
                this, notificationId, dismissIntent,
                PendingIntent.FLAG_IMMUTABLE
        );
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel,
                "Dismiss", dismissPendingIntent);

        // Show notification
        if (manager != null) {
            manager.notify(notificationId, builder.build());
            Log.d(TAG, "Reminder notification shown: " + title);
        }
    }

    /**
     * Schedule a one-time reminder
     */
    public static void scheduleReminder(Context context, String title, String message,
                                        String type, long triggerTimeMillis, int notificationId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, ReminderBroadcastReceiver.class);
        intent.setAction("com.example.elderlyassistant.REMINDER_ALARM");
        intent.putExtra("title", title);
        intent.putExtra("message", message);
        intent.putExtra("type", type);
        intent.putExtra("notification_id", notificationId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, notificationId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            // Use exact alarm for precise timing
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTimeMillis,
                        pendingIntent
                );
            } else {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerTimeMillis,
                        pendingIntent
                );
            }

            Log.d(TAG, "Reminder scheduled: " + title + " at " + triggerTimeMillis);
        }
    }

    /**
     * Schedule a repeating reminder (daily)
     */
    public static void scheduleRepeatingReminder(Context context, String title, String message,
                                                 String type, int hour, int minute, int notificationId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        // Calculate trigger time
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // If time has already passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        Intent intent = new Intent(context, ReminderBroadcastReceiver.class);
        intent.setAction("com.example.elderlyassistant.REMINDER_ALARM");
        intent.putExtra("title", title);
        intent.putExtra("message", message);
        intent.putExtra("type", type);
        intent.putExtra("notification_id", notificationId);
        intent.putExtra("repeating", true);
        intent.putExtra("hour", hour);
        intent.putExtra("minute", minute);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, notificationId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            // Set repeating alarm (daily)
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
            );

            Log.d(TAG, "Repeating reminder scheduled: " + title + " at " + hour + ":" + minute);
        }
    }

    /**
     * Cancel a scheduled reminder
     */
    public static void cancelReminder(Context context, int notificationId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, ReminderBroadcastReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, notificationId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
            Log.d(TAG, "Reminder cancelled: ID " + notificationId);
        }

        // Also dismiss any active notification
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.cancel(notificationId);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}