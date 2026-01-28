package com.technonext.tripfinder.publishers.impl;

import com.technonext.tripfinder.config.KafkaProperties;
import com.technonext.tripfinder.model.dto.request.TripSearchKafkaMessageDTO;
import com.technonext.tripfinder.publishers.TripFinderSearchRequestPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripFinderSearchRequestPublisherImpl implements TripFinderSearchRequestPublisher {

    private final KafkaTemplate<String, TripSearchKafkaMessageDTO> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    public void publish(String userId, TripSearchKafkaMessageDTO dto) {
        String topic = kafkaProperties.getTopics().getTripSearch();
        log.info("Publishing User event to {}: {}", topic, dto);
        kafkaTemplate.send(topic, userId, dto);
    }
}

