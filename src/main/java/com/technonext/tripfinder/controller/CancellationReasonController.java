package com.technonext.tripfinder.controller;

import com.technonext.tripfinder.enam.ParticipantType;
import com.technonext.tripfinder.enam.TripState;
import com.technonext.tripfinder.model.dto.request.CancellationReasonRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.CancellationReasonResponseDTO;
import com.technonext.tripfinder.model.dto.response.MetaData;
import com.technonext.tripfinder.service.internal.CancellationReasonService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.technonext.tripfinder.constants.ApiLinks.API_VERSION;
import static com.technonext.tripfinder.constants.status_dictionary.CancellationReasonStatusDictionary.*;

@RestController
@RequestMapping(API_VERSION + "/cancellation-reasons")
@RequiredArgsConstructor
@Slf4j
public class CancellationReasonController {

    private final CancellationReasonService cancellationReasonService;

    /**
     * Create a new cancellation reason
     * POST /api/cancellation-reasons
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CancellationReasonResponseDTO>> createCancellationReason(
            @Valid @RequestBody CancellationReasonRequestDTO request) {
        log.info("Received request to create cancellation reason: {}", request.getReason());
        CancellationReasonResponseDTO response = cancellationReasonService.createCancellationReason(request);
        return ResponseEntity.ok(ApiResponse.<CancellationReasonResponseDTO>builder()
                .status(CREATE_TRIP_CANCEL_REQUEST_SUCCESS.getStatusCode())
                .message(CREATE_TRIP_CANCEL_REQUEST_SUCCESS.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    /**
     * Get all cancellation reasons with optional filters
     * GET /api/cancellation-reasons?is_active=true&trip_state=TRIP_TRACK
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CancellationReasonResponseDTO>>> getAllCancellationReasons(
            @RequestParam(value = "participant_type", required = false) ParticipantType participantType,
            @RequestParam(value = "trip_state", required = false) TripState tripState) {
        log.info("Received request to fetch all cancellation reasons with filters - participantType: {}, tripState: {}",
                participantType, tripState);
        List<CancellationReasonResponseDTO> responses =
                cancellationReasonService.getAllCancellationReasons(participantType, tripState);
        return ResponseEntity.ok(ApiResponse.<List<CancellationReasonResponseDTO>>builder()
                .status(FETCH_ALL_TRIP_CANCEL_REQUEST_SUCCESS.getStatusCode())
                .message(FETCH_ALL_TRIP_CANCEL_REQUEST_SUCCESS.getMessage())
                .data(responses)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());

    }

    /**
     * Get cancellation reason by ID
     * GET /api/cancellation-reasons/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CancellationReasonResponseDTO>> getCancellationReasonById(@PathVariable Long id) {
        log.info("Received request to fetch cancellation reason by ID: {}", id);
        CancellationReasonResponseDTO response = cancellationReasonService.getCancellationReasonById(id);
        return ResponseEntity.ok(ApiResponse.<CancellationReasonResponseDTO>builder()
                .status(GET_TRIP_CANCEL_REQUEST_BY_ID_SUCCESS.getStatusCode())
                .message(GET_TRIP_CANCEL_REQUEST_BY_ID_SUCCESS.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());

    }

    /**
     * Update an existing cancellation reason
     * PUT /api/cancellation-reasons/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CancellationReasonResponseDTO>> updateCancellationReason(
            @PathVariable Long id, @Valid @RequestBody CancellationReasonRequestDTO request) {
        log.info("Received request to update cancellation reason with ID: {}", id);
        CancellationReasonResponseDTO response =
                cancellationReasonService.updateCancellationReason(id, request);
        return ResponseEntity.ok(ApiResponse.<CancellationReasonResponseDTO>builder()
                .status(UPDATE_TRIP_CANCEL_REQUEST_SUCCESS.getStatusCode())
                .message(UPDATE_TRIP_CANCEL_REQUEST_SUCCESS.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());

    }

    /**
     * Soft delete a cancellation reason (sets is_active to false)
     * DELETE /api/cancellation-reasons/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCancellationReason(@PathVariable Long id) {
        log.info("Received request to soft delete cancellation reason with ID: {}", id);
        cancellationReasonService.deleteCancellationReason(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status(DELETE_TRIP_CANCEL_REQUEST_SUCCESS.getStatusCode())
                .message(DELETE_TRIP_CANCEL_REQUEST_SUCCESS.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());

    }

}
