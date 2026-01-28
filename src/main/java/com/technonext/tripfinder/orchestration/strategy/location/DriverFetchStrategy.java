package com.technonext.tripfinder.orchestration.strategy.location;

import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;

import java.util.List;

public interface DriverFetchStrategy {
    void tripRequestPublisherForDriverFetch(TripRequestDTO tripRequest);
}