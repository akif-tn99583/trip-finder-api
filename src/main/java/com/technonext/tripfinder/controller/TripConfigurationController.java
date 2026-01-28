package com.technonext.tripfinder.controller;

import com.technonext.tripfinder.enam.TripConfigurationType;
import com.technonext.tripfinder.model.dto.request.TripConfigurationRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.MetaData;
import com.technonext.tripfinder.model.dto.response.TripConfigurationOptionDTO;
import com.technonext.tripfinder.model.dto.response.TripConfigurationResponseDTO;
import com.technonext.tripfinder.service.internal.TripConfigurationService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.technonext.tripfinder.constants.ApiLinks.*;
import static com.technonext.tripfinder.constants.Constant.*;

@Deprecated(since = "No more usages")
@RestController
@RequestMapping(API_VERSION)
@Tag(name = TAG_NAME_TRIP_CONFIGURATION_CONTROLLER, description = TAG_DESCRIPTION_TRIP_CONTROLLER)
@RequiredArgsConstructor
@Slf4j
public class TripConfigurationController {

    private final TripConfigurationService tripConfigurationService;

    @GetMapping(GET_TRIP_CONFIGURATION)
    public ResponseEntity<ApiResponse<TripConfigurationResponseDTO>> getById(
            @PathVariable Long id
    ) {
        TripConfigurationResponseDTO response = tripConfigurationService.getTripConfigurationById(id);

        return ResponseEntity.ok(ApiResponse.<TripConfigurationResponseDTO>builder()
                .status(HttpStatus.OK.name())
                .message(REQUEST_SUCCESSFUL)
                .data(response)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @GetMapping(GET_TRIP_CONFIGURATION_ROOTS)
    public ResponseEntity<ApiResponse<List<TripConfigurationResponseDTO>>> getRoots() {
        List<TripConfigurationResponseDTO> response = tripConfigurationService.getTripConfigurationRoots();

        return ResponseEntity.ok(ApiResponse.<List<TripConfigurationResponseDTO>>builder()
                .status(HttpStatus.OK.name())
                .message(REQUEST_SUCCESSFUL)
                .data(response)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }


    @GetMapping(SEARCH_TRIP_CONFIGURATION)
    public ResponseEntity<ApiResponse<List<TripConfigurationResponseDTO>>> search(
            @RequestParam(required = false) String name
    ) {
        List<TripConfigurationResponseDTO> response = tripConfigurationService.search(name);

        return ResponseEntity.ok(ApiResponse.<List<TripConfigurationResponseDTO>>builder()
                .status(HttpStatus.OK.name())
                .message(REQUEST_SUCCESSFUL)
                .data(response)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }


    @GetMapping(SEARCH_TRIP_CONFIGURATION + TRIP_CONFIGURATION_OPTIONS)
    public ResponseEntity<ApiResponse<List<TripConfigurationOptionDTO>>> getTripConfigurationOptions(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) TripConfigurationType type
    ) {
        List<TripConfigurationOptionDTO> response = tripConfigurationService.getTripConfigurationOptions(name, type);

        return ResponseEntity.ok(ApiResponse.<List<TripConfigurationOptionDTO>>builder()
                .status(HttpStatus.OK.name())
                .message(REQUEST_SUCCESSFUL)
                .data(response)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }


    @PostMapping(ADD_TRIP_CONFIGURATION)
    public ResponseEntity<ApiResponse<TripConfigurationResponseDTO>> create(
            @RequestBody TripConfigurationRequestDTO tripConfigurationRequestDTO
    ) {
        TripConfigurationResponseDTO response = tripConfigurationService
                .createTripConfiguration(tripConfigurationRequestDTO);

        return ResponseEntity.ok(ApiResponse.<TripConfigurationResponseDTO>builder()
                .status(HttpStatus.CREATED.name())
                .message(REQUEST_SUCCESSFUL)
                .data(response)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @Operation(
            summary = "Upload Trip Configuration JSON File",
            description = "Uploads a nested trip configuration JSON file " +
                    "and stores the data in the database maintaining the hierarchy.",
            parameters = {
                    @Parameter(
                            in = ParameterIn.PATH,
                            description = "JSON file containing trip configuration",
                            required = true
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "200",
                            description = TRIP_CONFIGURATION_INSERTED_SUCCESSFULLY_FROM_JSON,
                            content = @Content()
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "400",
                            description = TRIP_CONFIGURATION_INSERTION_FAILED_FROM_JSON,
                            content = @Content()
                    )
            }
    )
    @PostMapping(value = ADD_TRIP_CONFIGURATION_BULK_ENTRY_FROM_JSON_FILE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> createTripConfigurationsFromJsonFile(@RequestParam("file") MultipartFile file) {
        tripConfigurationService.createNestedTripConfigurations(file);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(HttpStatus.OK.name())
                .message(REQUEST_SUCCESSFUL)
                .data(TRIP_CONFIGURATION_INSERTED_SUCCESSFULLY_FROM_JSON)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }


    @PutMapping(UPDATE_TRIP_CONFIGURATION)
    public ResponseEntity<ApiResponse<TripConfigurationResponseDTO>> update(
            @PathVariable Long id,
            @RequestBody TripConfigurationRequestDTO tripConfigurationRequestDTO
    ) {
        TripConfigurationResponseDTO response = tripConfigurationService
                .updateTripConfiguration(id, tripConfigurationRequestDTO);

        return ResponseEntity.ok(ApiResponse.<TripConfigurationResponseDTO>builder()
                .status(HttpStatus.OK.name())
                .message(REQUEST_SUCCESSFUL)
                .data(response)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }


    @DeleteMapping(DELETE_TRIP_CONFIGURATION)
    public ResponseEntity<ApiResponse<String>> delete(
            @PathVariable Long id
    ) {
        tripConfigurationService.deleteTripConfiguration(id);

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(HttpStatus.OK.name())
                .message(DELETED_SUCCESSFULLY)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

}