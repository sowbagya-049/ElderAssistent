package com.example.elderlyassistant.managers;

import android.util.Log;

import com.example.elderlyassistant.models.GuidanceStep;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Guidance Engine - The brain of the assistant
 * Converts user commands into step-by-step instructions
 * Does NOT control the device, only provides verbal guidance
 */
public class GuidanceEngine {

    private static final String TAG = "GuidanceEngine";

    private Map<String, List<GuidanceStep>> taskLibrary;
    private List<GuidanceStep> currentTaskSteps;
    private int currentStepIndex = 0;
    private String currentTaskName = "";

    /**
     * Listener interface for guidance events
     */
    public interface GuidanceListener {
        void onTaskStarted(String taskName, int totalSteps);
        void onStepReady(GuidanceStep step, int stepNumber, int totalSteps);
        void onTaskCompleted(String taskName);
        void onTaskFailed(String reason);
    }

    private GuidanceListener listener;

    public GuidanceEngine() {
        initializeTaskLibrary();
    }

    /**
     * Initialize the library of tasks with step-by-step instructions
     * This is where we define how to guide users through common tasks
     */
    private void initializeTaskLibrary() {
        taskLibrary = new HashMap<>();

        // Task: Make a phone call
        List<GuidanceStep> makeCallSteps = new ArrayList<>();
        makeCallSteps.add(new GuidanceStep(
                "Find and tap the green phone icon on your home screen. It usually looks like an old telephone.",
                "com.android.dialer", // Expected app package
                true // Wait for user confirmation
        ));
        makeCallSteps.add(new GuidanceStep(
                "Now tap the keypad button at the bottom of the screen. It looks like a grid of numbers.",
                "com.android.dialer",
                true
        ));
        makeCallSteps.add(new GuidanceStep(
                "Type the phone number using the number buttons. Take your time.",
                "com.android.dialer",
                true
        ));
        makeCallSteps.add(new GuidanceStep(
                "Finally, tap the green call button to make the call.",
                "com.android.dialer",
                true
        ));
        taskLibrary.put("make a call", makeCallSteps);
        taskLibrary.put("call someone", makeCallSteps);
        taskLibrary.put("phone call", makeCallSteps);

        // Task: Send SMS
        List<GuidanceStep> sendSMSSteps = new ArrayList<>();
        sendSMSSteps.add(new GuidanceStep(
                "Find and tap the messaging icon on your home screen. It usually looks like a speech bubble.",
                "com.android.messaging",
                true
        ));
        sendSMSSteps.add(new GuidanceStep(
                "Tap the plus icon or new message button, usually at the bottom right corner.",
                "com.android.messaging",
                true
        ));
        sendSMSSteps.add(new GuidanceStep(
                "Type the contact's name or phone number in the 'To' field at the top.",
                "com.android.messaging",
                true
        ));
        sendSMSSteps.add(new GuidanceStep(
                "Tap the message box at the bottom and type your message.",
                "com.android.messaging",
                true
        ));
        sendSMSSteps.add(new GuidanceStep(
                "When you're ready, tap the send button. It usually looks like a paper airplane.",
                "com.android.messaging",
                true
        ));
        taskLibrary.put("send sms", sendSMSSteps);
        taskLibrary.put("send message", sendSMSSteps);
        taskLibrary.put("text message", sendSMSSteps);

        // Task: Open WhatsApp
        List<GuidanceStep> openWhatsAppSteps = new ArrayList<>();
        openWhatsAppSteps.add(new GuidanceStep(
                "Look for the green WhatsApp icon on your home screen. It has a white phone symbol inside.",
                "com.whatsapp",
                true
        ));
        openWhatsAppSteps.add(new GuidanceStep(
                "Tap the WhatsApp icon once to open it.",
                "com.whatsapp",
                true
        ));
        openWhatsAppSteps.add(new GuidanceStep(
                "You are now in WhatsApp. You can see your chats here.",
                "com.whatsapp",
                false
        ));
        taskLibrary.put("open whatsapp", openWhatsAppSteps);
        taskLibrary.put("use whatsapp", openWhatsAppSteps);

        // Task: Take a photo
        List<GuidanceStep> takePhotoSteps = new ArrayList<>();
        takePhotoSteps.add(new GuidanceStep(
                "Find and tap the camera icon on your home screen.",
                "com.android.camera",
                true
        ));
        takePhotoSteps.add(new GuidanceStep(
                "Point your phone at what you want to photograph. Make sure it's clear on the screen.",
                "com.android.camera",
                true
        ));
        takePhotoSteps.add(new GuidanceStep(
                "Tap the large white circle button at the bottom to take the photo.",
                "com.android.camera",
                true
        ));
        takePhotoSteps.add(new GuidanceStep(
                "Great! Your photo has been saved. You can view it in the gallery.",
                "com.android.camera",
                false
        ));
        taskLibrary.put("take photo", takePhotoSteps);
        taskLibrary.put("take picture", takePhotoSteps);
        taskLibrary.put("camera", takePhotoSteps);

        // Task: Check battery
        List<GuidanceStep> checkBatterySteps = new ArrayList<>();
        checkBatterySteps.add(new GuidanceStep(
                "Swipe down from the very top of your screen with one finger.",
                null,
                true
        ));
        checkBatterySteps.add(new GuidanceStep(
                "Look at the top right corner. You will see a battery icon showing the charge level.",
                null,
                false
        ));
        taskLibrary.put("check battery", checkBatterySteps);
        taskLibrary.put("battery level", checkBatterySteps);

        // Task: Connect to WiFi
        List<GuidanceStep> connectWiFiSteps = new ArrayList<>();
        connectWiFiSteps.add(new GuidanceStep(
                "Swipe down from the top of your screen twice to see all settings.",
                null,
                true
        ));
        connectWiFiSteps.add(new GuidanceStep(
                "Find and tap the WiFi icon. It looks like a fan or radio waves.",
                "com.android.settings",
                true
        ));
        connectWiFiSteps.add(new GuidanceStep(
                "You will see a list of available WiFi networks. Tap on your network name.",
                "com.android.settings",
                true
        ));
        connectWiFiSteps.add(new GuidanceStep(
                "Type your WiFi password carefully, then tap Connect.",
                "com.android.settings",
                true
        ));
        taskLibrary.put("connect wifi", connectWiFiSteps);
        taskLibrary.put("wifi", connectWiFiSteps);

        Log.d(TAG, "Task library initialized with " + taskLibrary.size() + " tasks");
    }

