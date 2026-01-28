package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.LocationPoint;
import com.technonext.tripfinder.model.dto.response.ServiceStatus;
import com.technonext.tripfinder.service.integration.TripDistanceService;
import com.technonext.tripfinder.utils.CsvRoadNetworkLoader;
import com.technonext.tripfinder.utils.TripDistanceCalculator;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.technonext.tripfinder.constants.ApiLinks.ENDPOINT_LOCATION_HISTORY;
import static com.technonext.tripfinder.constants.Constant.LOCATION_SERVICE;
import static com.technonext.tripfinder.constants.Constant.TRIP_DISTANCE;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripDistanceServiceImpl implements TripDistanceService {

    private final CsvRoadNetworkLoader networkLoader;
    private final WebClientUtils webClientUtils;

    public ServiceStatus getStatus() {
        boolean loaded = networkLoader.isLoaded();
        String message;

        if (loaded) {
            TripDistanceCalculator.NetworkStatistics stats =
                    networkLoader.getCalculator().getNetworkStatistics();
            message = String.format("Road network loaded: %,d nodes, %,d edges",
                    stats.getNodeCount(), stats.getEdgeCount());
        } else {
            message = "Road network not loaded";
        }

        return new ServiceStatus(loaded, "HMM_MAP_MATCHING", message);
    }



    @Override
    public double calculateTripDistanceWithMapMatching(
            String participantId,
            Instant from,
            Instant to,
            String tripId,
            CsvRoadNetworkLoader networkLoader,
            String token) {

        log.info("   Calculating trip distance with HMM map matching");
        log.info("   Participant: {}", participantId);
        log.info("   From: {}", from);
        log.info("   To: {}", to);
        log.info("   Trip ID: {}", tripId);

        // Step 1: Call LocationService API to get GPS points

        ParameterizedTypeReference<ApiResponse<List<LocationPoint>>> typeRef =
                new ParameterizedTypeReference<>() {};

        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("participant_id", participantId);
        queryParams.put("from", from.toString());
        queryParams.put("to", to.toString());
        if (tripId != null && !tripId.isEmpty()) {
            queryParams.put("trip_id", tripId);
        }

        log.info(" Calling LocationService: {}{}", LOCATION_SERVICE, ENDPOINT_LOCATION_HISTORY);

        ApiResponse<List<LocationPoint>> response = webClientUtils.request(
                LOCATION_SERVICE,
                TRIP_DISTANCE,
                null,
                queryParams,
                null,
                HttpMethod.GET,
                typeRef,
                token,
                null
        );

        if (response.getData() == null || response.getData().isEmpty()) {
            log.warn("No GPS data returned from LocationService");
            return 0.0;
        }

        // Step 2: Convert to LatLng list
        List<LatLng> gpsTrace = response.getData().stream()
                .filter(p -> p.getLatitude() != null && p.getLongitude() != null)
                .map(p -> new LatLng(p.getLatitude(), p.getLongitude()))
                .collect(Collectors.toList());

        log.info("Fetched {} GPS points from LocationService", gpsTrace.size());

        if (gpsTrace.size() < 2) {
            log.warn("Need at least 2 GPS points, got {}", gpsTrace.size());
            return 0.0;
        }

        // Step 3: Use HMM map matching to calculate distance
        TripDistanceCalculator calculator = networkLoader.getCalculator();

        if (!networkLoader.isLoaded()) {
            log.warn("Road network not loaded - using straight-line distance");
            return calculator.calculateStraightLineDistance(gpsTrace);
        }

        // Use HMM map matching with road network
        TripDistanceCalculator.TripDistanceResult result =
                calculator.calculateDistanceWithDetails(gpsTrace);

        if (result.isMapMatchingUsed()) {
            log.info("   HMM Map Matching SUCCESS");
            log.info("   Distance: {} meters ({} km)",
                    result.getMatchedDistanceMeters(),
                    result.getMatchedDistanceMeters() / 1000.0);
            log.info("   Confidence: {}%", result.getMatchingConfidence() * 100);
            log.info("   Road Nodes: {}", result.getMatchedRoadPath().size());
        } else {
            log.warn("Map matching failed - using straight-line fallback: {} meters",
                    result.getStraightLineDistanceMeters());
        }

        return result.getMatchedDistanceMeters();
    }


    @Override
    public double calculateTripDistanceWithMapMatching(
            String participantId,
            Instant from,
            Instant to,
            String tripId,
            CsvRoadNetworkLoader networkLoader,
            String token,
            Double startLatitude,
            Double startLongitude,
            Double endLatitude,
            Double endLongitude) {

        log.info("   Calculating trip distance with HMM map matching");
        log.info("   Participant: {}", participantId);
        log.info("   From: {}", from);
        log.info("   To: {}", to);
        log.info("   Trip ID: {}", tripId);

        // Step 1: Call LocationService API to get GPS points

        ParameterizedTypeReference<ApiResponse<List<LocationPoint>>> typeRef =
                new ParameterizedTypeReference<>() {};

        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("participant_id", participantId);
        queryParams.put("from", from.toString());
        queryParams.put("to", to.toString());
        if (tripId != null && !tripId.isEmpty()) {
            queryParams.put("trip_id", tripId);
        }

        log.info(" Calling LocationService: {}{}", LOCATION_SERVICE, ENDPOINT_LOCATION_HISTORY);

        ApiResponse<List<LocationPoint>> response = webClientUtils.request(
                LOCATION_SERVICE,
                TRIP_DISTANCE,
                null,
                queryParams,
                null,
                HttpMethod.GET,
                typeRef,
                token,
                null
        );

        List<LatLng> gpsTrace = new ArrayList<>();

        if (response.getData() == null || response.getData().isEmpty()) {
            log.warn("No GPS data returned from LocationService");
        } else {

            gpsTrace = response.getData().stream()
                    .filter(p -> p.getLatitude() != null && p.getLongitude() != null)
                    .map(p -> new LatLng(p.getLatitude(), p.getLongitude()))
                    .collect(Collectors.toList());

            log.info("Fetched {} GPS points from LocationService", gpsTrace.size());
        }

        //Add start location if available
        if (startLatitude != null && startLongitude != null) {
            LatLng startLocation = new LatLng(startLatitude, startLongitude);
            gpsTrace.addFirst(startLocation);  // Insert at index 0
            log.info("Added trip START location to GPS trace: lat={}, lng={}", startLatitude, startLongitude);
        }

        // Add the provided end location if available
        if (endLatitude != null && endLongitude != null) {
            LatLng endLocation = new LatLng(endLatitude, endLongitude);
            gpsTrace.add(endLocation);
            log.info("Added trip END location to GPS trace: lat={}, lng={}", endLatitude, endLongitude);
        }

        if (gpsTrace.size() < 2) {
            log.warn("Need at least 2 GPS points, got {}", gpsTrace.size());
            return 0.0;
        }

        // Step 3: Use HMM map matching to calculate distance
        TripDistanceCalculator calculator = networkLoader.getCalculator();

        if (!networkLoader.isLoaded()) {
            log.warn("Road network not loaded - using straight-line distance");
            return calculator.calculateStraightLineDistance(gpsTrace);
        }

        // Use HMM map matching with road network
        TripDistanceCalculator.TripDistanceResult result =
                calculator.calculateDistanceWithDetails(gpsTrace);

        if (result.isMapMatchingUsed()) {
            log.info("   HMM Map Matching SUCCESS");
            log.info("   Distance: {} meters ({} km)",
                    result.getMatchedDistanceMeters(),
                    result.getMatchedDistanceMeters() / 1000.0);
            log.info("   Confidence: {}%", result.getMatchingConfidence() * 100);
            log.info("   Road Nodes: {}", result.getMatchedRoadPath().size());
        } else {
            log.warn("Map matching failed - using straight-line fallback: {} meters",
                    result.getStraightLineDistanceMeters());
        }

        return result.getMatchedDistanceMeters();
    }

}