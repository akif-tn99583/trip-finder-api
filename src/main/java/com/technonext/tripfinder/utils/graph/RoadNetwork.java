package com.technonext.tripfinder.utils.graph;

import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.utils.DistanceCalculator;
import lombok.Getter;

import java.util.*;

public class RoadNetwork {

    private final Map<Integer, RoadNode> nodes;
    private final Map<Integer, List<RoadEdge>> adjacencyList;
    private final Map<String, Double> shortestPathCache;

    public RoadNetwork() {
        this.nodes = new HashMap<>();
        this.adjacencyList = new HashMap<>();
        this.shortestPathCache = new HashMap<>();
    }


    public void addNode(int nodeId, LatLng location) {
        if (location == null) {
            throw new IllegalArgumentException("Location cannot be null");
        }
        nodes.put(nodeId, new RoadNode(nodeId, location));
        adjacencyList.putIfAbsent(nodeId, new ArrayList<>());
    }


    public void addEdge(int fromNodeId, int toNodeId) {
        RoadNode fromNode = nodes.get(fromNodeId);
        RoadNode toNode = nodes.get(toNodeId);

        if (fromNode == null || toNode == null) {
            throw new IllegalArgumentException("Both nodes must exist before adding edge");
        }

        double distance = DistanceCalculator.calculateDistance(
                fromNode.getLocation(),
                toNode.getLocation()
        );

        adjacencyList.computeIfAbsent(fromNodeId, k -> new ArrayList<>())
                .add(new RoadEdge(toNodeId, distance));
    }


    public void addBidirectionalEdge(int node1Id, int node2Id) {
        addEdge(node1Id, node2Id);
        addEdge(node2Id, node1Id);
    }


    public List<NearbyNode> findNodesWithinRadius(LatLng point, double radiusMeters) {
        List<NearbyNode> nearbyNodes = new ArrayList<>();

        for (RoadNode node : nodes.values()) {
            double distance = DistanceCalculator.calculateDistance(point, node.getLocation());
            if (distance <= radiusMeters) {
                nearbyNodes.add(new NearbyNode(node.getId(), node.getLocation(), distance));
            }
        }

        return nearbyNodes;
    }


    public double findShortestPathDistance(int sourceId, int targetId) {
        if (sourceId == targetId) {
            return 0.0;
        }

        // Check cache first
        String cacheKey = sourceId + "->" + targetId;
        if (shortestPathCache.containsKey(cacheKey)) {
            return shortestPathCache.get(cacheKey);
        }

        if (!nodes.containsKey(sourceId) || !nodes.containsKey(targetId)) {
            return Double.POSITIVE_INFINITY;
        }

        // Run Dijkstra's algorithm
        double distance = runDijkstra(sourceId, targetId);

        // Cache the result
        shortestPathCache.put(cacheKey, distance);

        return distance;
    }

    private double runDijkstra(int sourceId, int targetId) {
        PriorityQueue<NodeWithDistance> queue = new PriorityQueue<>(
                Comparator.comparingDouble(NodeWithDistance::getDistance)
        );

        Map<Integer, Double> shortestDistances = new HashMap<>();
        Set<Integer> visited = new HashSet<>();

        shortestDistances.put(sourceId, 0.0);
        queue.add(new NodeWithDistance(sourceId, 0.0));

        int iterations = 0;
        final int MAX_ITERATIONS = nodes.size() * 10; // Safety limit

        while (!queue.isEmpty() && iterations++ < MAX_ITERATIONS) {
            NodeWithDistance current = queue.poll();

            // Skip if already visited
            if (!visited.add(current.getNodeId())) {
                continue;
            }

            // Found the target
            if (current.getNodeId() == targetId) {
                return current.getDistance();
            }

            // Skip if we've already found a better path
            double currentBestDistance = shortestDistances.getOrDefault(
                    current.getNodeId(),
                    Double.POSITIVE_INFINITY
            );

            if (current.getDistance() > currentBestDistance) {
                continue;
            }

            // Check all neighbors
            List<RoadEdge> neighbors = adjacencyList.getOrDefault(
                    current.getNodeId(),
                    Collections.emptyList()
            );

            for (RoadEdge edge : neighbors) {
                double newDistance = current.getDistance() + edge.getWeight();
                double neighborBestDistance = shortestDistances.getOrDefault(
                        edge.getToNodeId(),
                        Double.POSITIVE_INFINITY
                );

                if (newDistance < neighborBestDistance) {
                    shortestDistances.put(edge.getToNodeId(), newDistance);
                    queue.add(new NodeWithDistance(edge.getToNodeId(), newDistance));
                }
            }
        }

        if (iterations >= MAX_ITERATIONS) {
            System.err.println("Dijkstra exceeded max iterations");
        }

        return Double.POSITIVE_INFINITY;
    }

    public RoadNode getNode(int nodeId) {
        return nodes.get(nodeId);
    }

    public int getNodeCount() {
        return nodes.size();
    }

    public int getEdgeCount() {
        return adjacencyList.values().stream()
                .mapToInt(List::size)
                .sum();
    }

    public boolean isEmpty() {
        return nodes.isEmpty();
    }


    // Inner classes

    @Getter
    public static class RoadNode {
        private final int id;
        private final LatLng location;

        public RoadNode(int id, LatLng location) {
            this.id = id;
            this.location = location;
        }

    }

    @Getter
    private static class RoadEdge {
        private final int toNodeId;
        private final double weight;

        public RoadEdge(int toNodeId, double weight) {
            this.toNodeId = toNodeId;
            this.weight = weight;
        }

    }

    @Getter
    public static class NearbyNode {
        private final int nodeId;
        private final LatLng location;
        private final double distanceToQuery;

        public NearbyNode(int nodeId, LatLng location, double distanceToQuery) {
            this.nodeId = nodeId;
            this.location = location;
            this.distanceToQuery = distanceToQuery;
        }

    }

    @Getter
    private static class NodeWithDistance {
        private final int nodeId;
        private final double distance;

        public NodeWithDistance(int nodeId, double distance) {
            this.nodeId = nodeId;
            this.distance = distance;
        }

    }
}