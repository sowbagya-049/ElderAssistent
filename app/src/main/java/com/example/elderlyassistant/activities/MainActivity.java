package com.example.elderlyassistant.activities;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.elderlyassistant.R;
import com.example.elderlyassistant.database.DatabaseHelper;
import com.example.elderlyassistant.managers.GuidanceEngine;
import com.example.elderlyassistant.managers.TextToSpeechManager;
import com.example.elderlyassistant.managers.VoiceRecognitionManager;
import com.example.elderlyassistant.models.GuidanceStep;
import com.example.elderlyassistant.services.AssistantAccessibilityService;

/**
 * Main Activity - Central hub for the Elderly Assistant
 * Orchestrates voice recognition, TTS, and guidance engine
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int PERMISSION_REQUEST_CODE = 100;

    // UI Components
    private Button btnListen;
    private Button btnNext;
    private Button btnRepeat;
    private Button btnCancel;
    private TextView tvStatus;
    private TextView tvInstruction;
    private TextView tvStepCounter;

    // Core managers
    private VoiceRecognitionManager voiceManager;
    private TextToSpeechManager ttsManager;
    private GuidanceEngine guidanceEngine;
    private DatabaseHelper databaseHelper;

    // State
    private boolean isListening = false;
    private boolean isInGuidanceMode = false;

    // Broadcast receiver for accessibility service updates
    private BroadcastReceiver windowChangeReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "MainActivity created");

        // Initialize UI
        initializeUI();

        // Check and request permissions
        checkPermissions();

        // Initialize managers
        initializeManagers();

        // Setup broadcast receiver for accessibility service
        setupWindowChangeReceiver();

        // Welcome message
        speakWelcome();
    }

    /**
     * Initialize UI components
     */
    private void initializeUI() {
        btnListen = findViewById(R.id.btn_listen);
        btnNext = findViewById(R.id.btn_next);
        btnRepeat = findViewById(R.id.btn_repeat);
        btnCancel = findViewById(R.id.btn_cancel);
        tvStatus = findViewById(R.id.tv_status);
        tvInstruction = findViewById(R.id.tv_instruction);
        tvStepCounter = findViewById(R.id.tv_step_counter);

        // Set click listeners
        btnListen.setOnClickListener(v -> onListenButtonClick());
        btnNext.setOnClickListener(v -> onNextButtonClick());
        btnRepeat.setOnClickListener(v -> onRepeatButtonClick());
        btnCancel.setOnClickListener(v -> onCancelButtonClick());

        // Initially hide guidance buttons
        showGuidanceButtons(false);
    }

    /**
     * Initialize core managers
     */
    private void initializeManagers() {
        // Voice Recognition
        voiceManager = new VoiceRecognitionManager(this);
        voiceManager.setListener(new VoiceRecognitionManager.VoiceRecognitionListener() {
            @Override
            public void onSpeechResult(String spokenText) {
                handleVoiceCommand(spokenText);
            }

            @Override
            public void onSpeechError(String errorMessage) {
                updateStatus("Error: " + errorMessage);
                ttsManager.speakError(errorMessage);
            }

            @Override
            public void onSpeechStart() {
                updateStatus("Listening...");
                isListening = true;
                btnListen.setText("Listening...");
            }

            @Override
            public void onSpeechEnd() {
                isListening = false;
                btnListen.setText("Tap to Speak");
            }
        });

        // Text-to-Speech
        ttsManager = new TextToSpeechManager(this);
        ttsManager.setListener(new TextToSpeechManager.TTSListener() {
            @Override
            public void onSpeechStart(String text) {
                Log.d(TAG, "TTS started: " + text);
            }

            @Override
            public void onSpeechComplete(String text) {
                Log.d(TAG, "TTS completed: " + text);
            }

            @Override
            public void onSpeechError(String text) {
                Log.e(TAG, "TTS error: " + text);
            }
        });

        // Guidance Engine
        guidanceEngine = new GuidanceEngine();
        guidanceEngine.setListener(new GuidanceEngine.GuidanceListener() {
            @Override
            public void onTaskStarted(String taskName, int totalSteps) {
                isInGuidanceMode = true;
                showGuidanceButtons(true);

                String message = "I will help you " + taskName + ". " +
                        "This will take " + totalSteps + " steps. Let's begin.";
                ttsManager.speak(message);
                updateStatus("Task: " + taskName);

                // Automatically speak first step
                GuidanceStep firstStep = guidanceEngine.getCurrentStep();
                if (firstStep != null) {
                    speakStep(firstStep);
                }
            }

            @Override
            public void onStepReady(GuidanceStep step, int stepNumber, int totalSteps) {
                speakStep(step);
                updateStepCounter(stepNumber, totalSteps);
            }

            @Override
            public void onTaskCompleted(String taskName) {
                isInGuidanceMode = false;
                showGuidanceButtons(false);

                String message = "Excellent! You have successfully completed the task: " + taskName;
                ttsManager.speakSuccess(message);
                updateStatus("Task completed!");
                tvInstruction.setText("Task completed! Say another command to start.");

                // Save to history
                saveTaskHistory(taskName, true);
            }

            @Override
            public void onTaskFailed(String reason) {
                isInGuidanceMode = false;
                showGuidanceButtons(false);
                ttsManager.speak(reason);
                updateStatus("No task found");
            }
        });

        // Database
        databaseHelper = DatabaseHelper.getInstance(this);

        Log.d(TAG, "All managers initialized");
    }

    /**
     * Speak a guidance step
     */
    private void speakStep(GuidanceStep step) {
        String instruction = step.getInstruction();
        ttsManager.speak(instruction);
        tvInstruction.setText(instruction);

        int stepNum = guidanceEngine.getCurrentStepNumber();
        int total = guidanceEngine.getTotalSteps();
        updateStepCounter(stepNum, total);
    }

    /**
     * Handle voice command
     */
    private void handleVoiceCommand(String command) {
        Log.d(TAG, "Processing command: " + command);
        updateStatus("You said: " + command);

        command = command.toLowerCase().trim();

        // Check for control commands first
        if (command.contains("help")) {
            String helpText = guidanceEngine.getHelpText();
            ttsManager.speakWithPauses(helpText);
            return;
        }

        if (command.contains("stop") || command.contains("cancel")) {
            if (isInGuidanceMode) {
                onCancelButtonClick();
            }
            return;
        }

        if (command.contains("repeat")) {
            if (isInGuidanceMode) {
                onRepeatButtonClick();
            }
            return;
        }

        if (command.contains("next") || command.contains("done") ||
                command.contains("yes") || command.contains("okay")) {
            if (isInGuidanceMode) {
                onNextButtonClick();
            }
            return;
        }

        // Try to start a new task
        boolean taskStarted = guidanceEngine.startGuidance(command);

        if (!taskStarted) {
            // Task not recognized
            updateStatus("Command not understood");
        }
    }

    /**
     * Listen button click
     */
    private void onListenButtonClick() {
        if (!isListening) {
            // Stop any current speech first
            if (ttsManager.isSpeaking()) {
                ttsManager.stop();
            }
            voiceManager.startListening();
        }
    }

    /**
     * Next button click
     */
    private void onNextButtonClick() {
        if (isInGuidanceMode) {
            guidanceEngine.nextStep();
        }
    }

    /**
     * Repeat button click
     */
    private void onRepeatButtonClick() {
        if (isInGuidanceMode) {
            ttsManager.stop();
            guidanceEngine.repeatCurrentStep();
        }
    }

    /**
     * Cancel button click
     */
    private void onCancelButtonClick() {
        if (isInGuidanceMode) {
            guidanceEngine.cancelTask();
            isInGuidanceMode = false;
            showGuidanceButtons(false);
            ttsManager.speak("Task cancelled. What would you like to do next?");
            updateStatus("Task cancelled");
            tvInstruction.setText("Say a command to begin");
        }
    }

    /**
     * Update status text
     */
    private void updateStatus(String status) {
        runOnUiThread(() -> tvStatus.setText(status));
    }

    /**
     * Update step counter
     */
    private void updateStepCounter(int current, int total) {
        runOnUiThread(() -> tvStepCounter.setText("Step " + current + " of " + total));
    }

    /**
     * Show/hide guidance buttons
     */
    private void showGuidanceButtons(boolean show) {
        runOnUiThread(() -> {
            int visibility = show ? View.VISIBLE : View.GONE;
            btnNext.setVisibility(visibility);
            btnRepeat.setVisibility(visibility);
            btnCancel.setVisibility(visibility);
            tvStepCounter.setVisibility(visibility);
        });
    }

    /**
     * Speak welcome message
     */
    private void speakWelcome() {
        String welcome = "Hello! I am your voice assistant. " +
                "Tap the blue button and tell me what you need help with. " +
                "You can say: make a call, send a message, or help for more options.";
        ttsManager.speakWithPauses(welcome);
    }

    /**
     * Save task to history
     */
    private void saveTaskHistory(String taskName, boolean success) {
        int steps = guidanceEngine.getTotalSteps();
        databaseHelper.insertHistory(taskName, "", steps, success, 0);
        Log.d(TAG, "Task history saved: " + taskName);
    }

    /**
     * Setup broadcast receiver for window changes from accessibility service
     * FIXED: Added RECEIVER_NOT_EXPORTED for Android 13+
     */
    private void setupWindowChangeReceiver() {
        windowChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String packageName = intent.getStringExtra(
                        AssistantAccessibilityService.EXTRA_PACKAGE_NAME);

                if (packageName != null && isInGuidanceMode) {
                    Log.d(TAG, "Window changed to: " + packageName);

                    // Check if user reached expected app
                    GuidanceStep currentStep = guidanceEngine.getCurrentStep();
                    if (currentStep != null &&
                            currentStep.getExpectedAppPackage() != null) {

                        if (packageName.equals(currentStep.getExpectedAppPackage())) {
                            // User reached the expected app!
                            ttsManager.speak("Good! You opened the correct app.");
                        }
                    }
                }
            }
        };

        IntentFilter filter = new IntentFilter(
                AssistantAccessibilityService.ACTION_WINDOW_CHANGED);

        // FIXED: Use RECEIVER_NOT_EXPORTED for Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(windowChangeReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(windowChangeReceiver, filter);
        }

        Log.d(TAG, "Window change receiver registered");
    }

    /**
     * Check and request permissions
     */
    private void checkPermissions() {
        String[] permissions = {
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.POST_NOTIFICATIONS
        };

        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (!allGranted) {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (!allGranted) {
                Toast.makeText(this,
                        "Some permissions not granted. App may not work properly.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Clean up resources
        if (voiceManager != null) {
            voiceManager.destroy();
        }

        if (ttsManager != null) {
            ttsManager.shutdown();
        }

        if (windowChangeReceiver != null) {
            unregisterReceiver(windowChangeReceiver);
        }

        Log.d(TAG, "MainActivity destroyed");
    }
}