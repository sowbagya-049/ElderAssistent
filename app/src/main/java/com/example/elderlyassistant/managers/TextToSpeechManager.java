package com.example.elderlyassistant.managers;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.HashMap;
import java.util.Locale;

/**
 * Manages Text-to-Speech (TTS) functionality
 * Speaks instructions and responses to the user in a clear, slow manner
 * Optimized for elderly users with configurable speech rate and pitch
 */
public class TextToSpeechManager {

    private static final String TAG = "TTSManager";

    private Context context;
    private TextToSpeech textToSpeech;
    private boolean isInitialized = false;
    private TTSListener listener;

    // Default settings for elderly users (slower, clearer speech)
    private float speechRate = 0.8f;  // 0.5 to 1.5 (1.0 is normal)
    private float pitch = 1.0f;       // 0.5 to 2.0 (1.0 is normal)

    /**
     * Interface for TTS callbacks
     */
    public interface TTSListener {
        void onSpeechStart(String text);
        void onSpeechComplete(String text);
        void onSpeechError(String text);
    }

    public TextToSpeechManager(Context context) {
        this.context = context;
        initializeTTS();
    }

    /**
     * Initialize Text-to-Speech engine
     */
    private void initializeTTS() {
        textToSpeech = new TextToSpeech(context, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    // Set language to English (US)
                    int result = textToSpeech.setLanguage(Locale.US);

                    if (result == TextToSpeech.LANG_MISSING_DATA ||
                            result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.e(TAG, "Language not supported");
                        isInitialized = false;
                    } else {
                        // Configure TTS for elderly users
                        textToSpeech.setSpeechRate(speechRate);
                        textToSpeech.setPitch(pitch);

                        // Set utterance progress listener
                        textToSpeech.setOnUtteranceProgressListener(
                                new UtteranceProgressListener() {
                                    @Override
                                    public void onStart(String utteranceId) {
                                        Log.d(TAG, "Speech started: " + utteranceId);
                                        if (listener != null) {
                                            listener.onSpeechStart(utteranceId);
                                        }
                                    }

                                    @Override
                                    public void onDone(String utteranceId) {
                                        Log.d(TAG, "Speech completed: " + utteranceId);
                                        if (listener != null) {
                                            listener.onSpeechComplete(utteranceId);
                                        }
                                    }

                                    @Override
                                    public void onError(String utteranceId) {
                                        Log.e(TAG, "Speech error: " + utteranceId);
                                        if (listener != null) {
                                            listener.onSpeechError(utteranceId);
                                        }
                                    }
                                });

                        isInitialized = true;
                        Log.d(TAG, "TTS initialized successfully");
                    }
                } else {
                    Log.e(TAG, "TTS initialization failed");
                    isInitialized = false;
                }
            }
        });
    }

    /**
     * Speak text immediately (interrupts any ongoing speech)
     */
    public void speak(String text) {
        if (isInitialized && textToSpeech != null) {
            Log.d(TAG, "Speaking: " + text);

            // Generate unique ID for this utterance
            String utteranceId = "tts_" + System.currentTimeMillis();

            // Speak with QUEUE_FLUSH (interrupt current speech)
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId);
        } else {
            Log.e(TAG, "TTS not initialized, cannot speak");
        }
    }

    /**
     * Add text to speech queue (waits for current speech to finish)
     */
    public void speakQueued(String text) {
        if (isInitialized && textToSpeech != null) {
            Log.d(TAG, "Adding to queue: " + text);

            String utteranceId = "tts_" + System.currentTimeMillis();

            // Speak with QUEUE_ADD (wait for current speech)
            textToSpeech.speak(text, TextToSpeech.QUEUE_ADD, null, utteranceId);
        } else {
            Log.e(TAG, "TTS not initialized, cannot speak");
        }
    }

    /**
     * Speak with pause between sentences for better comprehension
     */
    public void speakWithPauses(String text) {
        if (isInitialized && textToSpeech != null) {
            // Split text into sentences
            String[] sentences = text.split("\\.");

            for (int i = 0; i < sentences.length; i++) {
                String sentence = sentences[i].trim();
                if (!sentence.isEmpty()) {
                    speakQueued(sentence + ".");

                    // Add pause between sentences (except last one)
                    if (i < sentences.length - 1) {
                        playSilence(500); // 500ms pause
                    }
                }
            }
        }
    }

    /**
     * Play silence for specified duration (creates pause)
     */
    private void playSilence(long durationMs) {
        if (isInitialized && textToSpeech != null) {
            String utteranceId = "silence_" + System.currentTimeMillis();
            textToSpeech.playSilentUtterance(durationMs, TextToSpeech.QUEUE_ADD,
                    utteranceId);
        }
    }

    /**
     * Stop speaking immediately
     */
    public void stop() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            Log.d(TAG, "Speech stopped");
        }
    }

    /**
     * Check if TTS is currently speaking
     */
    public boolean isSpeaking() {
        return textToSpeech != null && textToSpeech.isSpeaking();
    }

    /**
     * Set speech rate (0.5 = very slow, 1.0 = normal, 1.5 = fast)
     */
    public void setSpeechRate(float rate) {
        this.speechRate = Math.max(0.5f, Math.min(1.5f, rate));
        if (isInitialized && textToSpeech != null) {
            textToSpeech.setSpeechRate(this.speechRate);
            Log.d(TAG, "Speech rate set to: " + this.speechRate);
        }
    }

    /**
     * Set voice pitch (0.5 = low, 1.0 = normal, 2.0 = high)
     */
    public void setPitch(float pitch) {
        this.pitch = Math.max(0.5f, Math.min(2.0f, pitch));
        if (isInitialized && textToSpeech != null) {
            textToSpeech.setPitch(this.pitch);
            Log.d(TAG, "Pitch set to: " + this.pitch);
        }
    }

    /**
     * Get current speech rate
     */
    public float getSpeechRate() {
        return speechRate;
    }

    /**
     * Get current pitch
     */
    public float getPitch() {
        return pitch;
    }

    /**
     * Set TTS listener for callbacks
     */
    public void setListener(TTSListener listener) {
        this.listener = listener;
    }

    /**
     * Check if TTS is initialized and ready
     */
    public boolean isReady() {
        return isInitialized;
    }

    /**
     * Release TTS resources when done
     * IMPORTANT: Call this in onDestroy() of your Activity
     */
    public void shutdown() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
            isInitialized = false;
            Log.d(TAG, "TTS shutdown");
        }
    }

    /**
     * Speak a numbered list of instructions
     * Example: "Step 1. Open the app. Step 2. Tap the button."
     */
    public void speakInstructionList(String[] instructions) {
        if (isInitialized && textToSpeech != null) {
            for (int i = 0; i < instructions.length; i++) {
                String instruction = "Step " + (i + 1) + ". " + instructions[i];
                speakQueued(instruction);
                playSilence(800); // Pause between steps
            }
        }
    }

    /**
     * Speak a confirmation question and wait for response
     */
    public void speakConfirmation(String question) {
        speak(question + " Please say yes or no.");
    }

    /**
     * Speak an error message with emphasis
     */
    public void speakError(String errorMessage) {
        speak("I'm sorry. " + errorMessage + " Let's try again.");
    }

    /**
     * Speak a success message
     */
    public void speakSuccess(String successMessage) {
        speak("Great! " + successMessage);
    }

    /**
     * Spell out text character by character (useful for phone numbers, etc.)
     */
    public void spellOut(String text) {
        if (isInitialized && textToSpeech != null) {
            for (char c : text.toCharArray()) {
                speakQueued(String.valueOf(c));
                playSilence(300);
            }
        }
    }
}