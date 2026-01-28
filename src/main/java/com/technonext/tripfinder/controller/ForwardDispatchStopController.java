package com.technonext.tripfinder.controller;

import com.technonext.tripfinder.model.dto.request.ForwardDispatchOptOutRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.ForwardDispatchOptOutResponseDTO;
import com.technonext.tripfinder.model.dto.response.MetaData;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.trip.track.ForwardDispatchOptOutService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.technonext.tripfinder.constants.ApiLinks.API_VERSION;
import static com.technonext.tripfinder.constants.ApiLinks.FORWARD_DISPATCH_STOP;
import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.TRIP_FORWARD_DISPATCH_STOP_SUCCESSFUL;

@Slf4j
@RestController
@RequestMapping(API_VERSION)
@RequiredArgsConstructor
public class ForwardDispatchStopController {

    private final ForwardDispatchOptOutService forwardDispatchOptOutService;

    @PostMapping(FORWARD_DISPATCH_STOP)
    public ResponseEntity<ApiResponse<ForwardDispatchOptOutResponseDTO>> optOutFromForwardDispatch(@Valid @RequestBody ForwardDispatchOptOutRequestDTO request) {
        ForwardDispatchOptOutResponseDTO response = forwardDispatchOptOutService.optOutFromForwardDispatch(request);
        return ResponseEntity.ok(ApiResponse.<ForwardDispatchOptOutResponseDTO>builder()
                .status(TRIP_FORWARD_DISPATCH_STOP_SUCCESSFUL.getStatusCode())
                .message(TRIP_FORWARD_DISPATCH_STOP_SUCCESSFUL.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

}
