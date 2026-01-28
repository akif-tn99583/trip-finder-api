package com.technonext.tripfinder.service.internal.impl;

import com.technonext.tripfinder.enam.RadiusType;
import com.technonext.tripfinder.model.dto.CancellationContext;
import com.technonext.tripfinder.model.dto.CancellationRuleResult;
import com.technonext.tripfinder.service.internal.CancellationRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Rule 2: Validates cancellation based on radius zones.
 * Current Implementation: Always allows cancellation (PASS).
 * Based on requirements 30-34, cancellation is never blocked based on distance/radius.
 * Only fee implications vary (handled by WaitingTimeFeeRule).
 * Future: May add logic to block cancellation in specific radius zones based on new business rules.
 */
@Slf4j
@Component
@Order(2)
public class RadiusBasedCancellationRule implements CancellationRule {

    @Override
    public CancellationRuleResult evaluate(CancellationContext context) {
        log.debug("Evaluating RadiusBasedCancellationRule for trip: {}", context.getTripId());

        Double distance = context.getCurrentToPickupDistance();
        Double arrivedRadius = context.getArrivedRadiusMeters();
        Double nearbyRadius = context.getNearbyRadiusMeters();
        Double cancelRadius = context.getCancelRadiusMeters();

        if (distance == null) {
            log.warn("Distance is null. Allowing cancellation.");
            return CancellationRuleResult.pass(getRuleName());
        }

        // Determine current radius zone for debugging/monitoring
        RadiusType radiusZone = determineRadiusZone(distance, arrivedRadius, nearbyRadius, cancelRadius);
        log.debug("Driver in {} zone. Distance: {}m, Cancel: {}m, Nearby: {}m, Arrived: {}m",
                radiusZone != null ? radiusZone : "OUTSIDE_ALL_ZONES",
                distance, cancelRadius, nearbyRadius, arrivedRadius);

        // Current business rule: Always allow cancellation
        // Fee implications are handled by WaitingTimeFeeRule
        log.debug("Cancellation allowed (fee logic handled by other rules)");

        // TODO: Future business rules may add blocking logic here, such as:
        // - Block if within arrived radius during peak hours
        // - Block if premium rider and driver is nearby
        // - Block based on driver's cancellation history

        return CancellationRuleResult.pass(getRuleName());
    }

    /**
     * Determines which radius zone the driver is currently in.
     * Returns null if driver is outside all zones.
     */
    private RadiusType determineRadiusZone(Double distance, Double arrivedRadius,
                                           Double nearbyRadius, Double cancelRadius) {
        if (arrivedRadius != null && distance <= arrivedRadius) {
            return RadiusType.ARRIVED;
        }
        if (nearbyRadius != null && distance <= nearbyRadius) {
            return RadiusType.NEARBY;
        }
        if (cancelRadius != null && distance <= cancelRadius) {
            return RadiusType.CANCEL;
        }
        return null; // Outside all zones
    }

    @Override
    public int getOrder() {
        return 2;
    }

    @Override
    public String getRuleName() {
        return "RadiusBasedCancellationRule";
    }
}