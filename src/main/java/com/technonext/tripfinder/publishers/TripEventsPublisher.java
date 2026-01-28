package com.technonext.tripfinder.publishers;

import com.technonext.tripfinder.model.dto.request.TripEventsKafkaMessageDTO;

public interface TripEventsPublisher {
    void publish(String tripId, TripEventsKafkaMessageDTO dto);

    void publishForEtaUpdate(String userId, TripEventsKafkaMessageDTO dto);
}
