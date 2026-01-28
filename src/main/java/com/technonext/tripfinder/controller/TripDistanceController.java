package com.technonext.tripfinder.controller;

import com.technonext.tripfinder.model.dto.request.DistanceRequest;
import com.technonext.tripfinder.model.dto.response.DistanceResponse;
import com.technonext.tripfinder.model.dto.response.MapMatchedDistanceResponse;
import com.technonext.tripfinder.model.dto.response.ServiceStatus;
import com.technonext.tripfinder.model.dto.response.TripDetails;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.TripDistanceService;
import com.technonext.tripfinder.utils.CsvRoadNetworkLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/trips/distance")
@RequiredArgsConstructor
public class TripDistanceController {

    private final TripDistanceService distanceService;
    private final CsvRoadNetworkLoader networkLoader;
    private final SecurityUtils securityUtils;


    @GetMapping("/map-matched")
    public ResponseEntity<MapMatchedDistanceResponse> calculateDistanceWithMapMatching(
            @RequestParam("participant_id") String participantId,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(value = "trip_id", required = false) String tripId) {


        try {
            String token = securityUtils.getCurrentAccessTokenWithBearerPrefix();
            double distanceMeters = distanceService.calculateTripDistanceWithMapMatching(
                    participantId, from, to, tripId, networkLoader, token
            );

            MapMatchedDistanceResponse response = MapMatchedDistanceResponse.builder()
                    .status("OK")
                    .participantId(participantId)
                    .tripId(tripId)
                    .distanceMeters(distanceMeters)
                    .distanceKm(distanceMeters / 1000.0)
                    .method("HMM_MAP_MATCHING")
                    .message("Distance calculated successfully using HMM map matching")
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            MapMatchedDistanceResponse error = MapMatchedDistanceResponse.builder()
                    .status("ERROR")
                    .message(e.getMessage())
                    .build();

            return ResponseEntity.internalServerError().body(error);
        }
    }
}
