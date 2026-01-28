package com.technonext.tripfinder.service.internal.impl;

import com.technonext.tripfinder.constants.CancellationConstants;
import com.technonext.tripfinder.enam.RadiusType;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.service.internal.RadiusCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Calculates CANCEL radius.
 * Currently returns fixed 200m based on requirements 30-34.
 * Future: May add dynamic calculation based on journey context, customer tier, etc.
 */
@Slf4j
@Component
public class CancelRadiusCalculator implements RadiusCalculator {

    @Override
    public double calculateRadius(
            LatLng startLocation,
            LatLng currentLocation,
            LatLng pickupLocation,
            Double distanceTravelled,
            Double totalDistance
    ) {
        log.debug("Calculating CANCEL radius: {} meters", CancellationConstants.CANCEL_RADIUS_METERS);

        // TODO: Future - Add dynamic logic if needed:
        // - Calculate based on journey progress
        // - Adjust based on customer tier
        // - Vary by traffic conditions

        return CancellationConstants.CANCEL_RADIUS_METERS;
    }

    @Override
    public RadiusType supports() {
        return RadiusType.CANCEL;
    }
}