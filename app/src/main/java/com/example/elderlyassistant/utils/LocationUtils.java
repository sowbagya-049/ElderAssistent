package com.example.elderlyassistant.utils;

import android.location.Location;

/**
 * Utility class for location-related operations
 */
public class LocationUtils {

    /**
     * Calculate distance between two coordinates in meters
     * Uses Haversine formula
     */
    public static double calculateDistance(double lat1, double lon1,
                                           double lat2, double lon2) {
        final int EARTH_RADIUS = 6371000; // Earth radius in meters

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    /**
     * Calculate distance using Android Location class
     */
    public static float calculateDistance(Location location1, Location location2) {
        if (location1 == null || location2 == null) {
            return Float.MAX_VALUE;
        }
        return location1.distanceTo(location2);
    }

    /**
     * Check if a location is within radius of another location
     */
    public static boolean isWithinRadius(double lat1, double lon1,
                                         double lat2, double lon2,
                                         double radiusMeters) {
        double distance = calculateDistance(lat1, lon1, lat2, lon2);
        return distance <= radiusMeters;
    }

    /**
     * Format coordinates for display
     */
    public static String formatCoordinates(double latitude, double longitude) {
        return String.format("%.6f, %.6f", latitude, longitude);
    }

    /**
     * Validate latitude
     */
    public static boolean isValidLatitude(double latitude) {
        return latitude >= -90.0 && latitude <= 90.0;
    }

    /**
     * Validate longitude
     */
    public static boolean isValidLongitude(double longitude) {
        return longitude >= -180.0 && longitude <= 180.0;
    }

    /**
     * Get location type based on name or type
     */
    public static String getLocationTypeMessage(String locationType) {
        switch (locationType.toLowerCase()) {
            case "hospital":
                return "You are near a hospital. Would you like help calling emergency contacts?";
            case "pharmacy":
                return "You are near a pharmacy. Don't forget to pick up your medicines if needed.";
            case "bank":
                return "You are near the bank. Would you like help with banking tasks?";
            case "grocery":
                return "You are near a grocery store. Do you need help with your shopping list?";
            case "home":
                return "Welcome home! Is there anything I can help you with?";
            default:
                return "You have arrived at your destination.";
        }
    }

    /**
     * Get cardinal direction from bearing
     */
    public static String getCardinalDirection(float bearing) {
        if (bearing < 0) {
            bearing += 360;
        }

        if (bearing >= 337.5 || bearing < 22.5) {
            return "North";
        } else if (bearing >= 22.5 && bearing < 67.5) {
            return "Northeast";
        } else if (bearing >= 67.5 && bearing < 112.5) {
            return "East";
        } else if (bearing >= 112.5 && bearing < 157.5) {
            return "Southeast";
        } else if (bearing >= 157.5 && bearing < 202.5) {
            return "South";
        } else if (bearing >= 202.5 && bearing < 247.5) {
            return "Southwest";
        } else if (bearing >= 247.5 && bearing < 292.5) {
            return "West";
        } else {
            return "Northwest";
        }
    }

    /**
     * Format distance for display (meters or kilometers)
     */
    public static String formatDistance(double distanceMeters) {
        if (distanceMeters < 1000) {
            return String.format("%.0f meters", distanceMeters);
        } else {
            return String.format("%.2f kilometers", distanceMeters / 1000);
        }
    }

    /**
     * Check if location has good accuracy
     */
    public static boolean hasGoodAccuracy(Location location, float maxAccuracyMeters) {
        if (location == null) {
            return false;
        }
        return location.hasAccuracy() && location.getAccuracy() <= maxAccuracyMeters;
    }

    /**
     * Check if location is recent
     */
    public static boolean isRecentLocation(Location location, long maxAgeMillis) {
        if (location == null) {
            return false;
        }
        long locationAge = System.currentTimeMillis() - location.getTime();
        return locationAge <= maxAgeMillis;
    }

    private LocationUtils() {
        // Private constructor to prevent instantiation
    }
}