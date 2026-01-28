package com.technonext.tripfinder.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.technonext.tripfinder.constants.Swagger.SuggestionController.*;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.mapper.SuggestedServiceMappingConverter;
import com.technonext.tripfinder.model.dto.request.AdminBoostUpdateRequestDTO;
import com.technonext.tripfinder.model.dto.request.DriverDetailsListRequest;
import com.technonext.tripfinder.model.dto.request.SuggestedServiceRequestDTO;
import com.technonext.tripfinder.model.dto.request.SuggestionTypeOptionRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.model.entity.SuggestedService;
import com.technonext.tripfinder.model.entity.SuggestedServiceMapping;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.DriverService;
import com.technonext.tripfinder.service.integration.UserService;
import com.technonext.tripfinder.service.internal.SuggestedServiceMappingService;
import com.technonext.tripfinder.service.internal.SuggestedServiceService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import com.technonext.tripfinder.validator.ServiceTypeOptionValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.Explode;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.technonext.tripfinder.constants.ApiLinks.*;
import static com.technonext.tripfinder.constants.Constant.*;
import static com.technonext.tripfinder.constants.status_dictionary.SuggestionStatusDictionary.*;

@RestController
@RequestMapping(API_VERSION)
@RequiredArgsConstructor
public class SuggestionController {

    private final SuggestedServiceMappingService suggestedServiceMappingService;
    private final ServiceTypeOptionValidator serviceTypeOptionValidator;
    private final SuggestedServiceService suggestedServiceService;
    private final UserService userService;
    private final DriverService driverService;
    private final SecurityUtils securityUtils;