    /**
     * Parse user's spoken command and start guidance
     */
    public boolean startGuidance(String spokenCommand) {
        String command = spokenCommand.toLowerCase().trim();
        Log.d(TAG, "Processing command: " + command);

        // Search for matching task
        for (String taskKey : taskLibrary.keySet()) {
            if (command.contains(taskKey)) {
                currentTaskSteps = taskLibrary.get(taskKey);
                currentTaskName = taskKey;
                currentStepIndex = 0;

                if (listener != null) {
                    listener.onTaskStarted(currentTaskName, currentTaskSteps.size());
                }

                Log.d(TAG, "Task started: " + currentTaskName);
                return true;
            }
        }

        // No matching task found
        Log.w(TAG, "No matching task found for: " + command);
        if (listener != null) {
            listener.onTaskFailed("I don't know how to help with that task yet. " +
                    "Please try saying: make a call, send message, or open WhatsApp.");
        }
        return false;
    }

    /**
     * Get the current step instruction
     */
    public GuidanceStep getCurrentStep() {
        if (currentTaskSteps != null && currentStepIndex < currentTaskSteps.size()) {
            return currentTaskSteps.get(currentStepIndex);
        }
        return null;
    }

    /**
     * Move to the next step
     */
    public void nextStep() {
        if (currentTaskSteps == null) {
            Log.w(TAG, "No active task");
            return;
        }

        currentStepIndex++;

        if (currentStepIndex < currentTaskSteps.size()) {
            // More steps remaining
            GuidanceStep step = currentTaskSteps.get(currentStepIndex);

            if (listener != null) {
                listener.onStepReady(step, currentStepIndex + 1, currentTaskSteps.size());
            }

            Log.d(TAG, "Moved to step " + (currentStepIndex + 1) + " of " +
                    currentTaskSteps.size());
        } else {
            // Task completed
            if (listener != null) {
                listener.onTaskCompleted(currentTaskName);
            }

            Log.d(TAG, "Task completed: " + currentTaskName);
            resetTask();
        }
    }

    /**
     * Repeat the current step
     */
    public void repeatCurrentStep() {
        GuidanceStep step = getCurrentStep();
        if (step != null && listener != null) {
            listener.onStepReady(step, currentStepIndex + 1, currentTaskSteps.size());
            Log.d(TAG, "Repeating step " + (currentStepIndex + 1));
        }
    }

    /**
     * Go back to the previous step
     */
    public void previousStep() {
        if (currentTaskSteps != null && currentStepIndex > 0) {
            currentStepIndex--;
            GuidanceStep step = currentTaskSteps.get(currentStepIndex);

            if (listener != null) {
                listener.onStepReady(step, currentStepIndex + 1, currentTaskSteps.size());
            }

            Log.d(TAG, "Moved back to step " + (currentStepIndex + 1));
        }
    }

    /**
     * Cancel the current task
     */
    public void cancelTask() {
        if (currentTaskSteps != null) {
            Log.d(TAG, "Task cancelled: " + currentTaskName);
            resetTask();
        }
    }

    /**
     * Reset task state
     */
    private void resetTask() {
        currentTaskSteps = null;
        currentTaskName = "";
        currentStepIndex = 0;
    }

    /**
     * Check if a task is currently active
     */
    public boolean hasActiveTask() {
        return currentTaskSteps != null;
    }

    /**
     * Get current task name
     */
    public String getCurrentTaskName() {
        return currentTaskName;
    }

    /**
     * Get current step number (1-indexed)
     */
    public int getCurrentStepNumber() {
        return currentStepIndex + 1;
    }

    /**
     * Get total steps in current task
     */
    public int getTotalSteps() {
        return currentTaskSteps != null ? currentTaskSteps.size() : 0;
    }

    /**
     * Set listener for guidance events
     */
    public void setListener(GuidanceListener listener) {
        this.listener = listener;
    }

    /**
     * Get a list of all available tasks (for help menu)
     */
    public List<String> getAvailableTasks() {
        List<String> tasks = new ArrayList<>();
        tasks.add("Make a phone call");
        tasks.add("Send a text message");
        tasks.add("Open WhatsApp");
        tasks.add("Take a photo");
        tasks.add("Check battery level");
        tasks.add("Connect to WiFi");
        return tasks;
    }

    /**
     * Get help text for available commands
     */
    public String getHelpText() {
        return "I can help you with the following tasks: " +
                "Make a call, Send a message, Open WhatsApp, Take a photo, " +
                "Check battery, or Connect to WiFi. " +
                "Just speak your command clearly.";
    }
}