package com.technonext.tripfinder.service.trip.request.impl;

import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;
import com.technonext.tripfinder.orchestration.resolver.TripStrategyResolver;
import com.technonext.tripfinder.orchestration.strategy.trip.TripStrategy;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.trip.request.TripRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripRequestServiceImpl implements TripRequestService {

    private final TripStrategyResolver strategyResolver;
    private final SecurityUtils securityUtils;
    private final String CLASS_NAME = this.getClass().getSimpleName();

    @Override
    public TripResponseDTO tripRequestProcess(TripRequestDTO tripRequest, String token) {

        // Set user ID
        String userId = securityUtils.getCurrentUserId();
        tripRequest.setUserId(userId);

        log.info("TripRequest started. clientTripRequestId={}, userId={}",
                tripRequest.getClientTripRequestId(), userId);

        // Pick the correct strategy (OnDemand / Scheduled + Booking + TripType)
        TripStrategy strategy = strategyResolver.resolve(tripRequest);

        // Delegate to strategy
        return strategy.tripRequestProcess(tripRequest, token);
    }

}
