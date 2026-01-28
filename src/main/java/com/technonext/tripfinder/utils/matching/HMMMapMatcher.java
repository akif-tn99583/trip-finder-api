package com.technonext.tripfinder.utils.matching;

import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.utils.DistanceCalculator;
import com.technonext.tripfinder.utils.graph.RoadNetwork;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implements Hidden Markov Model (HMM) based map matching to snap GPS traces to road network.
 * <p>
 * The algorithm works by:
 * 1. Finding candidate road nodes near each GPS point
 * 2. Using Viterbi algorithm to find the most likely sequence of road nodes
 * 3. Calculating the distance along the matched road path
 */
public class HMMMapMatcher {

    // Configuration for map matching behavior
    private final MapMatchingConfig config;
    private final RoadNetwork roadNetwork;

    public HMMMapMatcher(RoadNetwork roadNetwork, MapMatchingConfig config) {
        this.roadNetwork = roadNetwork;
        this.config = config;
    }

    public HMMMapMatcher(RoadNetwork roadNetwork) {
        this(roadNetwork, MapMatchingConfig.createDefault());
    }


    public Optional<MatchedPath> matchGPSTrace(List<LatLng> gpsPoints) {
        if (gpsPoints == null || gpsPoints.size() < 2) {
            return Optional.empty();
        }

        // Filter out null points
        List<LatLng> validPoints = gpsPoints.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (validPoints.size() < 2) {
            return Optional.empty();
        }

        // Step 1: Find candidate nodes for each GPS point
        List<List<RoadCandidate>> allCandidates = findCandidatesForAllPoints(validPoints);

        // If any GPS point has no candidates, matching fails
        if (allCandidates.stream().anyMatch(List::isEmpty)) {
            return Optional.empty();
        }

        // Step 2: Run Viterbi algorithm to find most likely path
        ViterbiResult viterbiResult = runViterbiAlgorithm(validPoints, allCandidates);

        if (viterbiResult == null) {
            return Optional.empty();
        }

        // Step 3: Build the matched path from Viterbi result
        List<Integer> matchedNodeIds = buildNodeSequence(allCandidates, viterbiResult);

        // Remove consecutive duplicates
        List<Integer> compressedPath = removeConsecutiveDuplicates(matchedNodeIds);

        // Calculate total distance
        double totalDistance = calculatePathDistance(compressedPath);

        if (Double.isInfinite(totalDistance) || totalDistance < 0) {
            return Optional.empty();
        }

        // Calculate confidence based on GPS-to-road distance
        double confidence = calculateMatchQuality(validPoints, allCandidates, viterbiResult);

        return Optional.of(new MatchedPath(
                compressedPath,
                totalDistance,
                confidence
        ));
    }


    private double calculateMatchQuality(
            List<LatLng> gpsPoints,
            List<List<RoadCandidate>> candidates,
            ViterbiResult viterbiResult) {

        double totalError = 0.0;
        List<Integer> path = viterbiResult.getBestPath();

        for (int i = 0; i < path.size(); i++) {
            int candidateIdx = path.get(i);
            RoadCandidate matched = candidates.get(i).get(candidateIdx);
            totalError += matched.getDistanceToGPS();
        }

        double avgError = totalError / gpsPoints.size();

        // Convert average error to confidence score
        // 0m error = 1.0 confidence
        // 50m error = 0.0 confidence
        double maxAcceptableError = config.getCandidateRadiusMeters();
        double confidence = 1.0 - (avgError / maxAcceptableError);

        return Math.max(0.0, Math.min(1.0, confidence));
    }



    private List<List<RoadCandidate>> findCandidatesForAllPoints(List<LatLng> gpsPoints) {
        List<List<RoadCandidate>> allCandidates = new ArrayList<>();

        for (LatLng gpsPoint : gpsPoints) {
            List<RoadCandidate> candidates = findCandidatesForPoint(gpsPoint);
            allCandidates.add(candidates);
        }

        return allCandidates;
    }

