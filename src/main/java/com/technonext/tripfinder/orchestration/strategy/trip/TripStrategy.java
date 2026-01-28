package com.technonext.tripfinder.orchestration.strategy.trip;

import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.NearByParticipantResponseDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;

public interface TripStrategy {
    TripResponseDTO tripRequestProcess(TripRequestDTO request, String token);
    void tripRequestAddDriverToBidding( TripRequestDTO tripRequest, NearByParticipantResponseDTO event);
}
