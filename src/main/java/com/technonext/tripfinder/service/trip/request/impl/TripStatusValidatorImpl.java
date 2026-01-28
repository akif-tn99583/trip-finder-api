package com.technonext.tripfinder.service.trip.request.impl;

import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.service.trip.request.TripStatusValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
@Slf4j
@RequiredArgsConstructor
public class TripStatusValidatorImpl implements TripStatusValidator {

    private final TripParticipantStatusCache tripParticipantStatusCache;

    @Override
    public boolean isTripCancelledOrPaired(String tripRequestId, String userId) {

        boolean tripCancelled = isTripCancelled(tripRequestId);
//        boolean pairedUser = isPairedUser(tripRequestId, userId);

        if (tripCancelled) {
            log.info("Trip {} is cancelled. Stopping process.", tripRequestId);
            return true;
        }
        //No need check for forwarding if user is already paired due to forward dispatch logic
//        if (pairedUser) {
//            log.info("User {} is already paired for trip {}. Stopping process.", userId, tripRequestId);
//            return true;
//        }

        return false;
    }

    public boolean isTripCancelled(String tripRequestId) {
        return tripParticipantStatusCache.isTripRequestCancelled(tripRequestId);
    }

    public boolean isPairedUser(String tripRequestId , String userId) {
        return tripParticipantStatusCache.isPairedUserWithTripRequestId(tripRequestId , userId);
    }

}
