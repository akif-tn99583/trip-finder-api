package com.technonext.tripfinder.service.internal;

import com.technonext.tripfinder.enam.RadiusType;
import com.technonext.tripfinder.model.dto.LatLng;

/**
 * Strategy interface for radius calculation.
 * Each implementation handles a specific RadiusType.
 */
public interface RadiusCalculator {

    /**
     * Calculate radius based on the implementation's logic
     *
     * @param startLocation Driver's starting location when trip paired (optional)
     * @param currentLocation Driver's current location
     * @param pickupLocation Pickup location
     * @param distanceTravelled Distance already travelled by driver (optional)
     * @param totalDistance Total distance from driver to pickup (optional)
     * @return Calculated radius in meters
     */
    double calculateRadius(
            LatLng startLocation,
            LatLng currentLocation,
            LatLng pickupLocation,
            Double distanceTravelled,
            Double totalDistance
    );

    /**
     * Returns the RadiusType this calculator supports
     *
     * @return RadiusType supported by this implementation
     */
    RadiusType supports();
}
