package com.technonext.tripfinder.controller;


import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.DriverTripActivityDTO;
import com.technonext.tripfinder.model.dto.IDriverTripActivitySummery;
import com.technonext.tripfinder.model.dto.IUserTripActivityProjection;
import com.technonext.tripfinder.model.dto.UserTripActivityDTO;
import com.technonext.tripfinder.model.dto.request.TripActivityRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.trip.TripActivityService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import com.technonext.tripfinder.validator.RequiredField;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import static com.technonext.tripfinder.constants.ApiLinks.*;
import static com.technonext.tripfinder.constants.status_dictionary.TripActivityStatusDictionary.TRIP_ACTIVITY_GRT_SUCCESSFULLY;


@RestController
@RequestMapping(API_VERSION)
@RequiredArgsConstructor
@Tag(name = "Trip Activity", description = "Trip Activity APIs")
public class TripActivityController {

    private final TripActivityService tripActivityService;
    private final SecurityUtils securityUtils;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Deprecated
    @GetMapping(TRIP_ACTIVITY_BY_USER)
    @Operation(summary = "Get trip activity with optional filters and pagination")
    public ResponseEntity<ApiResponse<UserTripActivityResponseDTO>> getUserTripActivity(
            @Parameter(description = "User ID", required = true)
            @PathVariable String userId,

            @Parameter(description = "List of trip statuses to include (e.g., PAIRED,STARTED,ARRIVED)")
            @RequestParam(name = "statuses", required = false) List<TripStatus> statuses,

            @Parameter(description = "Start date for filtering (format: yyyy-MM-dd, e.g., 2026-01-03)")
            @RequestParam(name = "start_date", required = false) String startDate,

            @Parameter(description = "End date for filtering (format: yyyy-MM-dd, e.g., 2026-01-03)")
            @RequestParam(name = "end_date", required = false) String endDate,

            @Parameter(description = "Service type filter")
            @RequestParam(name = "service_type", required = false) ServiceType serviceType,

            @Parameter(description = "Page number (0-indexed)")
            @RequestParam(name = "page", defaultValue = "0") Integer page,

            @Parameter(description = "Page size")
            @RequestParam(name = "size", defaultValue = "10") Integer size,

            @Parameter(description = "Sort field")
            @RequestParam(name = "sort_by", defaultValue = "pairedAt") String sortBy,

            @Parameter(description = "Sort direction (ASC or DESC)")
            @RequestParam(name = "sort_direction", defaultValue = "DESC") String sortDirection
    ) {

        String bearerToken = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        Instant startInstant = parseDate(startDate, true);
        Instant endInstant = parseDate(endDate, false);

        if(statuses != null && statuses.isEmpty()) {
            statuses = null; // Treat empty list as null to include all statuses
        }

        TripActivityRequestDTO request = TripActivityRequestDTO.builder()
                .userId(userId)
                .statuses(statuses)
                .startDate(startInstant)
                .endDate(endInstant)
                .serviceType(serviceType)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        UserTripActivityResponseDTO response = tripActivityService.getUserTripActivity(request, bearerToken);

        return ResponseEntity.ok(ApiResponse.<UserTripActivityResponseDTO>builder()
                .status(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getStatusCode())
                .message(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Deprecated
    @GetMapping(TRIP_ACTIVITY_BY_DRIVER)
    @Operation(summary = "Get trip activity with optional filters and pagination")
    public ResponseEntity<ApiResponse<DriverTripActivityResponseDTO>> getDriverTripActivity(
            @Parameter(description = "Driver ID", required = true)
            @PathVariable String driverId,

            @Parameter(description = "List of trip statuses to include (e.g., PAIRED,STARTED,ARRIVED)")
            @RequestParam(name = "statuses", required = false) List<TripStatus> statuses,

            @Parameter(description = "Start date for filtering (format: yyyy-MM-dd, e.g., 2026-01-03)")
            @RequestParam(name = "start_date", required = false) String startDate,

            @Parameter(description = "End date for filtering (format: yyyy-MM-dd, e.g., 2026-01-03)")
            @RequestParam(name = "end_date", required = false) String endDate,

            @Parameter(description = "Service type filter")
            @RequestParam(name = "service_type", required = false) ServiceType serviceType,

            @Parameter(description = "Page number (0-indexed)")
            @RequestParam(name = "page", defaultValue = "0") Integer page,

            @Parameter(description = "Page size")
            @RequestParam(name = "size", defaultValue = "10") Integer size,

            @Parameter(description = "Sort field")
            @RequestParam(name = "sort_by", defaultValue = "pairedAt") String sortBy,

            @Parameter(description = "Sort direction (ASC or DESC)")
            @RequestParam(name = "sort_direction", defaultValue = "DESC") String sortDirection
    ) {

        String bearerToken = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        Instant startInstant = parseDate(startDate, true);
        Instant endInstant = parseDate(endDate, false);

        if (statuses != null && statuses.isEmpty()) {
            statuses = null; // Treat empty list as null to include all statuses
        }

        TripActivityRequestDTO request = TripActivityRequestDTO.builder()
                .userId(driverId)
                .statuses(statuses)
                .startDate(startInstant)
                .endDate(endInstant)
                .serviceType(serviceType)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        DriverTripActivityResponseDTO response = tripActivityService.getDriverTripActivity(request, bearerToken);

        return ResponseEntity.ok(ApiResponse.<DriverTripActivityResponseDTO>builder()
                .status(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getStatusCode())
                .message(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @GetMapping(TRIP_ACTIVITY_SUMMERY_BY_DRIVER)
    public ResponseEntity<ApiResponse<List<DriverTripActivitySummeryDTO>>> getDriverTripActivity(
            @PathVariable String driverId,
            @RequiredField
            @RequestParam(required = false) TripStatus status,

            @Parameter(description = "Start date for filtering (format: yyyy-MM-dd, e.g., 2026-01-03)")
            @RequestParam(required = false) String startDate,

            @Parameter(description = "End date for filtering (format: yyyy-MM-dd, e.g., 2026-01-03)")
            @RequestParam(required = false) String endDate
    ) {

        List<DriverTripActivitySummeryDTO> response = tripActivityService
                .getDriverTripsSummery(driverId, status, startDate, endDate);

        return ResponseEntity.ok(ApiResponse.<List<DriverTripActivitySummeryDTO>>builder()
                .status(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getStatusCode())
                .message(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());

    }

    @GetMapping(DRIVER_TRIP_ACTIVITY_BY_TRIP_ID)
    @Operation(summary = "Get trip activity with optional filters and pagination")
    public ResponseEntity<ApiResponse<DriverTripActivityDTO>> getDriverTripActivity(
            @Parameter(description = "trip ID", required = true)
            @PathVariable String tripId
    ) {

        String bearerToken = securityUtils.getCurrentAccessTokenWithBearerPrefix();

        DriverTripActivityDTO response = tripActivityService.getDriverTripActivityByTripId(tripId, bearerToken);

        return ResponseEntity.ok(ApiResponse.<DriverTripActivityDTO>builder()
                .status(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getStatusCode())
                .message(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @GetMapping(TRIP_ACTIVITY_SUMMERY_BY_USER)
    public ResponseEntity<ApiResponse<PaginatedResponse<UserTripActivityProjectionDTO>>> getUserTripActivitySummery(
            @PathVariable String userId,

            @RequestParam(required = false) ServiceType serviceType,

            @Parameter(description = "Start date for filtering (format: yyyy-MM-dd, e.g., 2026-01-03)")
            @RequestParam(required = false) String startDate,

            @Parameter(description = "End date for filtering (format: yyyy-MM-dd, e.g., 2026-01-03)")
            @RequestParam(required = false) String endDate,

            @RequestParam(value = "page", defaultValue = "0") int page,

            @RequestParam(value = "size", defaultValue = "10") int size
    ) {

        String serviceTypeStr = null;
        if(serviceType != null){
            serviceTypeStr = serviceType.name();
        }
        Pageable pageable = PageRequest.of(page, size);

        PaginatedResponse<UserTripActivityProjectionDTO> response = tripActivityService.getUserTripActivitySummery(userId, serviceTypeStr, startDate, endDate, pageable);

        return ResponseEntity.ok(ApiResponse.<PaginatedResponse<UserTripActivityProjectionDTO>>builder()
                .status(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getStatusCode())
                .message(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());

    }

    @GetMapping(USER_TRIP_ACTIVITY_BY_TRIP_ID)
    @Operation(summary = "Get trip activity with optional filters and pagination")
    public ResponseEntity<ApiResponse<UserTripActivityDTO>> getUserTripActivity(
            @Parameter(description = "trip ID", required = true)
            @PathVariable String tripId
    ) {

        String bearerToken = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        UserTripActivityDTO response = tripActivityService.getUserTripActivityByTripId(tripId, bearerToken);

        return ResponseEntity.ok(ApiResponse.<UserTripActivityDTO>builder()
                .status(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getStatusCode())
                .message(TRIP_ACTIVITY_GRT_SUCCESSFULLY.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    private Instant parseDate(String dateStr, boolean isStartOfDay) {
        if (dateStr == null || dateStr.isBlank()) {
            return null;
        }

        try {
            LocalDate localDate = LocalDate.parse(dateStr); // ✅ ISO yyyy-MM-dd

            if (isStartOfDay) {
                return localDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            } else {
                // inclusive end-of-day (BEST PRACTICE)
                return localDate
                        .plusDays(1)
                        .atStartOfDay(ZoneOffset.UTC)
                        .minusNanos(1)
                        .toInstant();
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format. Use yyyy-MM-dd (e.g. 2026-01-03)"
            );
        }
    }

}