    private List<RoadCandidate> findCandidatesForPoint(LatLng gpsPoint) {
        // First try with configured radius
        List<RoadNetwork.NearbyNode> nearbyNodes = roadNetwork.findNodesWithinRadius(
                gpsPoint,
                config.getCandidateRadiusMeters()
        );

        // If no candidates found, try with larger radius
        if (nearbyNodes.isEmpty()) {
            nearbyNodes = roadNetwork.findNodesWithinRadius(
                    gpsPoint,
                    config.getCandidateRadiusMeters() * 2
            );
        }

        // Sort by distance and take the closest ones
        nearbyNodes.sort(Comparator.comparingDouble(RoadNetwork.NearbyNode::getDistanceToQuery));

        return nearbyNodes.stream()
                .limit(config.getMaxCandidatesPerPoint())
                .map(node -> new RoadCandidate(
                        node.getNodeId(),
                        node.getLocation(),
                        node.getDistanceToQuery()
                ))
                .collect(Collectors.toList());
    }


    private ViterbiResult runViterbiAlgorithm(
            List<LatLng> gpsPoints,
            List<List<RoadCandidate>> candidatesPerPoint) {

        int numTimeSteps = gpsPoints.size();

        // probability[t][candidateIndex] = best probability to reach this candidate at time t
        List<double[]> probability = new ArrayList<>();

        // previousCandidate[t][candidateIndex] = best previous candidate index at t-1
        List<int[]> previousCandidate = new ArrayList<>();

        // Initialize first time step
        int numFirstCandidates = candidatesPerPoint.getFirst().size();
        double[] firstProbabilities = new double[numFirstCandidates];

        for (int i = 0; i < numFirstCandidates; i++) {
            RoadCandidate candidate = candidatesPerPoint.getFirst().get(i);
            firstProbabilities[i] = calculateEmissionProbability(
                    gpsPoints.getFirst(),
                    candidate.getLocation()
            );
        }

        probability.add(firstProbabilities);
        previousCandidate.add(new int[numFirstCandidates]); // Not used for first step

        // Process remaining time steps
        for (int t = 1; t < numTimeSteps; t++) {
            List<RoadCandidate> currentCandidates = candidatesPerPoint.get(t);
            List<RoadCandidate> previousCandidates = candidatesPerPoint.get(t - 1);

            double[] currentProbabilities = new double[currentCandidates.size()];
            int[] currentPrevious = new int[currentCandidates.size()];
            Arrays.fill(currentProbabilities, Double.NEGATIVE_INFINITY);

            for (int currIdx = 0; currIdx < currentCandidates.size(); currIdx++) {
                RoadCandidate currentCandidate = currentCandidates.get(currIdx);

                double emissionProb = calculateEmissionProbability(
                        gpsPoints.get(t),
                        currentCandidate.getLocation()
                );

                double bestProbability = Double.NEGATIVE_INFINITY;
                int bestPreviousIdx = 0;

                // Find the best previous candidate
                for (int prevIdx = 0; prevIdx < previousCandidates.size(); prevIdx++) {
                    RoadCandidate prevCandidate = previousCandidates.get(prevIdx);

                    double roadDistance = roadNetwork.findShortestPathDistance(
                            prevCandidate.getNodeId(),
                            currentCandidate.getNodeId()
                    );

                    double transitionProb = calculateTransitionProbability(
                            prevCandidate.getLocation(),
                            currentCandidate.getLocation(),
                            gpsPoints.get(t - 1),
                            gpsPoints.get(t),
                            roadDistance
                    );

                    double totalProbability = probability.get(t - 1)[prevIdx] + transitionProb;

                    if (totalProbability > bestProbability) {
                        bestProbability = totalProbability;
                        bestPreviousIdx = prevIdx;
                    }
                }

                currentProbabilities[currIdx] = bestProbability + emissionProb;
                currentPrevious[currIdx] = bestPreviousIdx;
            }

            probability.add(currentProbabilities);
            previousCandidate.add(currentPrevious);
        }

        // Find the best final state
        double[] lastProbabilities = probability.get(numTimeSteps - 1);
        double bestFinalProbability = Double.NEGATIVE_INFINITY;
        int bestFinalIdx = 0;

        for (int i = 0; i < lastProbabilities.length; i++) {
            if (lastProbabilities[i] > bestFinalProbability) {
                bestFinalProbability = lastProbabilities[i];
                bestFinalIdx = i;
            }
        }

        // Backtrack to find the best path
        List<Integer> bestPath = new ArrayList<>(Collections.nCopies(numTimeSteps, 0));
        int currentIdx = bestFinalIdx;

        for (int t = numTimeSteps - 1; t >= 0; t--) {
            bestPath.set(t, currentIdx);
            if (t > 0) {
                currentIdx = previousCandidate.get(t)[currentIdx];
            }
        }

        return new ViterbiResult(bestPath, bestFinalProbability);
    }


