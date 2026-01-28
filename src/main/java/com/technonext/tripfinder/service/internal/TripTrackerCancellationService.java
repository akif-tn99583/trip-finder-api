package com.technonext.tripfinder.service.internal;


import com.technonext.tripfinder.model.dto.request.TripTrackerCancelRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripTrackerRadiusRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripTrackerCancelResponseDTO;
import com.technonext.tripfinder.model.dto.response.TripTrackerRadiusResponseDTO;

/**
 * Service interface for trip cancellation operations
 */
public interface TripTrackerCancellationService {
    /**
     * Get all radius values for a trip (arrived, nearby, cancel)
     * Used by GET Radius API
     *
     * @param request Request containing trip and location details
     * @return Response with all three radius values
     */
    TripTrackerRadiusResponseDTO getRadii(TripTrackerRadiusRequestDTO request);

    /**
     * Cancel a trip with validation and notifications
     *
     * @param tripId Trip ID to cancel
     * @param request Cancellation request details
     * @return Cancellation response with result
     */
    TripTrackerCancelResponseDTO cancelTrip(String tripId, TripTrackerCancelRequestDTO request);
}
