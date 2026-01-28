package com.technonext.tripfinder.service.trip.request;

import com.technonext.tripfinder.model.dto.request.TripRequestCancelRequestDTO;
import com.technonext.tripfinder.model.dto.response.BiddingResponseDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;

/**
 * Service responsible for handling trip request cancellation logic.
 *
 * Provides functionality for:
 * 1. Cancelling an active trip request based on given data and rules.
 * 2. Triggering continued participant search for a trip that is still in "searching" state.
 */
public interface TripRequestCancelService {
    /**
     * Cancels an ongoing trip request.
     * Applies validation rules and updates trip lifecycle state accordingly.
     *
     * @param request DTO containing tripRequestId, user/participant info, reason, timestamps, etc.
     */
    void cancelTrip(TripRequestCancelRequestDTO request);

    /**
     * Continues searching for available participants (drivers/delivery)
     * when the system determines that the request should remain active.
     *
     * @param tripRequestId Unique ID of the trip request that should remain in searching mode
     */
    TripResponseDTO stillSearchParticipant(String tripRequestId, String sessionId, String token);
}
