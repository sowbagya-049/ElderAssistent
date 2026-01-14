package com.example.elderlyassistant.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

/**
 * Media Tutorial Service
 * Plays pre-recorded audio tutorials in the background
 * Tutorials teach users how to perform various smartphone tasks
 */
public class MediaTutorialService extends Service {

    private static final String TAG = "MediaTutorialService";
    private static final String CHANNEL_ID = "media_tutorial_channel";
    private static final int NOTIFICATION_ID = 2001;

    private MediaPlayer mediaPlayer;
    private boolean isPrepared = false;
    private MediaPlayerListener listener;

    // Binder for bound service
    private final IBinder binder = new MediaServiceBinder();

    /**
     * Interface for media player callbacks
     */
    public interface MediaPlayerListener {
        void onTutorialStarted(String tutorialName);
        void onTutorialCompleted(String tutorialName);
        void onTutorialError(String error);
    }

    public class MediaServiceBinder extends Binder {
        public MediaTutorialService getService() {
            return MediaTutorialService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Media tutorial service created");
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();

            if ("PLAY_TUTORIAL".equals(action)) {
                String tutorialName = intent.getStringExtra("tutorial_name");
                int resourceId = intent.getIntExtra("resource_id", 0);

                if (resourceId != 0) {
                    playTutorial(tutorialName, resourceId);
                }
            } else if ("STOP_TUTORIAL".equals(action)) {
                stopTutorial();
            }
        }

        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    /**
     * Create notification channel
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Tutorial Player",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Controls for audio tutorials");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Create notification for foreground service
     */
    private Notification createNotification(String tutorialName) {
        Intent stopIntent = new Intent(this, MediaTutorialService.class);
        stopIntent.setAction("STOP_TUTORIAL");
        PendingIntent stopPendingIntent = PendingIntent.getService(
                this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Playing Tutorial")
                .setContentText(tutorialName)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .addAction(android.R.drawable.ic_media_pause, "Stop", stopPendingIntent)
                .setOngoing(true)
                .build();
    }

    /**
     * Play a tutorial from raw resources
     */
    public void playTutorial(String tutorialName, int resourceId) {
        // Stop any existing playback
        if (mediaPlayer != null) {
            stopTutorial();
        }

        try {
            // Start as foreground service
            startForeground(NOTIFICATION_ID, createNotification(tutorialName));

            // Initialize MediaPlayer
            mediaPlayer = MediaPlayer.create(this, resourceId);

            if (mediaPlayer == null) {
                Log.e(TAG, "Failed to create MediaPlayer");
                if (listener != null) {
                    listener.onTutorialError("Could not load tutorial audio");
                }
                stopSelf();
                return;
            }

            // Set up listeners
            mediaPlayer.setOnCompletionListener(mp -> {
                Log.d(TAG, "Tutorial completed: " + tutorialName);
                if (listener != null) {
                    listener.onTutorialCompleted(tutorialName);
                }
                stopSelf();
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Log.e(TAG, "MediaPlayer error: " + what + ", " + extra);
                if (listener != null) {
                    listener.onTutorialError("Playback error occurred");
                }
                stopSelf();
                return true;
            });

            // Start playback
            mediaPlayer.start();
            isPrepared = true;

            Log.d(TAG, "Playing tutorial: " + tutorialName);

            if (listener != null) {
                listener.onTutorialStarted(tutorialName);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error playing tutorial: " + e.getMessage());
            if (listener != null) {
                listener.onTutorialError(e.getMessage());
            }
            stopSelf();
        }
    }

    /**
     * Stop tutorial playback
     */
    public void stopTutorial() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
            isPrepared = false;

            Log.d(TAG, "Tutorial stopped");
        }

        stopForeground(true);
        stopSelf();
    }

    /**
     * Pause tutorial
     */
    public void pauseTutorial() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            Log.d(TAG, "Tutorial paused");
        }
    }

    /**
     * Resume tutorial
     */
    public void resumeTutorial() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying() && isPrepared) {
            mediaPlayer.start();
            Log.d(TAG, "Tutorial resumed");
        }
    }

    /**
     * Check if tutorial is playing
     */
    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    /**
     * Get current playback position in milliseconds
     */
    public int getCurrentPosition() {
        if (mediaPlayer != null && isPrepared) {
            return mediaPlayer.getCurrentPosition();
        }
        return 0;
    }

    /**
     * Get total duration in milliseconds
     */
    public int getDuration() {
        if (mediaPlayer != null && isPrepared) {
            return mediaPlayer.getDuration();
        }
        return 0;
    }

    /**
     * Seek to position in milliseconds
     */
    public void seekTo(int position) {
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.seekTo(position);
        }
    }

    /**
     * Set listener for callbacks
     */
    public void setListener(MediaPlayerListener listener) {
        this.listener = listener;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopTutorial();
        Log.d(TAG, "Media tutorial service destroyed");
    }
}