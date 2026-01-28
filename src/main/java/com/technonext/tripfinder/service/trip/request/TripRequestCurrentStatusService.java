package com.technonext.tripfinder.service.trip.request;

import com.technonext.tripfinder.model.dto.TripRequestResponseDTO;
import com.technonext.tripfinder.model.dto.request.UserTripStatusRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;

public interface TripRequestCurrentStatusService {
    /**
     * Retrieves the current status of an existing trip request.
     *
     * @param request The request containing identifiers to fetch the trip status.
     */
    TripRequestResponseDTO tripRequestCurrentStatus(UserTripStatusRequestDTO request);
}
