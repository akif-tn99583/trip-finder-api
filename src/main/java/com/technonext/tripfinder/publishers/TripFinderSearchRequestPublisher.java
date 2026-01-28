package com.technonext.tripfinder.publishers;


import com.technonext.tripfinder.model.dto.request.TripSearchKafkaMessageDTO;

public interface TripFinderSearchRequestPublisher {
    void publish(String userId, TripSearchKafkaMessageDTO dto);
}

