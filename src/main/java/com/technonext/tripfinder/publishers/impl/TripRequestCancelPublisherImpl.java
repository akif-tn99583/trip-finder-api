package com.technonext.tripfinder.publishers.impl;

import com.technonext.tripfinder.config.KafkaProperties;
import com.technonext.tripfinder.model.dto.request.TripRequestCancelKafkaMessageDTO;
import com.technonext.tripfinder.publishers.TripRequestCancelPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripRequestCancelPublisherImpl implements TripRequestCancelPublisher {

    private final KafkaTemplate<String, TripRequestCancelKafkaMessageDTO> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    public void publish(String userId, TripRequestCancelKafkaMessageDTO dto) {
        String topic = kafkaProperties.getTopics().getTripCancel();
        log.info("Publishing trip request cancel event to {}: {}", topic, dto);
        kafkaTemplate.send(topic, userId, dto);
    }
}

