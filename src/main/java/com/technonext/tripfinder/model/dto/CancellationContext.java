package com.technonext.tripfinder.model.dto;

import com.technonext.tripfinder.enam.CancelledBy;
import com.technonext.tripfinder.enam.TripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Internal DTO to hold context for cancellation rule evaluation.
 * This is NOT exposed via API, only used internally by rule engine.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancellationContext {
    private String tripId;
    private CancelledBy cancelledBy;
    private TripStatus currentTripStatus;

    // Location data
    private LatLng startLocation;              // Driver's location when trip was paired/tagged
    private LatLng currentLocation;            // Driver's current location
    private LatLng pickupLocation;             // Pickup point location

    // Distance data
    private Double currentToPickupDistance;    // Distance from current location to pickup (meters)
    private Double distanceTravelled;          // Distance travelled from start to current (meters)
    private Double totalDistance;              // Total journey distance from start to pickup (meters)

    // Calculated radii
    private Double arrivedRadiusMeters;        // Calculated arrived radius
    private Double nearbyRadiusMeters;         // Calculated nearby radius
    private Double cancelRadiusMeters;         // Calculated cancel radius

    // Time data
    private LocalDateTime driverArrivalTime;   // When driver arrived at pickup
    private LocalDateTime cancellationRequestTime; // When cancellation was requested
    private Long waitingTimeInMinutes;         // How long driver has been waiting

    // Other
    private String cancellationReason;         // Reason provided for cancellation
}