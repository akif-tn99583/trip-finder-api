package com.technonext.tripfinder.publishers;

import com.technonext.tripfinder.model.dto.request.TripRequestCancelKafkaMessageDTO;
import com.technonext.tripfinder.model.dto.request.TripSearchKafkaMessageDTO;

public interface TripRequestCancelPublisher {
    void publish(String userId, TripRequestCancelKafkaMessageDTO dto);
}
