package com.technonext.tripfinder.service.trip.request;

import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;

/**
 * Service responsible for processing a new trip request.
 *
 * This service handles the complete lifecycle of receiving a trip request
 * from the client, performing validation, fetching nearby participants,
 * computing ETA/fare, determining service options, and preparing
 * the final trip response.
 *
 * Implementations should orchestrate all internal modules
 * (Location, ETA, Fare, Priority Engine, Bidding, etc.)
 * and return a fully built TripResponseDTO.
 */
public interface TripRequestService {
    /**
     * Processes a new trip request from the user.
     *
     * @param tripRequest The incoming trip request payload containing pickup/drop,
     *                    trip type, service type, passenger info, etc.
     * @param token       Authentication token of the user initiating the request.
     * @return TripResponseDTO
     */
    TripResponseDTO tripRequestProcess(TripRequestDTO tripRequest, String token);
}
