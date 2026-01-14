package com.example.elderlyassistant.models;

/**
 * Model class representing a single step in a guidance task
 * Each step contains the instruction to speak and optional app context
 */
public class GuidanceStep {

    private String instruction;          // The verbal instruction to speak
    private String expectedAppPackage;   // Expected app package name (null if any app)
    private boolean requiresConfirmation; // Wait for user confirmation before next step

    /**
     * Constructor for a guidance step
     *
     * @param instruction The text instruction to speak to the user
     * @param expectedAppPackage The app package we expect user to be in (can be null)
     * @param requiresConfirmation Whether to wait for user confirmation
     */
    public GuidanceStep(String instruction, String expectedAppPackage,
                        boolean requiresConfirmation) {
        this.instruction = instruction;
        this.expectedAppPackage = expectedAppPackage;
        this.requiresConfirmation = requiresConfirmation;
    }

    // Getters
    public String getInstruction() {
        return instruction;
    }

    public String getExpectedAppPackage() {
        return expectedAppPackage;
    }

    public boolean requiresConfirmation() {
        return requiresConfirmation;
    }

    // Setters
    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    public void setExpectedAppPackage(String expectedAppPackage) {
        this.expectedAppPackage = expectedAppPackage;
    }

    public void setRequiresConfirmation(boolean requiresConfirmation) {
        this.requiresConfirmation = requiresConfirmation;
    }
}