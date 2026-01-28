package com.technonext.tripfinder.service.trip.request.impl;

import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.enam.TripRequestStatus;
import com.technonext.tripfinder.exception.BusinessValidationException;
import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.mapper.TripRequestDtoConverter;
import com.technonext.tripfinder.model.dto.request.TripRequestCancelRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripSearchDecisionEvent;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.model.entity.TripRequest;
import com.technonext.tripfinder.model.entity.TripResponse;
import com.technonext.tripfinder.orchestration.strategy.bidding.BiddingStrategy;
import com.technonext.tripfinder.publishers.SearchDriverDecisionPublisher;
import com.technonext.tripfinder.repository.TripRequestRepository;
import com.technonext.tripfinder.repository.TripResponseRepository;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.BiddingService;
import com.technonext.tripfinder.service.integration.UserService;
import com.technonext.tripfinder.service.trip.request.TripRequestCancelService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static com.technonext.tripfinder.constants.status_dictionary.TripRequestStatusDictionary.*;

@Service
@Primary
@RequiredArgsConstructor
@Slf4j
public class TripRequestSearchDecisionServiceImpl implements TripRequestCancelService {

    private final BiddingService biddingService;
    private final TripParticipantStatusCache tripParticipantStatusCache;
    private final TripRequestRepository tripRequestRepository;
    private final SearchDriverDecisionPublisher searchDriverDecisionPublisher;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final BiddingStrategy biddingStrategy;
    private final TripResponseRepository tripResponseRepository;

    @Value("${tripfinder.service.calculate-on-type-only}")
    private boolean calculateOnTypeOnly;

    @Value("${tripfinder.service.session-timeout-minutes}")
    private Integer sessionTimeoutMinutes;

    private final String CLASS_NAME = this.getClass().getSimpleName();

    @Override
    @Transactional
    public void cancelTrip(TripRequestCancelRequestDTO request) {
        final String method = "cancelTrip";

        String tripRequestId = request.getTripRequestId();
        String userId = request.getUserId();
        String reason = request.getReason() != null ? request.getReason() : "";

        log.info("[{}.start] Cancel trip request. tripRequestId={}, userId={}, reason={}",
                method, tripRequestId, userId, reason);

//        // ---- Cache Validation ----
//        if (tripParticipantStatusCache.isTripRequestCancelled(tripRequestId)) {
//            log.warn("[{}.validation] Trip already cancelled. tripRequestId={}", method, tripRequestId);
//            throw new BusinessValidationException(
//                    TRIP_ALREADY_CANCEL_ERROR.getStatusCode(),
//                    TRIP_ALREADY_CANCEL_ERROR.getMessage()
//            );
//        }

        // ---- Update DB ----
        TripRequest tripRequest = tripRequestRepository.findByClientTripRequestId(tripRequestId);

        if (tripRequest != null) {
            if (tripRequest.getStatus().equals(TripRequestStatus.CANCELLED)) {
                log.warn("[{}.validation] Trip already cancelled. tripRequestId={}", method, tripRequestId);
                throw new BusinessValidationException(
                        TRIP_ALREADY_CANCEL_ERROR.getStatusCode(),
                        TRIP_ALREADY_CANCEL_ERROR.getMessage()
                );
            }
            tripRequest.setStatus(TripRequestStatus.CANCELLED);
            tripRequestRepository.save(tripRequest);
            log.info("[{}.db-update] TripRequest marked CANCELLED. tripRequestId={}", method, tripRequestId);
        } else {
            log.warn("[{}.db-update] TripRequest not found in DB. tripRequestId={}", method, tripRequestId);
            throw new NotFoundException(
                    TRIP_REQUEST_NOT_FOUND_BY_THIS_TRIP_REQUEST_ID.getMessage(),
                    TRIP_REQUEST_NOT_FOUND_BY_THIS_TRIP_REQUEST_ID.getStatusCode() + tripRequestId);
        }

        // ---- Update Cache ----
        tripParticipantStatusCache.setTripRequestCancelled(tripRequestId);
        tripParticipantStatusCache.removeTripRequestIdByPairedUser(userId);
        tripParticipantStatusCache.clearAll(tripRequestId);

        log.info("[{}.cache-updated] Cache updated for cancellation. tripRequestId={}", method, tripRequestId);

        // ---- Notify integration modules ----
        log.info("[{}.notify] Notifying bidding & location services. tripRequestId={}, sessionId={}",
                method, tripRequestId, request.getSessionId());

        notifyToBiddingServiceAndLocation(tripRequestId, request.getSessionId(), userId, reason);

        log.info("[{}.end] Trip cancellation completed successfully. tripRequestId={}", method, tripRequestId);
    }

