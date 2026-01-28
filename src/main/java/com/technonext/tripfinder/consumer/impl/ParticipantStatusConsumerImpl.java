package com.technonext.tripfinder.consumer.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.consumer.ParticipantStatusConsumer;
import com.technonext.tripfinder.model.dto.request.ParticipantStatusRequestDTO;
import com.technonext.tripfinder.service.trip.request.TripRequestParticipantResponseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParticipantStatusConsumerImpl implements ParticipantStatusConsumer {

    private final TripRequestParticipantResponseService tripRequestService;
    private final ObjectMapper objectMapper;

    @Override
    @KafkaListener(
            topics = "${kafka.topics.tripRequestParticipantStatus}",
            groupId = "${kafka.groups.tripFinderService}"
    )
    public void consume(String message) {
        try {
            ParticipantStatusRequestDTO event = objectMapper.readValue(message, ParticipantStatusRequestDTO.class);
            log.info("✅ Consumed Participant Status: tripRequestId={}, participantId={}, type={}, status={}",
                    event.getTripRequestId(),
                    event.getParticipantId(),
                    event.getParticipantType(),
                    event.getStatus());

            tripRequestService.handleParticipantResponse(event);

        } catch (Exception e) {
            log.error("❌ Failed to process participant status message: {}", message, e);
        }
    }
}