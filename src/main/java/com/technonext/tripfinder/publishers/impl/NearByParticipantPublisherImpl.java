package com.technonext.tripfinder.publishers.impl;

import com.technonext.tripfinder.config.KafkaProperties;
import com.technonext.tripfinder.model.dto.request.NearbyParticipantRequestDTOV2;
import com.technonext.tripfinder.publishers.NearByParticipantPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class NearByParticipantPublisherImpl implements NearByParticipantPublisher {

    private final KafkaTemplate<String, NearbyParticipantRequestDTOV2> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    public void publish(String tripRequestId, NearbyParticipantRequestDTOV2 dto) {
        String topic = kafkaProperties.getTopics().getDriverSearch();
        log.info("Publishing tripRequest end event for driver search to {}: {}", topic, dto);
        kafkaTemplate.send(topic, tripRequestId, dto);
    }
}
