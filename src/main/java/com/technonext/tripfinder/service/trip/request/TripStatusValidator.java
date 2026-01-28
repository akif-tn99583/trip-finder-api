package com.technonext.tripfinder.service.trip.request;

public interface TripStatusValidator {

    /**
     * Checks whether a trip is cancelled or the user is already paired.
     *
     * @param tripRequestId the trip request ID
     * @param userId the user ID
     * @return true if trip request is cancelled or user is paired, otherwise false
     */
    boolean isTripCancelledOrPaired(String tripRequestId, String userId);
}
