package com.technonext.tripfinder.service.trip;

import com.technonext.tripfinder.model.dto.request.UserTripStatusRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripCurrentStatusResponseDTO;

public interface TripCurrentStatus {
    TripCurrentStatusResponseDTO getTripCurrentStatus(UserTripStatusRequestDTO request, String token);
}
