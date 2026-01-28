package com.technonext.tripfinder.publishers;

import com.technonext.tripfinder.model.dto.request.NearbyParticipantRequestDTOV2;
import com.technonext.tripfinder.model.dto.request.TripSearchDecisionEvent;

public interface SearchDriverDecisionPublisher {
    void publish(String tripRequestId, TripSearchDecisionEvent dto);
}
