package com.technonext.tripfinder.publishers;

import com.technonext.tripfinder.model.dto.request.TripTrackerDTO;

public interface TripEndPublisher {
    void publish(String tripId, TripTrackerDTO dto);
}
