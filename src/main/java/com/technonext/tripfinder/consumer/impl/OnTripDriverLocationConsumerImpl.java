package com.technonext.tripfinder.consumer.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.consumer.OnTripDriverLocationConsumer;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.service.trip.track.impl.TripTrackerCurrentStatusServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class OnTripDriverLocationConsumerImpl implements OnTripDriverLocationConsumer {

    private final ObjectMapper objectMapper;
    private final TripTrackerCurrentStatusServiceImpl tripTrackerCurrentStatusService;

    @Override
    @KafkaListener(topics = "${kafka.topics.onTripDriverLocation}",
                   groupId = "${kafka.groups.tripFinderService}")
    public void consumeDriverLocation(String message) {
        try {
            ParticipantResponseDTO onTripDriverLocationEvent = objectMapper.readValue(message, ParticipantResponseDTO.class);
            String tripId = onTripDriverLocationEvent.getLocationContext().get("trip_id").toString();
            log.info("✅ Consumed on trip driver's location : tripId = {}", tripId);

            tripTrackerCurrentStatusService.processEtaUpdate(onTripDriverLocationEvent, tripId);

            log.info("Updated Eta for tripId = {}", tripId);


        } catch (Exception e) {
            log.error("❌ Failed to process participant status message: {}", message, e);
        }

    }
}
