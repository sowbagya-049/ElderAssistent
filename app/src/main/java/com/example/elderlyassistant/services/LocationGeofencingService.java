package com.example.elderlyassistant.services;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.example.elderlyassistant.receivers.GeofenceBroadcastReceiver;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.ArrayList;
import java.util.List;

/**
 * Location & Geofencing Service
 * Monitors user's location and triggers helpful messages when entering specific areas
 * Runs as foreground service for continuous location tracking
 */
public class LocationGeofencingService extends Service {

    private static final String TAG = "LocationService";
    private static final String CHANNEL_ID = "location_service_channel";
    private static final int NOTIFICATION_ID = 1001;

    // Update interval for location (every 30 seconds)
    private static final long UPDATE_INTERVAL = 30000;
    private static final long FASTEST_INTERVAL = 15000;

    private FusedLocationProviderClient fusedLocationClient;
    private GeofencingClient geofencingClient;
    private LocationCallback locationCallback;

    private List<Geofence> geofenceList;
    private PendingIntent geofencePendingIntent;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Location service created");

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        geofencingClient = LocationServices.getGeofencingClient(this);
        geofenceList = new ArrayList<>();

        createNotificationChannel();
        setupLocationCallback();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Location service started");

        // Start as foreground service
        startForeground(NOTIFICATION_ID, createNotification());

        // Start location updates
        startLocationUpdates();

        // Setup geofences
        setupGeofences();

        return START_STICKY;
    }

    /**
     * Create notification channel for Android O+
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Location Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Tracks location for context-aware assistance");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Create foreground service notification
     */
    private Notification createNotification() {
        Intent notificationIntent = new Intent(this, LocationGeofencingService.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Assistant Active")
                .setContentText("Monitoring location for helpful suggestions")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    /**
     * Setup location callback for continuous updates
     */
    private void setupLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }

                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        Log.d(TAG, "Location update: " + location.getLatitude() +
                                ", " + location.getLongitude());

                        // Process location (check proximity to important places)
                        processLocationUpdate(location);
                    }
                }
            }
        };
    }

    /**
     * Start receiving location updates
     */
    private void startLocationUpdates() {
        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                UPDATE_INTERVAL
        )
                .setMinUpdateIntervalMillis(FASTEST_INTERVAL)
                .build();

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "Location permission not granted");
            return;
        }

        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                null
        );

        Log.d(TAG, "Location updates started");
    }

    /**
     * Setup geofences for important locations
     * In a real app, these would be loaded from the database
     */
    private void setupGeofences() {
        // Example geofences (in production, load from database)

        // Hospital geofence (example coordinates)
        geofenceList.add(new Geofence.Builder()
                .setRequestId("hospital_main")
                .setCircularRegion(
                        37.7749, // Latitude (example)
                        -122.4194, // Longitude (example)
                        200 // Radius in meters
                )
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .build()
        );

        // Pharmacy geofence
        geofenceList.add(new Geofence.Builder()
                .setRequestId("pharmacy_cvs")
                .setCircularRegion(
                        37.7849,
                        -122.4094,
                        150
                )
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .build()
        );

        // Bank geofence
        geofenceList.add(new Geofence.Builder()
                .setRequestId("bank_main")
                .setCircularRegion(
                        37.7649,
                        -122.4294,
                        150
                )
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .build()
        );

        addGeofences();
    }

    /**
     * Add geofences to the system
     */
    private void addGeofences() {
        GeofencingRequest geofencingRequest = new GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofences(geofenceList)
                .build();

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "Location permission not granted for geofencing");
            return;
        }

        geofencingClient.addGeofences(geofencingRequest, getGeofencePendingIntent())
                .addOnSuccessListener(aVoid ->
                        Log.d(TAG, "Geofences added successfully"))
                .addOnFailureListener(e ->
                        Log.e(TAG, "Failed to add geofences: " + e.getMessage()));
    }

    /**
     * Get pending intent for geofence broadcasts
     */
    private PendingIntent getGeofencePendingIntent() {
        if (geofencePendingIntent != null) {
            return geofencePendingIntent;
        }

        Intent intent = new Intent(this, GeofenceBroadcastReceiver.class);
        intent.setAction("com.example.elderlyassistant.ACTION_GEOFENCE_EVENT");

        geofencePendingIntent = PendingIntent.getBroadcast(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
        );

        return geofencePendingIntent;
    }

    /**
     * Process location update
     * Check if near important places and trigger notifications
     */
    private void processLocationUpdate(Location location) {
        // In production, this would check against database entries
        // and trigger appropriate voice notifications

        // Example: Check if near hospital
        // Send broadcast to MainActivity to speak helpful message
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        // Stop location updates
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }

        // Remove geofences
        if (geofencingClient != null && geofencePendingIntent != null) {
            geofencingClient.removeGeofences(geofencePendingIntent);
        }

        Log.d(TAG, "Location service destroyed");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}