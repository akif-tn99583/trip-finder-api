package com.technonext.tripfinder.service.integration.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.config.KafkaProperties;
import com.technonext.tripfinder.enam.ActionType;
import com.technonext.tripfinder.enam.Channel;
import com.technonext.tripfinder.enam.ReceiverType;
import com.technonext.tripfinder.model.dto.request.NotificationEvent;
import com.technonext.tripfinder.model.dto.request.PushPayload;
import com.technonext.tripfinder.utils.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Log4j2
public class PushNotificationServiceImpl {

    private final ObjectMapper objectMapper;
    private final KafkaProperties kafkaProperties;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public NotificationEvent buildPushNotificationEvent(Channel channel,
                                                        String recipient,
                                                        String title,
                                                        String body,
                                                        Object data,
                                                        ReceiverType receiverType,
                                                        ActionType actionType) {
        String eventId = "evt-" + System.currentTimeMillis();
        String traceId = "trace-" + channel.name().toLowerCase() + "-" + UUID.randomUUID();


        return NotificationEvent.builder()
                .eventId(eventId)
                .traceId(traceId)
                .userId(recipient)
                .channels(Collections.singleton(Channel.PUSH))
                .templateCode(switch (channel) {
                    case SMS -> "MOBILE_OTP";
                    case EMAIL -> "EMAIL_OTP";
                    case PUSH -> "PUSH_MESSAGE";
                })
                .locale("en_US")
                .scheduleAt(DateTimeUtils.createInstantNow())
                .attrs(Map.of("source", "TripService"))
                .push(buildPushPayload(eventId, recipient, title, body, data, receiverType, actionType))
                .build();

    }

    private PushPayload buildPushPayload(String eventId,
                                         String receiverId,
                                         String title,
                                         String body,
                                         Object data,
                                         ReceiverType receiverType,
                                         ActionType actionType)
    {
        return PushPayload.builder()
                .eventId(eventId)
                .receiverId(receiverId)
                .title(title)
                .body(body)
                .receiver(receiverType)
                .payload(mapToData(data))
                .actionType(actionType.name())
                .build();
    }

    private Map<String, Object> mapToData(Object payload) {
        if (payload == null) {
            return Map.of();
        }

        return objectMapper.convertValue(
                payload,
                new TypeReference<>() {
                }
        );
    }


    public void publishPushNotification(NotificationEvent notificationEvent) {
        String pushNotificationTopic = kafkaProperties.getTopics().getPushNotification();
        String key = notificationEvent.getUserId() + "-" + System.currentTimeMillis();
        log.info("Publishing push notification event to {}: with data -> {}", pushNotificationTopic, notificationEvent);
        kafkaTemplate.send(pushNotificationTopic, key, notificationEvent);
    }


}
