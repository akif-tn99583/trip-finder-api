package com.technonext.tripfinder.service.trip.request.impl;

import com.technonext.tripfinder.enam.TripRequestStatus;
import com.technonext.tripfinder.mapper.TripRequestDtoConverter;
import com.technonext.tripfinder.mapper.TripResponseConverter;
import com.technonext.tripfinder.model.dto.TripRequestResponseDTO;
import com.technonext.tripfinder.model.dto.request.UserTripStatusRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;
import com.technonext.tripfinder.model.entity.TripRequest;
import com.technonext.tripfinder.model.entity.TripResponse;
import com.technonext.tripfinder.repository.TripRequestRepository;
import com.technonext.tripfinder.repository.TripResponseRepository;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.trip.request.TripRequestCurrentStatusService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripRequestCurrentStatusServiceImpl implements TripRequestCurrentStatusService {

    private final SecurityUtils securityUtils;
    private final TripRequestRepository tripRequestRepository;
    private final TripResponseRepository tripResponseRepository;

    @Value("${tripfinder.service.session-timeout-minutes}")
    private Integer sessionTimeoutMinutes;

    @Override
    public TripRequestResponseDTO tripRequestCurrentStatus(UserTripStatusRequestDTO request) {

        // Get authenticated user id
        String userId = securityUtils.getCurrentUserId();

        // 1. Create LocalDateTime (current local date-time)
        LocalDateTime nowLocalDateTime = LocalDateTime.now();
        // 2. Minus 10 minutes
        LocalDateTime minus10Minutes = nowLocalDateTime.minusMinutes(sessionTimeoutMinutes);
        // 3. Convert to Instant (UTC)
        Instant fromTime = DateTimeUtils.toInstantUtc(minus10Minutes);


        log.debug("Checking active trip request for userId={} fromTime={}", userId, fromTime);

        List<TripRequest> recentRequests =
                tripRequestRepository.findRecentRequestedTrips(
                        userId,
                        TripRequestStatus.REQUESTED,
                        fromTime
                );

        // No active trip request found
        if (recentRequests.isEmpty()) {
            log.info("No active trip request found for userId={}", userId);
            return null;
        }

        // Pick the most recent active trip request
        TripRequest activeRequest = recentRequests.getFirst();
        String clientTripRequestId = activeRequest.getClientTripRequestId();

        log.info("Active trip request found for userId={}, clientTripRequestId={}",
                userId, clientTripRequestId);

        // Fetch corresponding trip response
        TripResponseDTO tripResponse = tripResponseRepository
                .findByClientTripRequestId(clientTripRequestId)
                .map(response -> {
                    log.debug("Trip response found for clientTripRequestId={}", clientTripRequestId);
                    return TripResponseConverter.toDto(response);
                })
                .orElseGet(() -> {
                    log.warn("Trip response not found for clientTripRequestId={}", clientTripRequestId);
                    return null;
                });
        return TripRequestResponseDTO.builder()
                .tripRequest(TripRequestDtoConverter.toDTO(activeRequest))
                .tripResponse(tripResponse)
                .build();

    }

}
