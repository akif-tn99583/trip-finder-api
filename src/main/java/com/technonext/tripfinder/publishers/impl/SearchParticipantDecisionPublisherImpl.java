package com.technonext.tripfinder.publishers.impl;

import com.technonext.tripfinder.config.KafkaProperties;
import com.technonext.tripfinder.model.dto.request.TripSearchDecisionEvent;
import com.technonext.tripfinder.publishers.SearchDriverDecisionPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchParticipantDecisionPublisherImpl implements SearchDriverDecisionPublisher {

    private final KafkaTemplate<String, TripSearchDecisionEvent> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    public void publish(String tripRequestId, TripSearchDecisionEvent dto) {
        String topic = kafkaProperties.getTopics().getSearchDecision();
        log.info("Publishing tripRequest end event for decision search driver to {}: {}", topic, dto);
        kafkaTemplate.send(topic, tripRequestId, dto);
    }
}
