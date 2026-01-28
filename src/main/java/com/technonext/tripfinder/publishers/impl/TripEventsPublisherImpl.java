package com.technonext.tripfinder.publishers.impl;

import com.technonext.tripfinder.config.KafkaProperties;
import com.technonext.tripfinder.model.dto.request.TripEventsKafkaMessageDTO;
import com.technonext.tripfinder.publishers.TripEventsPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripEventsPublisherImpl implements TripEventsPublisher {

    private final KafkaTemplate<String, TripEventsKafkaMessageDTO> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    public void publish(String userId, TripEventsKafkaMessageDTO dto) {
        String topic = kafkaProperties.getTopics().getTripEvents();
        log.info("Publishing trip event to topic: {}", topic);
        kafkaTemplate.send(topic, userId, dto);
    }

    @Override
    public void publishForEtaUpdate(String userId, TripEventsKafkaMessageDTO dto) {
        String topic = kafkaProperties.getTopics().getTripEtaUpdateEvents();
        log.info("Publishing trip eta event to topic: {}", topic);
        kafkaTemplate.send(topic, userId, dto);
    }

}
