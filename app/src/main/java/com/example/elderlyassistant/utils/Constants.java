package com.example.elderlyassistant.utils;

/**
 * Application-wide constants
 */
public class Constants {

    // App Package Names (for guidance engine)
    public static final String PACKAGE_DIALER = "com.android.dialer";
    public static final String PACKAGE_MESSAGING = "com.android.messaging";
    public static final String PACKAGE_WHATSAPP = "com.whatsapp";
    public static final String PACKAGE_CAMERA = "com.android.camera";
    public static final String PACKAGE_SETTINGS = "com.android.settings";
    public static final String PACKAGE_CONTACTS = "com.android.contacts";

    // Voice Recognition
    public static final int VOICE_RECOGNITION_REQUEST_CODE = 1001;
    public static final int MAX_RECOGNITION_ATTEMPTS = 3;
    public static final long SPEECH_TIMEOUT_MS = 5000;

    // Text-to-Speech
    public static final float DEFAULT_SPEECH_RATE = 0.8f;  // Slower for elderly
    public static final float MIN_SPEECH_RATE = 0.5f;
    public static final float MAX_SPEECH_RATE = 1.5f;
    public static final float DEFAULT_PITCH = 1.0f;
    public static final float MIN_PITCH = 0.5f;
    public static final float MAX_PITCH = 2.0f;

    // Location & Geofencing
    public static final float DEFAULT_GEOFENCE_RADIUS_METERS = 200f;
    public static final float MIN_GEOFENCE_RADIUS_METERS = 100f;
    public static final float MAX_GEOFENCE_RADIUS_METERS = 500f;
    public static final long LOCATION_UPDATE_INTERVAL_MS = 30000;  // 30 seconds
    public static final long LOCATION_FASTEST_INTERVAL_MS = 15000;  // 15 seconds

    // Reminder Types
    public static final String REMINDER_TYPE_MEDICINE = "medicine";
    public static final String REMINDER_TYPE_APPOINTMENT = "appointment";
    public static final String REMINDER_TYPE_GENERAL = "general";

    // Notification IDs
    public static final int NOTIFICATION_ID_FOREGROUND_SERVICE = 1001;
    public static final int NOTIFICATION_ID_MEDIA_SERVICE = 2001;
    public static final int NOTIFICATION_ID_REMINDER_BASE = 3000;  // Add reminder ID to this

    // Notification Channels
    public static final String CHANNEL_ID_LOCATION = "location_service_channel";
    public static final String CHANNEL_ID_MEDIA = "media_tutorial_channel";
    public static final String CHANNEL_ID_MEDICINE = "medicine_reminders";
    public static final String CHANNEL_ID_APPOINTMENT = "appointment_reminders";
    public static final String CHANNEL_ID_GENERAL = "general_reminders";

    // Broadcast Actions
    public static final String ACTION_WINDOW_CHANGED = "com.example.elderlyassistant.WINDOW_CHANGED";
    public static final String ACTION_GEOFENCE_EVENT = "com.example.elderlyassistant.ACTION_GEOFENCE_EVENT";
    public static final String ACTION_REMINDER_ALARM = "com.example.elderlyassistant.REMINDER_ALARM";
    public static final String ACTION_GEOFENCE_ENTERED = "com.example.elderlyassistant.GEOFENCE_ENTERED";

    // Intent Extras
    public static final String EXTRA_PACKAGE_NAME = "package_name";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_LOCATION_ID = "location_id";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_TYPE = "type";
    public static final String EXTRA_NOTIFICATION_ID = "notification_id";
    public static final String EXTRA_REPEATING = "repeating";
    public static final String EXTRA_HOUR = "hour";
    public static final String EXTRA_MINUTE = "minute";

    // Service Actions
    public static final String SERVICE_ACTION_PLAY_TUTORIAL = "PLAY_TUTORIAL";
    public static final String SERVICE_ACTION_STOP_TUTORIAL = "STOP_TUTORIAL";
    public static final String SERVICE_ACTION_SHOW_REMINDER = "SHOW_REMINDER";

    // UI Constants
    public static final int MIN_BUTTON_HEIGHT_DP = 70;
    public static final int MIN_TEXT_SIZE_SP = 20;
    public static final int INSTRUCTION_TEXT_SIZE_SP = 24;
    public static final int BUTTON_TEXT_SIZE_SP = 22;

    // Database
    public static final String DATABASE_NAME = "elderly_assistant.db";
    public static final int DATABASE_VERSION = 1;

    // Geofence Request IDs
    public static final String GEOFENCE_HOSPITAL_PREFIX = "hospital_";
    public static final String GEOFENCE_PHARMACY_PREFIX = "pharmacy_";
    public static final String GEOFENCE_BANK_PREFIX = "bank_";

    // Days of Week (for repeating reminders)
    public static final int MONDAY = 1;
    public static final int TUESDAY = 2;
    public static final int WEDNESDAY = 3;
    public static final int THURSDAY = 4;
    public static final int FRIDAY = 5;
    public static final int SATURDAY = 6;
    public static final int SUNDAY = 7;

    // Tutorial Resource IDs (these would be actual resource IDs in production)
    public static final String TUTORIAL_WHATSAPP = "tutorial_whatsapp";
    public static final String TUTORIAL_CALLING = "tutorial_calling";
    public static final String TUTORIAL_SMS = "tutorial_sms";
    public static final String TUTORIAL_CAMERA = "tutorial_camera";

    // Error Messages
    public static final String ERROR_NO_MICROPHONE = "No microphone found on this device";
    public static final String ERROR_SPEECH_NOT_AVAILABLE = "Speech recognition not available";
    public static final String ERROR_TTS_INIT_FAILED = "Text-to-speech initialization failed";
    public static final String ERROR_PERMISSION_DENIED = "Required permissions not granted";
    public static final String ERROR_LOCATION_DISABLED = "Location services are disabled";

    // Success Messages
    public static final String SUCCESS_TASK_COMPLETED = "Great! You have successfully completed the task";
    public static final String SUCCESS_REMINDER_SET = "Reminder has been set successfully";
    public static final String SUCCESS_SETTINGS_SAVED = "Settings saved successfully";

    // Help Messages
    public static final String HELP_AVAILABLE_COMMANDS = "Available commands: Make a call, Send a message, Open WhatsApp, Take a photo, Check battery, Connect to WiFi";
    public static final String HELP_DURING_TASK = "You can say: Next, Repeat, Cancel, or Help";

    // Welcome Message
    public static final String WELCOME_MESSAGE = "Hello! I am your voice assistant. Tap the blue button and tell me what you need help with.";

    // Confirmation Messages
    public static final String CONFIRM_CANCEL_TASK = "Are you sure you want to cancel this task?";
    public static final String CONFIRM_DELETE_REMINDER = "Are you sure you want to delete this reminder?";
    public static final String CONFIRM_CLEAR_HISTORY = "Are you sure you want to clear all history?";

    private Constants() {
        // Private constructor to prevent instantiation
    }
}