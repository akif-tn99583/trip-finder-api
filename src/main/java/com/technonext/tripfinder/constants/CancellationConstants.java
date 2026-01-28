package com.technonext.tripfinder.constants;

/**
 * Constants for trip cancellation and fee calculation logic.
 * Centralized configuration for all radius and threshold values.
 */
public class CancellationConstants {

    // Radius values (in meters)
    public static final double ARRIVED_RADIUS_METERS = 100.0;
    public static final double NEARBY_RADIUS_METERS = 100.0;
    public static final double CANCEL_RADIUS_METERS = 200.0;
    public static final double FEE_RADIUS_METERS = 200.0; // Radius within which fees may apply

    // Journey type threshold (in meters)
    public static final double SHORT_JOURNEY_THRESHOLD_METERS = 700.0;

    // Travel progress threshold (percentage)
    public static final double TRAVEL_PERCENTAGE_THRESHOLD = 0.70; // 70%

    // Waiting time threshold (in minutes)
    public static final long MINIMUM_WAITING_MINUTES = 5L;

    // Private constructor to prevent instantiation
    private CancellationConstants() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}