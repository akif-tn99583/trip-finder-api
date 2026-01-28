package com.technonext.tripfinder.service.trip.track.impl;

import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.model.dto.request.ForwardDispatchOptOutRequestDTO;
import com.technonext.tripfinder.model.dto.response.ForwardDispatchOptOutResponseDTO;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.trip.track.ForwardDispatchOptOutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;


@Slf4j
@Service
@RequiredArgsConstructor
public class ForwardDispatchOptOutServiceImpl implements ForwardDispatchOptOutService {

    private final TripParticipantStatusCache tripParticipantStatusCache;
    private final SecurityUtils securityUtils;

    @Override
    public ForwardDispatchOptOutResponseDTO optOutFromForwardDispatch(
            ForwardDispatchOptOutRequestDTO request) {

        String driverId = securityUtils.getCurrentUserId();
        String tripId = request.getTripId();

        log.info("Driver {} requesting opt-out from forward dispatch for trip {}",
                driverId, tripId);

        // Check if driver already opted out
        if (tripParticipantStatusCache.hasDriverOptedOutOfForwardDispatch(driverId)) {
            log.warn("Driver {} already opted out of forward dispatch for trip {}",
                    driverId, tripId);

            return ForwardDispatchOptOutResponseDTO.builder()
                    .success(true)
                    .message("Already opted out of forward dispatch")
                    .driverId(driverId)
                    .tripId(tripId)
                    .build();
        }

        //  Add driver to opt-out cache
        tripParticipantStatusCache.addDriverToForwardDispatchOptOut(driverId, tripId);

        log.info("Driver {} successfully added to opt-out cache for trip {}",
                driverId, tripId);

        return ForwardDispatchOptOutResponseDTO.builder()
                .success(true)
                .message("Successfully opted out of forward dispatch")
                .driverId(driverId)
                .tripId(tripId)
                .build();
    }
}