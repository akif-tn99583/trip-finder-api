package com.technonext.tripfinder.service.trip.request;

import com.technonext.tripfinder.model.dto.request.ParticipantStatusRequestDTO;
import com.technonext.tripfinder.model.dto.response.SessionCompletedEvent;

/**
 * Service responsible for handling participant (driver/delivery partner)
 * responses during the trip request lifecycle.
 *
 * A participant may respond with one of the following statuses:
 * - ACCEPT  → Participant accepted the trip
 * - DECLINE → Participant rejected the trip
 * - TIMEOUT → Participant did not respond in time
 */
public interface TripRequestParticipantResponseService {
    /**
     * Processes a participant's response for a given trip request.
     *
     * @param request DTO containing participantId, tripRequestId, status (ACCEPT/DECLINE/TIMEOUT),
     *                and any additional metadata required for processing.
     */
    void handleParticipantResponse(ParticipantStatusRequestDTO request);
}