    @Override
    public TripResponseDTO stillSearchParticipant(String tripRequestId, String sessionId, String token) {

        String userId = securityUtils.getCurrentUserId();
        log.info("Continuing trip request search. tripRequestId={}", tripRequestId);

        cancelPreviousBiddingSession(tripRequestId, sessionId, userId);

        UserDetailsResponse user = getUserInfoByUserId(userId);

        TripRequest tripRequestEntity = tripRequestRepository.findByClientTripRequestId(tripRequestId);
        TripRequestDTO tripRequest = TripRequestDtoConverter.toDTO(tripRequestEntity);

        // Process Bidding and get Bidding Response from Bidding Strategy
        BiddingResponseDTO biddingResponse = biddingStrategy.getBiddingResponse(
                tripRequest,
                new DpeResponseDTO(),
                Collections.emptyList(),
                null,
                null,
                Collections.emptyList(),
                user
        );

        TripResponseDTO response = new TripResponseDTO();
        // Copy properties from bidding to response
        BeanUtils.copyProperties(biddingResponse, response);
        response.setSessionTimeoutMinutes(sessionTimeoutMinutes);

        updateTripResponseSessionAndTripRequest(tripRequestId, biddingResponse, tripRequestEntity);

        searchDriverDecisionPublisher.publish(
                tripRequestId,
                new TripSearchDecisionEvent(tripRequestId, true)
        );

        return response;
    }

    private void updateTripResponseSessionAndTripRequest(String tripRequestId, BiddingResponseDTO biddingResponse,  TripRequest tripRequestEntity) {
        tripRequestEntity.setRequestedAt(DateTimeUtils.createInstantNow());
        tripRequestRepository.save(tripRequestEntity);
        tripResponseRepository.findByClientTripRequestId(tripRequestId)
                .ifPresent(tripResponse -> {
                    tripResponse.setSessionId(biddingResponse.getSessionId());
                    tripResponse.setStatus(biddingResponse.getStatus());
                    tripResponse.setCreatedAt(biddingResponse.getCreatedAt());
                    tripResponse.setSessionTimeoutAt(biddingResponse.getSessionTimeoutAt());
                    tripResponseRepository.save(tripResponse);
                });
    }

    private void cancelPreviousBiddingSession(String tripRequestId, String sessionId, String userId) {
        try {
            biddingService.cancelBiddingSession(sessionId, userId, "Still Search");
        } catch (Exception ex) {
            log.warn(
                    "Failed to cancel bidding session. tripRequestId={}, sessionId={}",
                    tripRequestId, sessionId, ex
            );
        }
    }

    public UserDetailsResponse getUserInfoByUserId(String userId){
        return userService.getUserDetails(Map.of("userId", userId));
        //return userService.getUserDetailsDummy(Map.of("userId", userId));
    }

    public void notifyToBiddingServiceAndLocation(String tripRequestId, String sessionId, String userId, String reason) {
//        TripRequestCancelKafkaMessageDTO event = TripRequestCancelKafkaMessageDTO.builder()
////                .tripRequestId(tripRequestId)
////                .userId(userId)
//                .cancelledBy(userId)
//                .reason(reason)
//                .build();
//        TripRequestCancelPublisher.publish(userId, event);
        log.info("Publishing trip request cancel event to bidding and location service for tripRequestId: {} ", tripRequestId);
        BiddingCancelResponseDTO biddingCancelResponseDTO = biddingService.cancelBiddingSession(sessionId, userId, reason);
        searchDriverDecisionPublisher.publish(tripRequestId, new TripSearchDecisionEvent(tripRequestId, false));
    }
}
