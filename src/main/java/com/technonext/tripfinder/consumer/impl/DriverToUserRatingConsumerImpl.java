package com.technonext.tripfinder.consumer.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.consumer.DriverToUserRatingConsumer;
import com.technonext.tripfinder.model.dto.RatingSubmittedEvent;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.service.internal.RatingEventService;
import com.technonext.tripfinder.service.internal.impl.RatingEventServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverToUserRatingConsumerImpl implements DriverToUserRatingConsumer {
    private final ObjectMapper objectMapper;
    private final RatingEventService ratingEventService;

    @Override
    @KafkaListener(
            topics = "${kafka.topics.driverToUserRatedEvent}",
            groupId = "${kafka.groups.tripFinderService}"
    )
    public void consumeRatingFromDriver(String message) {
        // Implementation for consuming driver to user rating messages

        try{
            log.info("✅ Consumed driver to user rating message: {}", message);

            RatingSubmittedEvent driverToUserRatingEvent = objectMapper.readValue(message, RatingSubmittedEvent.class);

            ratingEventService.driverRatingEvent(driverToUserRatingEvent);


        } catch (Exception e) {
            log.error("❌ Failed to process driver to user rating message: {}", message, e);
        }

    }


}
