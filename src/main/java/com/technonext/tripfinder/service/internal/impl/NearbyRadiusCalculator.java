package com.technonext.tripfinder.service.internal.impl;

import com.technonext.tripfinder.constants.CancellationConstants;
import com.technonext.tripfinder.enam.RadiusType;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.service.internal.RadiusCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Calculates NEARBY radius.
 * Returns fixed value from configuration.
 * Future: May include dynamic business logic based on context.
 */
@Slf4j
@Component
public class NearbyRadiusCalculator implements RadiusCalculator {

    @Override
    public double calculateRadius(
            LatLng startLocation,
            LatLng currentLocation,
            LatLng pickupLocation,
            Double distanceTravelled,
            Double totalDistance
    ) {
        log.debug("Calculating NEARBY radius: {} meters", CancellationConstants.NEARBY_RADIUS_METERS);
        return CancellationConstants.NEARBY_RADIUS_METERS;
    }

    @Override
    public RadiusType supports() {
        return RadiusType.NEARBY;
    }
}