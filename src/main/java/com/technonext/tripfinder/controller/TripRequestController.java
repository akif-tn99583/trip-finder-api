package com.technonext.tripfinder.controller;

import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.model.dto.TripRequestResponseDTO;
import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.BiddingResponseDTO;
import com.technonext.tripfinder.model.dto.response.MetaData;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.trip.request.TripRequestCancelService;
import com.technonext.tripfinder.service.trip.request.TripRequestCurrentStatusService;
import com.technonext.tripfinder.service.trip.request.TripRequestParticipantResponseService;
import com.technonext.tripfinder.service.trip.request.TripRequestService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

import static com.technonext.tripfinder.constants.ApiLinks.*;
import static com.technonext.tripfinder.constants.status_dictionary.TripRequestStatusDictionary.*;

@RestController
@RequestMapping(API_VERSION)
@RequiredArgsConstructor
@Validated
public class TripRequestController {

    private final TripRequestService tripRequestService;
    private final TripParticipantStatusCache activeStatusService;
    private final TripRequestParticipantResponseService participantResponseService;
    private final TripRequestCancelService tripRequestCancelService;
    private final TripRequestCurrentStatusService tripRequestCurrentStatusService;
    private final SecurityUtils securityUtils;

    @PostMapping(TRIP_REQUEST)
    public ResponseEntity<ApiResponse<TripResponseDTO>> getTripRequest(@Valid @RequestBody TripRequestDTO tripRequest) {
        String bearerToken = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        TripResponseDTO response = tripRequestService.tripRequestProcess(tripRequest, bearerToken);
        return ResponseEntity.ok(ApiResponse.<TripResponseDTO>builder()
                .status(TRIP_REQUEST_SUCCESS.getStatusCode())
                .message(TRIP_REQUEST_SUCCESS.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @PostMapping(PARTICIPANT_STATUS)
    public ResponseEntity<ApiResponse<String>> participantResponse(@RequestBody ParticipantStatusRequestDTO request) {
        participantResponseService.handleParticipantResponse(request);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(TRIP_PARTICIPANT_REQUEST_SUCCESS.getStatusCode())
                .message(TRIP_PARTICIPANT_REQUEST_SUCCESS.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @PostMapping(CANCEL_TRIP_REQUEST)
    public ResponseEntity<ApiResponse<String>> cancelTrip(@Valid @RequestBody TripRequestCancelRequestDTO tripRequestCancelRequest) {
        tripRequestCancelService.cancelTrip(tripRequestCancelRequest);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(TRIP_REQUEST_CANCEL_SUCCESSFUL.getStatusCode())
                .message(TRIP_REQUEST_CANCEL_SUCCESSFUL.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @PostMapping(STILL_SEARCH_PARTICIPANT)
    public ResponseEntity<ApiResponse<TripResponseDTO>> stillSearchParticipant(@RequestBody StillSearchDriverRequest request) {
        String bearerToken = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        TripResponseDTO response = tripRequestCancelService.stillSearchParticipant(request.getTripRequestId(), request.getSessionId(), bearerToken);
        return ResponseEntity.ok(ApiResponse.<TripResponseDTO>builder()
                .status(PARTICIPANT_SEARCHING_SUCCESSFUL.getStatusCode())
                .message(PARTICIPANT_SEARCHING_SUCCESSFUL.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Deprecated
    @PostMapping(TRIP_REQUEST_CURRENT_STATUS)
    public ResponseEntity<ApiResponse<TripRequestResponseDTO>> tripRequestCurrentStatus(@RequestBody UserTripStatusRequestDTO request) {
        TripRequestResponseDTO tripResponseDTO = tripRequestCurrentStatusService.tripRequestCurrentStatus(request);
        return ResponseEntity.ok(ApiResponse.<TripRequestResponseDTO>builder()
                .status(TRIP_REQUEST_CURRENT_STATUS_SUCCESSFUL.getStatusCode())
                .message(TRIP_REQUEST_CURRENT_STATUS_SUCCESSFUL.getMessage())
                .data(tripResponseDTO)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @GetMapping(PARTICIPANT_STATUS)
    public ResponseEntity<Set<String>> getTripStatus(@RequestParam String tripRequestId, @RequestParam String status) {

        Set<String> result;
        switch (status.toLowerCase()) {
            case "temporaryblocked":
                result = activeStatusService.getTemporaryBlockedByTripRequestId(tripRequestId);
                break;
            case "decline":
                result = activeStatusService.getDeclinedListByTripRequestId(tripRequestId);
                break;
            case "timeout":
                result = activeStatusService.getTimeoutListByTripRequestId(tripRequestId);
                break;
            case "accept":
                result = activeStatusService.getAcceptedDriverByTripRequestId(tripRequestId);
                break;
            case "permanent":
                result = activeStatusService.getDriverPermanentBlockByTripRequestId(tripRequestId);
                break;
            default:
                return ResponseEntity.ok(new HashSet<>());
        }
        if (result == null) {
            result = new HashSet<>();
        }

        return ResponseEntity.ok(result);
    }

}