    @Operation(
            summary = "Find Suggested Service",
            description = "Retrieves a suggested service by its unique identifier.",
            parameters = {
                    @Parameter(
                            in = ParameterIn.PATH,
                            name = "id",
                            description = "ID (e.g., 1, 2)",
                            required = true,
                            example = "1",
                            schema = @Schema(type = "integer", format = "int64")
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    schema = @Schema(implementation = SuggestedService.class)
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @GetMapping(GET_SUGGESTED_SERVICE)
    public ResponseEntity<ApiResponse<SuggestedService>> getById(@PathVariable int id) {
        SuggestedService result = suggestedServiceService.getById(id);
        return ResponseEntity.ok(ApiResponse.<SuggestedService>builder()
                .status(FETCH_SUGGESTED_SERVICE_BY_ID_SUCCESS.getStatusCode())
                .message(FETCH_SUGGESTED_SERVICE_BY_ID_SUCCESS.getMessage())
                .data(result)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = "Fetch list of Suggested Service",
            description = "Retrieves list of suggested service sorted by admin boosting, promo & user preferences criteria",
            parameters = {
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "latitude",
                            required = true,
                            description = "Latitude of the location (-90 to 90)",
                            example = "23.258792"
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "longitude",
                            required = true,
                            description = "Longitude of the location (-180 to 180)",
                            example = "90.148935"
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    array = @ArraySchema(schema = @Schema(implementation = SuggestedServiceResponseDTO.class))
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @GetMapping(SUGGESTED_SERVICE)
    public ResponseEntity<ApiResponse<List<SuggestedServiceResponseDTO>>> getSuggestedService(
            @RequestParam(name = "latitude") double lat, @RequestParam(name = "longitude") double lng) {
        String userId = securityUtils.getCurrentUserId();

        List<SuggestedServiceResponseDTO> finalSoredList = suggestedServiceService
                .getSortedSuggestedServices(userId, lat, lng);

        return ResponseEntity.ok(ApiResponse.<List<SuggestedServiceResponseDTO>>builder()
                .status(FETCH_ALL_SUGGESTED_SERVICE_SUCCESS.getStatusCode())
                .message(FETCH_ALL_SUGGESTED_SERVICE_SUCCESS.getMessage())
                .data(finalSoredList)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @Operation(
            summary = "Create a new suggested service",
            description = "Adds a new suggested service like car, rental, intercity etc",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = " Details to create suggested service",
                    content = @Content(
                            mediaType = MEDIA_TYPE_JSON,
                            schema = @Schema(implementation = SuggestedServiceRequestDTO.class),
                            examples = {
                                    @ExampleObject(name = SaveSuggestedService.CAR, value = SaveSuggestedService.CAR_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.BIKE, value = SaveSuggestedService.BIKE_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.CNG, value = SaveSuggestedService.CNG_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.PARCEL, value = SaveSuggestedService.PARCEL_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.RENTAL, value = SaveSuggestedService.RENTAL_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.SCHEDULE, value = SaveSuggestedService.SCHEDULE_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.INTERCITY_CAR, value = SaveSuggestedService.INTERCITY_CAR_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.INTERCITY_BIKE, value = SaveSuggestedService.INTERCITY_BIKE_VALUE)
                            }
                    )
            ),
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    schema = @Schema(implementation = SuggestedService.class)
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @PostMapping(SUGGESTED_SERVICE)
    public ResponseEntity<ApiResponse<SuggestedService>> create(@Valid @RequestBody SuggestedServiceRequestDTO request) {
        SuggestedService created = suggestedServiceService.create(request);
        return ResponseEntity.ok(ApiResponse.<SuggestedService>builder()
                .status(CREATE_SUGGESTED_SERVICE_SUCCESS.getStatusCode())
                .message(CREATE_SUGGESTED_SERVICE_SUCCESS.getMessage())
                .data(created)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = "Create a new suggested service",
            description = "Adds a new suggested service like car, rental, intercity etc",
            parameters = {
                    @Parameter(
                            in = ParameterIn.PATH,
                            name = "id",
                            description = "ID (e.g., 1, 2)",
                            required = true,
                            example = "1",
                            schema = @Schema(type = "integer", format = "int64")
                    )
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = " Details to create suggested service",
                    content = @Content(
                            mediaType = MEDIA_TYPE_JSON,
                            schema = @Schema(implementation = SuggestedServiceRequestDTO.class),
                            examples = {
                                    @ExampleObject(name = SaveSuggestedService.CAR, value = SaveSuggestedService.CAR_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.BIKE, value = SaveSuggestedService.BIKE_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.CNG, value = SaveSuggestedService.CNG_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.PARCEL, value = SaveSuggestedService.PARCEL_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.RENTAL, value = SaveSuggestedService.RENTAL_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.SCHEDULE, value = SaveSuggestedService.SCHEDULE_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.INTERCITY_CAR, value = SaveSuggestedService.INTERCITY_CAR_VALUE),
                                    @ExampleObject(name = SaveSuggestedService.INTERCITY_BIKE, value = SaveSuggestedService.INTERCITY_BIKE_VALUE)
                            }
                    )
            ),
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    schema = @Schema(implementation = SuggestedService.class)
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @PutMapping(UPDATE_SUGGESTED_SERVICE)
    public ResponseEntity<ApiResponse<SuggestedService>> update(
            @PathVariable Integer id,
            @RequestBody SuggestedServiceRequestDTO request) {
        SuggestedService created = suggestedServiceService.update(id, request);
        return ResponseEntity.ok(ApiResponse.<SuggestedService>builder()
                .status(UPDATE_SUGGESTED_SERVICE_SUCCESS.getStatusCode())
                .message(UPDATE_SUGGESTED_SERVICE_SUCCESS.getMessage())
                .data(created)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = UpdateAdminBoost.SUMMARY,
            description = UpdateAdminBoost.DESCRIPTION,
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MEDIA_TYPE_JSON,
                            schema = @Schema(implementation = AdminBoostUpdateRequestDTO.class),
                            examples = {
                                    @ExampleObject(name = UpdateAdminBoost.CAR_BOOST_TRUE, value = UpdateAdminBoost.CAR_BOOST_TRUE_VALUE),
                                    @ExampleObject(name = UpdateAdminBoost.BIKE_BOOST_TRUE, value = UpdateAdminBoost.BIKE_BOOST_TRUE_VALUE),
                                    @ExampleObject(name = UpdateAdminBoost.CAR_PRIME_BOOST_TRUE, value = UpdateAdminBoost.CAR_PRIME_BOOST_TRUE_VALUE),
                                    @ExampleObject(name = UpdateAdminBoost.BIKE_ECONOMY_BOOST_TRUE, value = UpdateAdminBoost.BIKE_ECONOMY_BOOST_TRUE_VALUE)
                            }
                    )
            ),
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    schema = @Schema(implementation = String.class)
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @PutMapping(ADMIN_BOOST)
    public ResponseEntity<ApiResponse<String>> updateAdminBoostedFlagForServiceType(
            @RequestBody AdminBoostUpdateRequestDTO requestDTO) {

        suggestedServiceMappingService.updateAdminBoostedFlag(
                requestDTO.getServiceType(),
                requestDTO.getServiceOption(),
                requestDTO.isAdminBoosted()
        );

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(UPDATE_ADMIN_BOOSTED_FLAG_FOR_SERVICE_TYPE.getStatusCode())
                .message(UPDATE_ADMIN_BOOSTED_FLAG_FOR_SERVICE_TYPE.getMessage())
                .data(String.format("Admin boosted for service type: %s, service option: %s, is admin boosted: %s",
                        requestDTO.getServiceType().name().toLowerCase(),
                        requestDTO.getServiceOption() == null ? "n/a" : requestDTO.getServiceOption().name().toLowerCase(),
                        requestDTO.isAdminBoosted()))
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = "Update admin boost of suggested service mapping",
            description = "Update admin boost of a suggested service. At a time one service can have admin boost",
            parameters = {
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "suggested_service_code",
                            description = "Suggested service code (e.g., 001, 002)",
                            required = true,
                            example = "001",
                            schema = @Schema(type = "string")
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    schema = @Schema(implementation = String.class)
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @PutMapping(ADMIN_BOOST_SUGGESTED_SERVICE)
    public ResponseEntity<ApiResponse<String>> updateAdminBoostedFlagForSuggestedService(
            @RequestParam(name = "suggested_service_code") String suggestedServiceCode) {

        suggestedServiceService.updateAdminBoostedFlag(suggestedServiceCode);

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(UPDATE_ADMIN_BOOSTED_FLAG_FOR_SUGGESTED_SERVICE.getStatusCode())
                .message(UPDATE_ADMIN_BOOSTED_FLAG_FOR_SUGGESTED_SERVICE.getMessage())
                .data("Admin boost updated successfully for suggested service")
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = "Delete a suggested service",
            description = "Delete a suggested service",
            parameters = {
                    @Parameter(
                            in = ParameterIn.PATH,
                            name = "id",
                            description = "ID (e.g., 1, 2)",
                            required = true,
                            example = "1",
                            schema = @Schema(type = "integer", format = "int64")
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content()
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @DeleteMapping(DELETE_SUGGESTED_SERVICE)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable int id) {
        suggestedServiceService.delete(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status(DELETE_SUGGESTED_SERVICE_SUCCESS.getStatusCode())
                .message(DELETE_SUGGESTED_SERVICE_SUCCESS.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = "Fetch list of service type and option",
            description = "Retrieves list of service type and option",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    array = @ArraySchema(schema = @Schema(implementation = TypeOptionDTO.class))
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @GetMapping(SERVICE_TYPE_OPTIONS)
    public ResponseEntity<ApiResponse<List<TypeOptionDTO>>> getServiceTypeOption() throws JsonProcessingException {
        List<TypeOptionDTO> post = suggestedServiceMappingService.getServiceTypeOption();
        return ResponseEntity.ok(ApiResponse.<List<TypeOptionDTO>>builder()
                .status(GET_SUGGESTED_SERVICE_OPTION_SUCCESS.getStatusCode())
                .message(GET_SUGGESTED_SERVICE_OPTION_SUCCESS.getMessage())
                .data(post)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = "Create a new suggested service mapping",
            description = "Adds a new suggested service mapping with service type, service option, booking type, " +
                    "schedule type, service category, trip type",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = " Details to create suggested service mapping",
                    content = @Content(
                            mediaType = MEDIA_TYPE_JSON,
                            schema = @Schema(implementation = SuggestionTypeOptionRequestDTO.class)
                    )
            ),
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    schema = @Schema(implementation = SuggestedServiceMapping.class)
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @PostMapping(SUGGESTED_SERVICE_MAPPING)
    public ResponseEntity<ApiResponse<SuggestedServiceMapping>> createSuggestionTypeOption(
            @RequestBody SuggestionTypeOptionRequestDTO requestDTO) throws JsonProcessingException {

        serviceTypeOptionValidator.validate(requestDTO.getServiceType(), requestDTO.getServiceOption());

        SuggestedServiceMapping suggestion = suggestedServiceMappingService.createSuggestion(requestDTO);
        return ResponseEntity.ok(ApiResponse.<SuggestedServiceMapping>builder()
                .status(CREATE_SUGGESTED_TYPE_OPTION_SUCCESS.getStatusCode())
                .message(CREATE_SUGGESTED_TYPE_OPTION_SUCCESS.getMessage())
                .data(suggestion)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = FindListOfSuggestedServiceMappingByAdminBoost.SUMMARY,
            description = FindListOfSuggestedServiceMappingByAdminBoost.DESCRIPTION,
            parameters = {
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "is_service_type_only",
                            schema = @Schema(implementation = Boolean.class)
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    array = @ArraySchema(schema = @Schema(implementation = ServiceConfigurationResponseDTO.class))
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @GetMapping(SUGGESTED_SERVICE_MAPPING)
    public ResponseEntity<ApiResponse<List<ServiceConfigurationResponseDTO>>> getSuggestionTypeOption(
            @RequestParam(required = false, name = "is_service_type_only") Boolean isServiceTypeOnly) {
        List<ServiceConfigurationResponseDTO> suggestion =
                suggestedServiceMappingService.getServiceConfigurations(isServiceTypeOnly);
        return ResponseEntity.ok(ApiResponse.<List<ServiceConfigurationResponseDTO>>builder()
                .status(GET_SUGGESTED_TYPE_OPTION_SUCCESS.getStatusCode())
                .message(GET_SUGGESTED_TYPE_OPTION_SUCCESS.getMessage())
                .data(suggestion)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @Operation(
            summary = "Find service preference for a user",
            description = "Retrieves service preference for a user",
            parameters = {
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "latitude",
                            required = true,
                            description = "Latitude of the location (-90 to 90)",
                            example = "23.258792"
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "longitude",
                            required = true,
                            description = "Longitude of the location (-180 to 180)",
                            example = "90.148935"
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    array = @ArraySchema(schema = @Schema(implementation = Object.class))
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @GetMapping(SERVICE_PREFERENCES)
    public ResponseEntity<ApiResponse<UserPreferenceResponseDTO>> getServicePreferences(
            @RequestParam(name = "latitude") double lat, @RequestParam(name = "longitude") double lng) {

        String userId = securityUtils.getCurrentUserId();
        Map<String, String> pathVariables = Map.of("userId", userId);
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("lat", String.valueOf(lat));
        queryParams.put("lng", String.valueOf(lng));
        UserPreferenceResponseDTO post = userService.getServicePreferences(pathVariables, queryParams);
        return ResponseEntity.ok(ApiResponse.<UserPreferenceResponseDTO>builder()
                .status(GET_SERVICE_PREFERENCES_SUCCESS.getStatusCode())
                .message(GET_SERVICE_PREFERENCES_SUCCESS.getMessage())
                .data(post)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @Operation(
            summary = "Find suggested service wise promotion",
            description = "Retrieves suggested service wise promotion",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    array = @ArraySchema(schema = @Schema(implementation = Object.class))
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @GetMapping(GET_AVAILABLE_PROMO)
    public ResponseEntity<ApiResponse<LinkedHashMap<String, Double>>> getSuggestedServiceWisePromotion() {
        String userId = securityUtils.getCurrentUserId();
        LinkedHashMap<String, Double> suggestedServiceWisePromotion =
                suggestedServiceService.getPromotionBySuggestedServiceId(userId);
        return ResponseEntity.ok(ApiResponse.<LinkedHashMap<String, Double>>builder()
                .status(GET_SUGGESTED_SERVICE_PROMO_SUCCESS.getStatusCode())
                .message(GET_SUGGESTED_SERVICE_PROMO_SUCCESS.getMessage())
                .data(suggestedServiceWisePromotion)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @Operation(
            summary = SearchSuggestedServiceMapping.SUMMARY,
            description = SearchSuggestedServiceMapping.DESCRIPTION,
            parameters = {
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "service_type",
                            description = "Service type (enum)",
                            array = @ArraySchema(schema = @Schema(implementation = ServiceType.class)),
                            explode = Explode.TRUE
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "service_option",
                            description = "Service option (enum)",
                            array = @ArraySchema(schema = @Schema(implementation = ServiceOption.class)),
                            explode = Explode.TRUE
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "booking_type",
                            description = "Booking type (enum)",
                            array = @ArraySchema(schema = @Schema(implementation = BookingType.class)),
                            explode = Explode.TRUE
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "schedule_type",
                            description = "Schedule type (enum)",
                            array = @ArraySchema(schema = @Schema(implementation = ScheduleType.class)),
                            explode = Explode.TRUE
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "service_category",
                            description = "Service category (enum)",
                            array = @ArraySchema(schema = @Schema(implementation = ServiceCategory.class)),
                            explode = Explode.TRUE
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "trip_type",
                            description = "Trip type (enum)",
                            array = @ArraySchema(schema = @Schema(implementation = TripType.class)),
                            explode = Explode.TRUE
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    array = @ArraySchema(schema = @Schema(implementation = SuggestedServiceMappingResponseDTO.class))
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @GetMapping(SUGGESTED_SERVICE_MAPPING_SEARCH)
    public ResponseEntity<ApiResponse<List<SuggestedServiceMappingResponseDTO>>> search(
            @RequestParam(value = "service_type", required = false) List<ServiceType> serviceTypeList,
            @RequestParam(value = "service_option", required = false) List<ServiceOption> serviceOptionList,
            @RequestParam(value = "booking_type", required = false) List<BookingType> bookingTypeList,
            @RequestParam(value = "schedule_type", required = false) List<ScheduleType> scheduleTypeList,
            @RequestParam(value = "service_category", required = false) List<ServiceCategory> serviceCategoryList,
            @RequestParam(value = "trip_type", required = false) List<TripType> tripTypeList
    ) {
        List<SuggestedServiceMappingResponseDTO> filteredList = suggestedServiceMappingService.search(
                        serviceTypeList, serviceOptionList, bookingTypeList, scheduleTypeList, serviceCategoryList, tripTypeList)
                .stream()
                .map(SuggestedServiceMappingConverter::toResponseDto)
                .toList();

        return ResponseEntity.ok(ApiResponse.<List<SuggestedServiceMappingResponseDTO>>builder()
                .status(SEARCH_SUGGESTED_SERVICE_SUCCESS.getStatusCode())
                .message(SEARCH_SUGGESTED_SERVICE_SUCCESS.getMessage())
                .data(filteredList)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @Operation(
            summary = DeleteSuggestedServiceMapping.SUMMARY,
            description = DeleteSuggestedServiceMapping.DESCRIPTION,
            parameters = {
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "service_type",
                            description = "Service type (enum)",
                            schema = @Schema(implementation = ServiceType.class)
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "service_option",
                            description = "Service option (enum)",
                            schema = @Schema(implementation = ServiceOption.class)
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "booking_type",
                            description = "Booking type (enum)",
                            schema = @Schema(implementation = BookingType.class)
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "schedule_type",
                            description = "Schedule type (enum)",
                            schema = @Schema(implementation = ScheduleType.class)
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "service_category",
                            description = "Service category (enum)",
                            schema = @Schema(implementation = ServiceCategory.class)
                    ),
                    @Parameter(
                            in = ParameterIn.QUERY,
                            name = "trip_type",
                            description = "Trip type (enum)",
                            schema = @Schema(implementation = TripType.class)
                    )
            },
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_OK_CODE,
                            description = HTTP_OK_DESCRIPTION,
                            content = @Content(
                                    mediaType = MEDIA_TYPE_JSON,
                                    schema = @Schema(implementation = String.class)
                            )
                    ),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = HTTP_INTERNAL_SERVER_ERROR_CODE,
                            description = HTTP_INTERNAL_SERVER_ERROR,
                            content = @Content()
                    )
            }
    )
    @DeleteMapping(SUGGESTED_SERVICE_MAPPING)
    public ResponseEntity<ApiResponse<String>> deleteSuggestedServiceMapping(
            @RequestParam(value = "service_type", required = false) ServiceType serviceType,
            @RequestParam(value = "service_option", required = false) ServiceOption serviceOption,
            @RequestParam(value = "booking_type", required = false) BookingType bookingType,
            @RequestParam(value = "schedule_type", required = false) ScheduleType scheduleType,
            @RequestParam(value = "service_category", required = false) ServiceCategory serviceCategory,
            @RequestParam(value = "trip_type", required = false) TripType tripType) {

        Long deletedCount = suggestedServiceMappingService.delete(
                serviceType, serviceOption, bookingType, scheduleType, serviceCategory, tripType);

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .status(DELETE_SUGGESTED_SERVICE_MAPPING_SUCCESS.getStatusCode())
                .message(DELETE_SUGGESTED_SERVICE_MAPPING_SUCCESS.getMessage())
                .data("Deleted Successfully %s records".formatted(deletedCount))
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @GetMapping(USER_DETAILS)
    public UserDetailsResponse userDetails(@PathVariable String userId) {
        return userService.getUserDetails(Map.of("userId", userId));
    }

    @GetMapping(DRIVER_DETAILS)
    public DriverInfoResponseDTO driverDetails() {
        return driverService.getDriverDetails();
    }

    @PostMapping(DRIVER_DETAILS)
    public PaginatedResponse<DriverInfoResponseDTO> listOfDriverDetails(
            @RequestBody DriverDetailsListRequest driverDetailsListRequest) {
        return driverService.getDriversDetails(
                driverDetailsListRequest, securityUtils.getCurrentAccessTokenWithBearerPrefix());
    }

}
