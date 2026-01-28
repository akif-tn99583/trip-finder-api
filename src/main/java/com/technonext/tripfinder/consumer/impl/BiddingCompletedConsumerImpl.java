package com.technonext.tripfinder.consumer.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.consumer.BiddingCompletedConsumer;
import com.technonext.tripfinder.model.dto.request.ParticipantStatusRequestDTO;
import com.technonext.tripfinder.model.dto.response.SessionCompletedEvent;
import com.technonext.tripfinder.service.trip.request.TripRequestParticipantResponseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class BiddingCompletedConsumerImpl implements BiddingCompletedConsumer {
//
//    private final TripRequestParticipantResponseService tripRequestService;
//    private final ObjectMapper objectMapper;
//
//    @Override
//    @KafkaListener(
//            topics = "${kafka.topics.biddingCompleted}",
//            groupId = "${kafka.groups.tripRequestParticipantStatus}"
//    )
//    public void consume(String message) {
//        try {
//            SessionCompletedEvent event = objectMapper.readValue(message, SessionCompletedEvent.class);
//            log.info("✅ Consumed Bidding Completed Event: session id ={}",
//                    event.getSessionId());
//            tripRequestService.handleAcceptedBiddingEnd(event);
//
//        } catch (Exception e) {
//            log.error("❌ Failed to process during consume Bidding Completed Event: {}", message, e);
//        }
//    }
//}
