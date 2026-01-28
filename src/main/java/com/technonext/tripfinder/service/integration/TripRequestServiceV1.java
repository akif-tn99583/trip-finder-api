package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.ParticipantStatusRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestCancelRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;

public interface TripRequestServiceV1 {
    TripResponseDTO tripRequestProcess(TripRequestDTO tripRequest , String token);
    void handleParticipantResponse(ParticipantStatusRequestDTO request);
    void cancelTrip(TripRequestCancelRequestDTO tripRequestCancelRequest);
}
