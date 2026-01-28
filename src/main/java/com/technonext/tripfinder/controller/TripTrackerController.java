package com.technonext.tripfinder.controller;

import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.internal.TripTrackerCancellationService;
import com.technonext.tripfinder.service.trip.TripCurrentStatus;
import com.technonext.tripfinder.service.trip.track.TripTrackerCurrentStatusService;
import com.technonext.tripfinder.service.trip.track.TripTrackerService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

import static com.technonext.tripfinder.constants.ApiLinks.*;
import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.*;

@RestController
@RequestMapping(API_VERSION)
@RequiredArgsConstructor
@Validated
@Slf4j
public class TripTrackerController {

    private final TripTrackerService tripTrackerService;
    private final TripTrackerCurrentStatusService tripTrackerCurrentStatusService;
    private final TripCurrentStatus tripCurrentStatus;
    private final SecurityUtils securityUtils;


    @PostMapping(TRIP_STATUS_GO_TO_PICKUP)
    public ResponseEntity<ApiResponse<String>> tripStatusGoToPickup(@Valid @RequestBody DriverStatusRequest request) {

        tripTrackerService.tripStatusGoToPickup(request);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(TRIP_STATUS_GO_TO_PICK_UP_UPDATE_SUCCESSFUL.getStatusCode())
                .message(TRIP_STATUS_GO_TO_PICK_UP_UPDATE_SUCCESSFUL.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @PostMapping(TRIP_STATUS_ARRIVED)
    public ResponseEntity<ApiResponse<String>> tripStatusArrived(@Valid @RequestBody DriverStatusRequest request) {

        tripTrackerService.tripStatusArrived(request);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(TRIP_STATUS_ARRIVED_UPDATE_SUCCESSFUL.getStatusCode())
                .message(TRIP_STATUS_ARRIVED_UPDATE_SUCCESSFUL.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @PostMapping(TRIP_STATUS_START)
    public ResponseEntity<ApiResponse<String>> tripStatusStart(@Valid @RequestBody DriverStatusRequest request) {

        tripTrackerService.tripStatusStart(request);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(TRIP_STATUS_STARTED_UPDATE_SUCCESSFUL.getStatusCode())
                .message(TRIP_STATUS_STARTED_UPDATE_SUCCESSFUL.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @PostMapping(TRIP_STATUS_STOPPAGE)
    public ResponseEntity<ApiResponse<String>> tripStatusStoppage(@Valid @RequestBody DriverStatusRequest request) {
        tripTrackerService.tripStatusStoppages(request);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(TRIP_STATUS_STOPPAGE_UPDATE_SUCCESSFUL.getStatusCode())
                .message(TRIP_STATUS_STOPPAGE_UPDATE_SUCCESSFUL.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @PostMapping(TRIP_STATUS_END)
    public ResponseEntity<ApiResponse<DriverStatusEndResponseDTO>> tripStatusEnd(@Valid @RequestBody DriverStatusEndRequest request) {

        String token = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        DriverStatusEndResponseDTO response = tripTrackerService.tripStatusEnd(request, token);
        return ResponseEntity.ok(ApiResponse.<DriverStatusEndResponseDTO>builder()
                .status(TRIP_STATUS_END_UPDATE_SUCCESSFUL.getStatusCode())
                .message(TRIP_STATUS_END_UPDATE_SUCCESSFUL.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @PostMapping(TRIP_STATUS_CASH_COLLECTED)
    public ResponseEntity<ApiResponse<String>> tripStatusCashCollected(@Valid @RequestBody DriverStatusRequest request) {
        String token = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        tripTrackerService.tripStatusCashCollected(request,token);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(TRIP_STATUS_CASH_COLLECTION_UPDATE_SUCCESSFUL.getStatusCode())
                .message(TRIP_STATUS_CASH_COLLECTION_UPDATE_SUCCESSFUL.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

//    @PostMapping(TRIP_STATUS_BY_PARTICIPANT)
//    public ResponseEntity<ApiResponse<TripTrackerDTO>> tripStatusByUserId(@RequestBody UserTripStatusRequestDTO request) {
//
//        TripTrackerDTO response = tripTrackerCurrentStatusService.tripStatusById(request);
//
//        return ResponseEntity.ok(ApiResponse.<TripTrackerDTO>builder()
//                .status(Objects.isNull(response) ? NO_TRIP_FOUND_ERROR.getStatusCode() : GET_STATUS_SUCCESSFUL.getStatusCode())
//                .message(Objects.isNull(response) ? NO_TRIP_FOUND_ERROR.getMessage() : GET_STATUS_SUCCESSFUL.getMessage())
//                .data(response)
//                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
//                .build());
//    }

    @PostMapping(TRIP_CURRENT_STATUS_BY_PARTICIPANT)
    public ResponseEntity<ApiResponse<TripCurrentStatusResponseDTO>> tripStatusByUserId(@RequestBody UserTripStatusRequestDTO request) {

        String bearerToken = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        String userId = securityUtils.getCurrentUserId();
        request.setUserId(userId);
        TripCurrentStatusResponseDTO response = tripCurrentStatus.getTripCurrentStatus(request, bearerToken);

        return ResponseEntity.ok(ApiResponse.<TripCurrentStatusResponseDTO>builder()
                .status(Objects.isNull(response) ? NO_TRIP_FOUND_ERROR.getStatusCode() : GET_STATUS_SUCCESSFUL.getStatusCode())
                .message(Objects.isNull(response) ? NO_TRIP_FOUND_ERROR.getMessage() : GET_STATUS_SUCCESSFUL.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @GetMapping(TRIP_STATUS)
    public ResponseEntity<ApiResponse<List<TripTrackerDTO>>> tripStatus() {

        List<TripTrackerDTO> response = tripTrackerService.tripStatus();
        return ResponseEntity.ok(ApiResponse.<List<TripTrackerDTO>>builder()
                .status(GET_TRIP_STATUS_SUCCESSFUL.getStatusCode())
                .message(GET_TRIP_STATUS_SUCCESSFUL.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @GetMapping(TRIP_TRACK)
    public ResponseEntity<ApiResponse<TripTrackerDTO>> getTripTrack(@PathVariable("tripId") String tripId) {

        TripTrackerDTO response = tripTrackerService.getTripTrack(tripId);
        return ResponseEntity.ok(ApiResponse.<TripTrackerDTO>builder()
                .status(GET_TRIP_INFO_SUCCESSFUL.getStatusCode())
                .message(GET_TRIP_INFO_SUCCESSFUL.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    private final TripTrackerCancellationService tripTrackerCancellationService;

    /**
     * GET Radius API
     * Returns all three radius types: arrived, nearby, cancel
     */
    @PostMapping(TRIP_STATUS_CANCEL_RADIUS)
    @Operation(
            summary = "Get trip radii",
            description = "Calculate and return arrived, nearby, and cancel radius for a trip")
    public ResponseEntity<ApiResponse<TripTrackerRadiusResponseDTO>> getRadii(
            @Valid @RequestBody TripTrackerRadiusRequestDTO request) {
        log.info("GET Radius API called for trip: {}", request.getTripId());

        TripTrackerRadiusResponseDTO response = tripTrackerCancellationService.getRadii(request);

        return ResponseEntity.ok(ApiResponse.<TripTrackerRadiusResponseDTO>builder()
                .status(CANCEL_RADIOS_CALCULATION_SUCCESSFUL.getStatusCode())
                .message(CANCEL_RADIOS_CALCULATION_SUCCESSFUL.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build()
        );
    }

    /**
     * Cancel Trip API
     * Validates and cancels a trip with rule engine
     */
    @PostMapping(TRIP_STATUS_CANCEL)
    @Operation(
            summary = "Cancel trip",
            description = "Cancel a trip with validation and fee calculation"
    )
    public ResponseEntity<ApiResponse<TripTrackerCancelResponseDTO>> cancelTrip(
            @PathVariable String tripId,
            @Valid @RequestBody TripTrackerCancelRequestDTO request) {
        log.info("Cancel Trip API called for trip: {} by {}", tripId, request.getCancelledBy());

        TripTrackerCancelResponseDTO response = tripTrackerCancellationService.cancelTrip(tripId, request);

        // Return appropriate HTTP status based on cancellation result
        HttpStatus status = response.getCancellationAllowed() ? HttpStatus.OK : HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(status).body(ApiResponse.<TripTrackerCancelResponseDTO>builder()
                .status(status == HttpStatus.OK ? TRIP_CANCELLATION_SUCCESSFUL.getStatusCode() : TRIP_CANCELLATION_ERROR.getStatusCode())
                .message(status == HttpStatus.OK ? TRIP_CANCELLATION_SUCCESSFUL.getMessage() : TRIP_CANCELLATION_ERROR.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build()
        );
    }

    @PostMapping(TRIP_CHANGE_DESTINATION)
    public ResponseEntity<ApiResponse<UpdateDestinationStoppageResponse>> changeDestination(
            @Valid @RequestBody UpdateDestinationStoppageRequest request) {

        String token = securityUtils.getCurrentAccessTokenWithBearerPrefix();

        UpdateDestinationStoppageResponse response =
                tripTrackerService.updateDestinationStoppage(request, token);

        return ResponseEntity.ok(
                ApiResponse.<UpdateDestinationStoppageResponse>builder()
                        .status(TRIP_DESTINATION_UPDATE_SUCCESSFUL.getStatusCode())
                        .message(TRIP_DESTINATION_UPDATE_SUCCESSFUL.getMessage())
                        .data(response)
                        .meta(MetaData.builder()
                                .timestamp(DateTimeUtils.getIsoTimestamp())
                                .build())
                        .build()
        );
    }

    @PostMapping(TRIP_CHANGE_DESTINATION_CONFIRM)
    public ResponseEntity<ApiResponse<String>> confirmChangeDestination(
            @RequestBody ConfirmDestinationStoppageRequest request) {

        String token = securityUtils.getCurrentAccessTokenWithBearerPrefix();

        tripTrackerService.confirmDestinationStoppage(request, token);

        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .status(TRIP_DESTINATION_UPDATED_SUCCESSFUL.getStatusCode())
                        .message(TRIP_DESTINATION_UPDATED_SUCCESSFUL.getMessage())
                        .meta(MetaData.builder()
                                .timestamp(DateTimeUtils.getIsoTimestamp())
                                .build())
                        .build()
        );
    }

    @PostMapping(TRIP_ONGOING_STATUS)
    public ResponseEntity<ApiResponse<TripStatusResponseDTO>> ongoingTripStatus(@Valid @RequestBody TripStatusRequestDTO tripStatusRequestDTO) {
        TripStatusResponseDTO response = tripTrackerService.ongoingTripStatus(tripStatusRequestDTO);
        return ResponseEntity.ok(ApiResponse.<TripStatusResponseDTO>builder()
                .status(GET_ONGOING_TRIP_STATUS_SUCCESSFUL.getStatusCode())
                .message(GET_ONGOING_TRIP_STATUS_SUCCESSFUL.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

}
