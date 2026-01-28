package com.technonext.tripfinder.consumer.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.consumer.UserToDriverRatingConsumer;
import com.technonext.tripfinder.model.dto.RatingSubmittedEvent;
import com.technonext.tripfinder.service.internal.RatingEventService;
import com.technonext.tripfinder.service.internal.impl.RatingEventServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserToDriverRatingConsumerImpl implements UserToDriverRatingConsumer {

    private final ObjectMapper objectMapper;
    private final RatingEventService ratingEventService;

    @Override
    @KafkaListener(
            topics = "${kafka.topics.userToDriverRatedEvent}",
            groupId = "${kafka.groups.tripFinderService}"
    )
    public void consumeRatingFromUser(String message) {
        // Implementation logic to process user to driver rating message

        try{
            log.info("✅ Consumed user to driver rating message: {}", message);

            RatingSubmittedEvent userToDriverRatingEvent = objectMapper.readValue(message, RatingSubmittedEvent.class);

            ratingEventService.userRatingEvent(userToDriverRatingEvent);

        } catch (Exception e) {
            log.error("❌ Failed to process user to driver rating message: {}", message, e);
        }

    }

}
