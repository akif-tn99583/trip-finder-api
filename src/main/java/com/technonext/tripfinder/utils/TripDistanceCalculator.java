package com.technonext.tripfinder.utils;

import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.utils.graph.RoadNetwork;
import com.technonext.tripfinder.utils.matching.HMMMapMatcher;
import com.technonext.tripfinder.utils.matching.MapMatchingConfig;
import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Main service for calculating trip distances from GPS traces.
 * <p>
 * This class provides a simple API that:
 * 1. Uses map matching with road network when available (more accurate)
 * 2. Falls back to simple straight-line distance if map matching fails
 *
 */
public class TripDistanceCalculator {

    private static final int MIN_GPS_POINTS = 2;
    private static final double MAX_SEGMENT_DISTANCE_METERS = 10000; // 10km filter for anomalies

    private final RoadNetwork roadNetwork;
    private final MapMatchingConfig mapMatchingConfig;
    private HMMMapMatcher mapMatcher;

    public TripDistanceCalculator() {
        this(MapMatchingConfig.createDefault());
    }

    public TripDistanceCalculator(MapMatchingConfig config) {
        this.roadNetwork = new RoadNetwork();
        this.mapMatchingConfig = config;
        this.mapMatcher = null;
    }

    // Public API

    public TripDistanceResult calculateDistanceWithDetails(List<LatLng> gpsPoints) {
        if (!isValidInput(gpsPoints)) {
            return TripDistanceResult.empty();
        }

        double straightLineDistance = calculateStraightLineDistance(gpsPoints);

        if (!hasRoadNetwork()) {
            return TripDistanceResult.createStraightLineOnly(straightLineDistance);
        }

        try {
            Optional<HMMMapMatcher.MatchedPath> matchResult = getMapMatcher()
                    .matchGPSTrace(gpsPoints);

            if (matchResult.isPresent()) {
                HMMMapMatcher.MatchedPath matched = matchResult.get();
                return TripDistanceResult.createMatched(
                        matched.getDistanceMeters(),
                        straightLineDistance,
                        matched.getNodeSequence(),
                        matched.getConfidence()
                );
            }
        } catch (Exception e) {
            System.err.println("Map matching failed: " + e.getMessage());
        }

        return TripDistanceResult.createStraightLineOnly(straightLineDistance);
    }


    public double calculateStraightLineDistance(List<LatLng> gpsPoints) {
        if (!isValidInput(gpsPoints)) {
            return 0.0;
        }

        List<LatLng> validPoints = filterNullPoints(gpsPoints);

        if (validPoints.size() < MIN_GPS_POINTS) {
            return 0.0;
        }

        double totalDistance = 0.0;

        for (int i = 0; i < validPoints.size() - 1; i++) {
            LatLng from = validPoints.get(i);
            LatLng to = validPoints.get(i + 1);

            double segmentDistance = DistanceCalculator.calculateDistance(from, to);

            // Filter out unrealistic GPS jumps (likely errors)
            if (segmentDistance < MAX_SEGMENT_DISTANCE_METERS) {
                totalDistance += segmentDistance;
            }
        }

        return totalDistance;
    }



    public NetworkStatistics getNetworkStatistics() {
        return new NetworkStatistics(
                roadNetwork.getNodeCount(),
                roadNetwork.getEdgeCount()
        );
    }


    private boolean isValidInput(List<LatLng> gpsPoints) {
        return gpsPoints != null && gpsPoints.size() >= MIN_GPS_POINTS;
    }

    private List<LatLng> filterNullPoints(List<LatLng> gpsPoints) {
        return gpsPoints.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private boolean hasRoadNetwork() {
        return !roadNetwork.isEmpty();
    }

    private HMMMapMatcher getMapMatcher() {
        if (mapMatcher == null) {
            mapMatcher = new HMMMapMatcher(roadNetwork, mapMatchingConfig);
        }
        return mapMatcher;
    }


    @Getter
    public static class TripDistanceResult {
        private final double matchedDistanceMeters;
        private final double straightLineDistanceMeters;
        private final List<Integer> matchedRoadPath;
        private final double matchingConfidence;
        private final boolean mapMatchingUsed;

        private TripDistanceResult(
                double matchedDistanceMeters,
                double straightLineDistanceMeters,
                List<Integer> matchedRoadPath,
                double matchingConfidence,
                boolean mapMatchingUsed) {
            this.matchedDistanceMeters = matchedDistanceMeters;
            this.straightLineDistanceMeters = straightLineDistanceMeters;
            this.matchedRoadPath = matchedRoadPath;
            this.matchingConfidence = matchingConfidence;
            this.mapMatchingUsed = mapMatchingUsed;
        }

        public static TripDistanceResult empty() {
            return new TripDistanceResult(0.0, 0.0, Collections.emptyList(), 0.0, false);
        }

        public static TripDistanceResult createStraightLineOnly(double distance) {
            return new TripDistanceResult(distance, distance, Collections.emptyList(), 0.0, false);
        }

        public static TripDistanceResult createMatched(
                double matchedDistance,
                double straightLineDistance,
                List<Integer> path,
                double confidence) {
            return new TripDistanceResult(
                    matchedDistance,
                    straightLineDistance,
                    path,
                    confidence,
                    true
            );
        }


        public double getBestDistanceEstimate() {
            return matchedDistanceMeters;
        }

        @Override
        public String toString() {
            return String.format(
                    "TripDistance{matched=%.2fm, straightLine=%.2fm, roadNodes=%d, confidence=%.2f, mapMatched=%s}",
                    matchedDistanceMeters, straightLineDistanceMeters,
                    matchedRoadPath.size(), matchingConfidence, mapMatchingUsed
            );
        }
    }


    @Getter
    public static class NetworkStatistics {
        private final int nodeCount;
        private final int edgeCount;

        public NetworkStatistics(int nodeCount, int edgeCount) {
            this.nodeCount = nodeCount;
            this.edgeCount = edgeCount;
        }

        @Override
        public String toString() {
            return String.format("Network{nodes=%d, edges=%d}", nodeCount, edgeCount);
        }
    }
}
