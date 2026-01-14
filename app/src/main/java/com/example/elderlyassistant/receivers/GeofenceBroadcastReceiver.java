package com.example.elderlyassistant.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;

import java.util.List;

/**
 * Receives geofence transition events
 */
public class GeofenceBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "GeofenceReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        GeofencingEvent geofencingEvent = GeofencingEvent.fromIntent(intent);

        if (geofencingEvent == null) {
            Log.e(TAG, "Geofencing event is null");
            return;
        }

        if (geofencingEvent.hasError()) {
            Log.e(TAG, "Geofence error: " + geofencingEvent.getErrorCode());
            return;
        }

        // Get the transition type
        int geofenceTransition = geofencingEvent.getGeofenceTransition();

        // Only handle ENTER transitions
        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {

            // Get the geofences that were triggered
            List<Geofence> triggeringGeofences = geofencingEvent.getTriggeringGeofences();

            if (triggeringGeofences != null) {
                for (Geofence geofence : triggeringGeofences) {
                    String requestId = geofence.getRequestId();
                    Log.d(TAG, "Entered geofence: " + requestId);

                    // Trigger appropriate voice message based on location
                    handleGeofenceEntry(context, requestId);
                }
            }
        }
    }

    /**
     * Handle geofence entry and send notification/voice message
     */
    private void handleGeofenceEntry(Context context, String locationId) {
        String message = "";

        if (locationId.contains("hospital")) {
            message = "You are near a hospital. Would you like help calling emergency contacts?";
        } else if (locationId.contains("pharmacy")) {
            message = "You are near a pharmacy. Don't forget to pick up your medicines if needed.";
        } else if (locationId.contains("bank")) {
            message = "You are near the bank. Would you like help with banking tasks?";
        }

        // Broadcast to MainActivity to speak the message
        Intent broadcastIntent = new Intent("com.example.elderlyassistant.GEOFENCE_ENTERED");
        broadcastIntent.putExtra("message", message);
        broadcastIntent.putExtra("location_id", locationId);
        context.sendBroadcast(broadcastIntent);

        Log.d(TAG, "Geofence message: " + message);
    }
}