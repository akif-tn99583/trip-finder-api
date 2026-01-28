package com.technonext.tripfinder.consumer.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.config.KafkaProperties;
import com.technonext.tripfinder.consumer.NearbyParticipantConsumer;
import com.technonext.tripfinder.mapper.TripRequestDtoConverter;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.NearByParticipantResponseDTO;
import com.technonext.tripfinder.model.entity.TripRequest;
import com.technonext.tripfinder.repository.TripRequestRepository;
import com.technonext.tripfinder.orchestration.resolver.TripStrategyResolver;
import com.technonext.tripfinder.orchestration.strategy.trip.TripStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NearbyParticipantConsumerImpl implements NearbyParticipantConsumer {

    private final ObjectMapper objectMapper;
    private final KafkaProperties kafkaProperties;
    private final TripStrategyResolver strategyResolver;
    private final TripRequestRepository tripRequestRepository;

    @Override
    @KafkaListener(
            topics = "${kafka.topics.driverFound}",
            groupId = "${kafka.groups.tripFinderService}"
    )
    public void consume(String message) {
        try {
            NearByParticipantResponseDTO event = objectMapper.readValue(message, NearByParticipantResponseDTO.class);
            log.info("✅ Consumed driver search | tripRequestId={} | payload=\n{}",
                    event.getTripRequestId(),
                    objectMapper
                            .writerWithDefaultPrettyPrinter()
                            .writeValueAsString(event)
            );

            TripRequest tripRequestEntity = tripRequestRepository.findByClientTripRequestId(event.getTripRequestId());
            TripRequestDTO tripRequest = TripRequestDtoConverter.toDTO(tripRequestEntity);

            // Pick the correct strategy (OnDemand / Scheduled + Booking + TripType)
            TripStrategy strategy = strategyResolver.resolve(tripRequest);

            // Delegate to strategy
            strategy.tripRequestAddDriverToBidding(tripRequest, event);

        } catch (Exception e) {
            log.error("❌ Failed to process participant status message: {}", message, e);
        }
    }

}
