package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.request.TripEventsKafkaMessageDTO;
import com.technonext.tripfinder.model.dto.request.VehicleDTO;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.service.integration.NotificationService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of NotificationService using Kafka.
 * TODO: Replace Map<String, Object> with proper Event DTOs once created
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    // TODO: Move these to application.yml under kafka.topics.*
    @Value("${kafka.topics.trip-cancelled:trip.cancelled}")
    private String tripCancelledTopic;

    @Value("${kafka.topics.trip-status-update:ridesharing.trip.tracker.events.topic}")
    private String tripEventsTopic;

    @Override
    public void publishTripCancelled(
            String tripId,
            String cancelledBy,
            String cancellationReason,
            boolean feeApplicable,
            String driverId,
            String riderId,
            TripTracker tripTracker
    ) {
        log.info("Publishing trip cancelled event for trip: {}", tripId);

        // TODO: Replace with proper TripCancelledEventDTO
        Map<String, Object> event = new HashMap<>();
        event.put("trip_id", tripId);
        event.put("cancelled_by", cancelledBy);
        event.put("cancellation_reason", cancellationReason);
        event.put("cancellation_fee_applicable", feeApplicable);
        event.put("cancelled_at", DateTimeUtils.createInstantNow());
        event.put("driver_id", driverId);
        event.put("rider_id", riderId);
        event.put("accepted_at", tripTracker.getPairedAt());
        event.put("service_type", tripTracker.getService().getServiceType());
        event.put("service_option", tripTracker.getService().getServiceOption());
        event.put("service_category", tripTracker.getService().getServiceCategory());
        event.put("trip_type", tripTracker.getService().getTripType());


        try {
            kafkaTemplate.send(tripCancelledTopic, tripId, event);
            log.info("Successfully published trip cancelled event to topic: {}", tripCancelledTopic);
        } catch (Exception e) {
            log.error("Failed to publish trip cancelled event for trip: {}", tripId, e);
            // TODO: Add retry logic or dead letter queue handling
        }
    }

    @Override
    public void publishTripStatusUpdate(
            String tripId,
            String userId,
            String driverId,
            TripStatus tripStatus,
            TripTracker tripTracker
    ) {
        log.info("Publishing trip status update for trip: {} (status: {})", tripId, tripStatus);


        TripEventsKafkaMessageDTO socketMetadata = tripTracker.getSocketMetadata();
        TripEventsKafkaMessageDTO event = TripEventsKafkaMessageDTO.builder()
                .tripId(tripId)
                .tripRequestId(tripTracker.getTripRequestId())
                .tripSearchId(tripTracker.getTripSearchId())
                .userId(tripTracker.getUserId())
                .driverId(tripTracker.getPairedDriverId())
                .tripStatus(tripStatus)
                .finalAgreedFare(tripTracker.getFare().getFinalAgreedFare())
                .preWaitingTime(socketMetadata.getPreWaitingTime())
                .routesName(socketMetadata.getRoutesName())
                .assignedVehicle(VehicleDTO.builder()
                        .serviceType(tripTracker.getService().getServiceType())
                        .serviceOption(tripTracker.getService().getServiceOption())
                        .name(tripTracker.getVehicleName())
                        .brand(tripTracker.getVehicleBrand())
                        .model(tripTracker.getVehicleModel())
                        .color(tripTracker.getVehicleColor())
                        .year(tripTracker.getVehicleYear())
                        .numberPlate(tripTracker.getNumberPlate())
                        .build())
                .locations(socketMetadata.getLocations())
                .userInfo(socketMetadata.getUserInfo())
                .build();

        try {
            kafkaTemplate.send(tripEventsTopic, tripId, event);
            log.info("Successfully published trip status update event to topic: {}", tripEventsTopic);
        } catch (Exception e) {
            log.error("Failed to publish trip status update event for trip: {}", tripId, e);
            // TODO: Add retry logic or dead letter queue handling
        }
    }
}