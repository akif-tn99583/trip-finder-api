package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.entity.TripTracker;

/**
 * Service interface for publishing trip-related notifications via Kafka
 */
public interface NotificationService {

    /**
     * Publish trip cancelled event
     * Consumed by: accounts-service (for fee processing)
     *
     * @param tripId Trip ID
     * @param cancelledBy Who cancelled (DRIVER/RIDER)
     * @param cancellationReason Reason for cancellation
     * @param feeApplicable Whether cancellation fee is applicable
     * @param driverId Driver ID
     * @param riderId Rider ID
     */
    void publishTripCancelled(
            String tripId,
            String cancelledBy,
            String cancellationReason,
            boolean feeApplicable,
            String driverId,
            String riderId,
            TripTracker tripTracker
    );

    /**
     * Publish trip status update event
     * Consumed by: websocket-gateway (for real-time client updates)
     * Uses existing TripEventsKafkaMessageDTO
     *
     * @param tripId Trip ID
     * @param userId User/Rider ID
     * @param driverId Driver ID
     * @param tripStatus New trip status
     */
    void publishTripStatusUpdate(
            String tripId,
            String userId,
            String driverId,
            TripStatus tripStatus,
            TripTracker tripTracker
    );
}
