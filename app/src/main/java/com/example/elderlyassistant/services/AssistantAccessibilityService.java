package com.example.elderlyassistant.services;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

/**
 * ETHICAL ACCESSIBILITY SERVICE
 *
 * PURPOSE: Only observe which app/screen is currently active
 * DOES NOT: Read private content, click buttons, or control apps
 *
 * This service helps confirm when the user has reached the expected screen
 * during step-by-step guidance, allowing the assistant to automatically
 * proceed to the next instruction.
 *
 * COMPLIANCE:
 * - We only detect app changes (package names)
 * - We do NOT read text content from other apps
 * - We do NOT perform any actions on behalf of the user
 * - We do NOT collect sensitive data
 *
 * This is fully compliant with Android's accessibility service policies
 * for assistive applications.
 */
public class AssistantAccessibilityService extends AccessibilityService {

    private static final String TAG = "AccessibilityService";

    // Broadcast action to notify main app
    public static final String ACTION_WINDOW_CHANGED =
            "com.example.elderlyassistant.WINDOW_CHANGED";
    public static final String EXTRA_PACKAGE_NAME = "package_name";

    private String currentPackageName = "";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) {
            return;
        }

        int eventType = event.getEventType();

        // Only interested in window state changes
        if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {

            // Get the package name of the current app
            CharSequence packageName = event.getPackageName();

            if (packageName != null && !packageName.toString().equals(currentPackageName)) {
                currentPackageName = packageName.toString();

                Log.d(TAG, "Window changed to: " + currentPackageName);

                // Notify the main app about window change
                notifyWindowChange(currentPackageName);
            }
        }
    }

    /**
     * Notify main app about window/app change via broadcast
     */
    private void notifyWindowChange(String packageName) {
        Intent intent = new Intent(ACTION_WINDOW_CHANGED);
        intent.putExtra(EXTRA_PACKAGE_NAME, packageName);
        sendBroadcast(intent);

        Log.d(TAG, "Broadcast sent: App changed to " + packageName);
    }

    @Override
    public void onInterrupt() {
        Log.d(TAG, "Accessibility service interrupted");
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.d(TAG, "Accessibility service connected");
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.d(TAG, "Accessibility service unbound");
        return super.onUnbind(intent);
    }

    /**
     * Get current package name
     */
    public String getCurrentPackageName() {
        return currentPackageName;
    }
}