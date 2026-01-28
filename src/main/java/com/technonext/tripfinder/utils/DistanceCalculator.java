package com.technonext.tripfinder.utils;

import com.technonext.tripfinder.model.dto.LatLng;

/**
 * Utility class for distance calculations using Haversine formula.
 * Calculates the great-circle distance between two points on Earth.
 */
public class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double METERS_PER_KM = 1000.0;

    /**
     * Calculate distance between two locations using Haversine formula
     *
     * @param from Starting location
     * @param to Ending location
     * @return Distance in meters
     */
    public static double calculateDistance(LatLng from, LatLng to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Locations cannot be null");
        }

        double lat1 = Math.toRadians(from.getLatitude());
        double lon1 = Math.toRadians(from.getLongitude());
        double lat2 = Math.toRadians(to.getLatitude());
        double lon2 = Math.toRadians(to.getLongitude());

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distanceKm = EARTH_RADIUS_KM * c;
        return distanceKm * METERS_PER_KM; // Convert to meters
    }

    /**
     * Check if a location is within a given radius of another location
     *
     * @param current Current location
     * @param target Target location
     * @param radiusInMeters Radius threshold in meters
     * @return true if within radius, false otherwise
     */
    public static boolean isWithinRadius(LatLng current, LatLng target, double radiusInMeters) {
        double distance = calculateDistance(current, target);
        return distance <= radiusInMeters;
    }
}