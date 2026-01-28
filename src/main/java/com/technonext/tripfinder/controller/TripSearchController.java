package com.technonext.tripfinder.controller;

import com.technonext.tripfinder.model.dto.request.TripSearchRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.MetaData;
import com.technonext.tripfinder.model.dto.response.TripSearchResponseDTO;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.trip.search.TripSearchService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.technonext.tripfinder.constants.ApiLinks.API_VERSION;
import static com.technonext.tripfinder.constants.ApiLinks.TRIP_SEARCH;
import static com.technonext.tripfinder.constants.status_dictionary.TripSearchStatusDictionary.TRIP_SEARCH_SUCCESS;

@RestController
@RequestMapping(API_VERSION)
@RequiredArgsConstructor
@Validated
public class TripSearchController {

    private final TripSearchService tripSearchService;
    private final SecurityUtils securityUtils;

    @PostMapping(TRIP_SEARCH)
    public ResponseEntity<ApiResponse<TripSearchResponseDTO>> getTripSearch(@Valid @RequestBody TripSearchRequestDTO tripSearchRequest) {
        String bearerToken = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        TripSearchResponseDTO response = tripSearchService.tripSearchProcess(tripSearchRequest, bearerToken);
        return ResponseEntity.ok(ApiResponse.<TripSearchResponseDTO>builder()
                .status(TRIP_SEARCH_SUCCESS.getStatusCode())
                .message(TRIP_SEARCH_SUCCESS.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

}