    private double calculateEmissionProbability(LatLng gpsPoint, LatLng roadNode) {
        double distance = DistanceCalculator.calculateDistance(gpsPoint, roadNode);
        double sigma = config.getGpsStdDevMeters();

        // Log probability of Gaussian distribution
        return -(distance * distance) / (2.0 * sigma * sigma);
    }


    private double calculateTransitionProbability(
            LatLng prevRoadNode,
            LatLng currRoadNode,
            LatLng prevGPS,
            LatLng currGPS,
            double roadDistance) {

        if (Double.isInfinite(roadDistance)) {
            return Double.NEGATIVE_INFINITY;
        }

        double gpsDistance = DistanceCalculator.calculateDistance(prevGPS, currGPS);
        double difference = Math.abs(roadDistance - gpsDistance);

        // Exponential decay based on difference
        return -difference / config.getTransitionBetaMeters();
    }

    private List<Integer> buildNodeSequence(
            List<List<RoadCandidate>> candidates,
            ViterbiResult viterbiResult) {

        List<Integer> nodeIds = new ArrayList<>();
        List<Integer> path = viterbiResult.getBestPath();

        for (int t = 0; t < path.size(); t++) {
            int candidateIdx = path.get(t);
            RoadCandidate chosen = candidates.get(t).get(candidateIdx);
            nodeIds.add(chosen.getNodeId());
        }

        return nodeIds;
    }

    private List<Integer> removeConsecutiveDuplicates(List<Integer> list) {
        if (list.isEmpty()) {
            return new ArrayList<>();
        }

        List<Integer> result = new ArrayList<>();
        Integer previous = null;

        for (Integer current : list) {
            if (previous == null || !previous.equals(current)) {
                result.add(current);
            }
            previous = current;
        }

        return result;
    }

    private double calculatePathDistance(List<Integer> nodePath) {
        if (nodePath.size() < 2) {
            return 0.0;
        }

        double totalDistance = 0.0;

        for (int i = 0; i < nodePath.size() - 1; i++) {
            int fromNode = nodePath.get(i);
            int toNode = nodePath.get(i + 1);

            double distance = roadNetwork.findShortestPathDistance(fromNode, toNode);

            if (Double.isInfinite(distance)) {
                // Fallback to straight-line distance if no road path found
                RoadNetwork.RoadNode from = roadNetwork.getNode(fromNode);
                RoadNetwork.RoadNode to = roadNetwork.getNode(toNode);

                if (from != null && to != null) {
                    distance = DistanceCalculator.calculateDistance(
                            from.getLocation(),
                            to.getLocation()
                    );
                } else {
                    return Double.POSITIVE_INFINITY;
                }
            }

            totalDistance += distance;
        }

        return totalDistance;
    }

    // Inner classes

    @Getter
    private static class RoadCandidate {
        private final int nodeId;
        private final LatLng location;
        private final double distanceToGPS;

        public RoadCandidate(int nodeId, LatLng location, double distanceToGPS) {
            this.nodeId = nodeId;
            this.location = location;
            this.distanceToGPS = distanceToGPS;
        }

    }

    @Getter
    private static class ViterbiResult {
        private final List<Integer> bestPath;
        private final double probability;

        public ViterbiResult(List<Integer> bestPath, double probability) {
            this.bestPath = bestPath;
            this.probability = probability;
        }

    }

    @Getter
    public static class MatchedPath {
        private final List<Integer> nodeSequence;
        private final double distanceMeters;
        private final double confidence;

        public MatchedPath(List<Integer> nodeSequence, double distanceMeters, double confidence) {
            this.nodeSequence = nodeSequence;
            this.distanceMeters = distanceMeters;
            this.confidence = confidence;
        }

        @Override
        public String toString() {
            return String.format(
                    "MatchedPath{distance=%.2fm, nodes=%d, confidence=%.2f}",
                    distanceMeters, nodeSequence.size(), confidence
            );
        }
    }
}