package com.example.elderlyassistant.managers;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Manages Speech-to-Text (Voice Recognition)
 * Converts user's spoken commands into text for processing
 */
public class VoiceRecognitionManager {

    private static final String TAG = "VoiceRecognition";

    private Context context;
    private SpeechRecognizer speechRecognizer;
    private VoiceRecognitionListener listener;
    private boolean isListening = false;

    /**
     * Interface to communicate voice recognition results
     */
    public interface VoiceRecognitionListener {
        void onSpeechResult(String spokenText);
        void onSpeechError(String errorMessage);
        void onSpeechStart();
        void onSpeechEnd();
    }

    public VoiceRecognitionManager(Context context) {
        this.context = context;
        initializeSpeechRecognizer();
    }

    /**
     * Initialize the Speech Recognizer
     */
    private void initializeSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {
                    Log.d(TAG, "Ready for speech");
                    isListening = true;
                    if (listener != null) {
                        listener.onSpeechStart();
                    }
                }

                @Override
                public void onBeginningOfSpeech() {
                    Log.d(TAG, "Speech started");
                }

                @Override
                public void onRmsChanged(float rmsdB) {
                    // Audio level changed (can be used for visual feedback)
                }

                @Override
                public void onBufferReceived(byte[] buffer) {
                    // Partial audio received
                }

                @Override
                public void onEndOfSpeech() {
                    Log.d(TAG, "Speech ended");
                    isListening = false;
                    if (listener != null) {
                        listener.onSpeechEnd();
                    }
                }

                @Override
                public void onError(int error) {
                    isListening = false;
                    String errorMessage = getErrorText(error);
                    Log.e(TAG, "Speech recognition error: " + errorMessage);

                    if (listener != null) {
                        listener.onSpeechError(errorMessage);
                    }
                }

                @Override
                public void onResults(Bundle results) {
                    // Get all recognized text possibilities
                    ArrayList<String> matches = results.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION);

                    if (matches != null && !matches.isEmpty()) {
                        String spokenText = matches.get(0); // Get most confident result
                        Log.d(TAG, "Recognized: " + spokenText);

                        if (listener != null) {
                            listener.onSpeechResult(spokenText);
                        }
                    }
                }

                @Override
                public void onPartialResults(Bundle partialResults) {
                    // Partial results available (real-time)
                }

                @Override
                public void onEvent(int eventType, Bundle params) {
                    // Reserved for future events
                }
            });

            Log.d(TAG, "Speech Recognizer initialized");
        } else {
            Log.e(TAG, "Speech Recognition not available on this device");
            Toast.makeText(context, "Voice recognition not available",
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Start listening to user's voice
     */
    public void startListening() {
        if (speechRecognizer != null && !isListening) {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

            // Use free-form speech recognition
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

            // Set language to English (can be made configurable)
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

            // Prompt user
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT,
                    "Please speak your command slowly and clearly");

            // Request partial results for better UX
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);

            // Prefer offline recognition if available
            intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);

            speechRecognizer.startListening(intent);
            Log.d(TAG, "Started listening...");
        } else if (isListening) {
            Log.w(TAG, "Already listening");
        }
    }

    /**
     * Stop listening
     */
    public void stopListening() {
        if (speechRecognizer != null && isListening) {
            speechRecognizer.stopListening();
            isListening = false;
            Log.d(TAG, "Stopped listening");
        }
    }

    /**
     * Cancel listening
     */
    public void cancel() {
        if (speechRecognizer != null) {
            speechRecognizer.cancel();
            isListening = false;
            Log.d(TAG, "Cancelled listening");
        }
    }

    /**
     * Set listener for callbacks
     */
    public void setListener(VoiceRecognitionListener listener) {
        this.listener = listener;
    }

    /**
     * Check if currently listening
     */
    public boolean isListening() {
        return isListening;
    }

    /**
     * Release resources when done
     */
    public void destroy() {
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
            speechRecognizer = null;
            Log.d(TAG, "Speech Recognizer destroyed");
        }
    }

    /**
     * Convert error codes to user-friendly messages
     */
    private String getErrorText(int errorCode) {
        switch (errorCode) {
            case SpeechRecognizer.ERROR_AUDIO:
                return "Audio recording error. Please check your microphone.";
            case SpeechRecognizer.ERROR_CLIENT:
                return "Client error. Please try again.";
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                return "Microphone permission not granted.";
            case SpeechRecognizer.ERROR_NETWORK:
                return "Network error. Please check your connection.";
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                return "Network timeout. Please try again.";
            case SpeechRecognizer.ERROR_NO_MATCH:
                return "No speech detected. Please speak clearly.";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                return "Speech recognizer is busy. Please wait.";
            case SpeechRecognizer.ERROR_SERVER:
                return "Server error. Please try again later.";
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                return "No speech detected. Please try again.";
            default:
                return "Unknown error occurred.";
        }
    }
}