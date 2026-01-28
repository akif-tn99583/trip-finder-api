package com.technonext.tripfinder.publishers.impl;

import com.technonext.tripfinder.config.KafkaProperties;
import com.technonext.tripfinder.model.dto.request.TripTrackerDTO;
import com.technonext.tripfinder.publishers.TripEndPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripEndPublisherImpl implements TripEndPublisher {

    private final KafkaTemplate<String, TripTrackerDTO> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    public void publish(String userId, TripTrackerDTO dto) {
        String topic = kafkaProperties.getTopics().getTripEnd();
        log.info("Publishing trip end event to {}: {}", topic, dto);
        kafkaTemplate.send(topic, userId, dto);
    }
}
