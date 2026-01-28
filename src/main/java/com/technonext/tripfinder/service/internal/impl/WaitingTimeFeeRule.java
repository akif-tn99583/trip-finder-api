package com.technonext.tripfinder.service.internal.impl;

import com.technonext.tripfinder.constants.CancellationConstants;
import com.technonext.tripfinder.enam.CancelledBy;
import com.technonext.tripfinder.model.dto.CancellationContext;
import com.technonext.tripfinder.model.dto.CancellationRuleResult;
import com.technonext.tripfinder.service.internal.CancellationRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Determines if cancellation fee should be charged based on:
 * - Initial journey distance (tagged distance)
 * - Current proximity to pickup
 * - Travel progress (70% rule)
 * - Waiting time
 * - Who cancelled (driver vs user)
 * Covers Requirements 30-34:
 * 30. Short journey + within 200m + waited 5min + anyone cancels → Fee
 * 31. Short journey + within 200m + user cancels → Fee
 * 32. Short journey + within 200m + driver cancels → No fee (unless 5min wait)
 * 33. Long journey + travelled ≥70% + anyone cancels → Fee
 * 34. Long journey + within 200m + anyone cancels → Fee
 */
@Slf4j
@Component
@Order(3)
public class WaitingTimeFeeRule implements CancellationRule {

    @Override
    public CancellationRuleResult evaluate(CancellationContext context) {
        log.debug("Evaluating WaitingTimeFeeRule for trip: {}", context.getTripId());

        // Determine journey type
        Double totalDistance = context.getTotalDistance();

        if (totalDistance == null) {
            log.warn("Cannot determine journey type - totalDistance is null. No fee applicable.");
            return CancellationRuleResult.pass(getRuleName());
        }

        log.debug("Total journey distance: {}m", totalDistance);

        // Route to appropriate logic based on journey type
        if (totalDistance <= CancellationConstants.SHORT_JOURNEY_THRESHOLD_METERS) {
            return evaluateShortJourneyFee(context);
        } else {
            return evaluateLongJourneyFee(context);
        }
    }

    /**
     * Short Journey (tagged ≤ 700m) - Requirements 30, 31, 32
     */
    private CancellationRuleResult evaluateShortJourneyFee(CancellationContext context) {
        log.debug("Evaluating SHORT journey fee logic (≤{}m)",
                CancellationConstants.SHORT_JOURNEY_THRESHOLD_METERS);

        Double currentDistance = context.getCurrentToPickupDistance();
        Long waitingTime = context.getWaitingTimeInMinutes();
        CancelledBy cancelledBy = context.getCancelledBy();

        // Must be within fee radius for any fee to apply
        if (currentDistance == null || currentDistance > CancellationConstants.FEE_RADIUS_METERS) {
            log.debug("Driver not within fee radius ({}m). No fee. Current distance: {}m",
                    CancellationConstants.FEE_RADIUS_METERS, currentDistance);
            return CancellationRuleResult.pass(getRuleName());
        }

        log.debug("Driver within {}m (distance: {}m). Checking fee conditions...",
                CancellationConstants.FEE_RADIUS_METERS, currentDistance);

        // Req 30: Within 200m + waited ≥ 5min → Fee (anyone cancels)
        if (waitingTime != null && waitingTime >= CancellationConstants.MINIMUM_WAITING_MINUTES) {
            log.info("Fee applicable - Req 30: Within {}m and waited {}min",
                    CancellationConstants.FEE_RADIUS_METERS, waitingTime);
            return CancellationRuleResult.passWithFee(
                    getRuleName(),
                    String.format("Driver within %sm and waited %d minutes. Cancellation fee applies.",
                            CancellationConstants.FEE_RADIUS_METERS, waitingTime)
            );
        }

        // Req 31: Within 200m + user cancels → Fee
        if (cancelledBy == CancelledBy.USER) {
            log.info("Fee applicable - Req 31: Within {}m and user cancelled",
                    CancellationConstants.FEE_RADIUS_METERS);
            return CancellationRuleResult.passWithFee(
                    getRuleName(),
                    String.format("Driver within %sm. User cancellation fee applies.",
                            CancellationConstants.FEE_RADIUS_METERS)
            );
        }

        // Req 32: Within 200m + driver cancels (no waiting time) → NO fee
        log.info("No fee - Req 32: Driver cancelled within {}m without sufficient waiting time",
                CancellationConstants.FEE_RADIUS_METERS);
        return CancellationRuleResult.pass(getRuleName());
    }

    /**
     * Long Journey (tagged > 700m) - Requirements 33, 34
     */
    private CancellationRuleResult evaluateLongJourneyFee(CancellationContext context) {
        log.debug("Evaluating LONG journey fee logic (>{}m)",
                CancellationConstants.SHORT_JOURNEY_THRESHOLD_METERS);

        Double currentDistance = context.getCurrentToPickupDistance();
        Double distanceTravelled = context.getDistanceTravelled();
        Double totalDistance = context.getTotalDistance();

        // Req 34: Within 200m → Fee (anyone cancels)
        if (currentDistance != null && currentDistance <= CancellationConstants.FEE_RADIUS_METERS) {
            log.info("Fee applicable - Req 34: Long journey + within {}m",
                    CancellationConstants.FEE_RADIUS_METERS);
            return CancellationRuleResult.passWithFee(
                    getRuleName(),
                    String.format("Driver within %sm of pickup. Cancellation fee applies.",
                            CancellationConstants.FEE_RADIUS_METERS)
            );
        }

        // Req 33: Travelled ≥ 70% → Fee (anyone cancels)
        if (distanceTravelled != null && totalDistance != null && totalDistance > 0) {
            double travelledPercentage = distanceTravelled / totalDistance;
            log.debug("Travel progress: {}% ({}/{}m)",
                    travelledPercentage * 100, distanceTravelled, totalDistance);

            if (travelledPercentage >= CancellationConstants.TRAVEL_PERCENTAGE_THRESHOLD) {
                log.info("Fee applicable - Req 33: Travelled {}% (≥{}%)",
                        travelledPercentage * 100,
                        CancellationConstants.TRAVEL_PERCENTAGE_THRESHOLD * 100);
                return CancellationRuleResult.passWithFee(
                        getRuleName(),
                        String.format("Driver travelled %.0f%% of journey. Cancellation fee applies.",
                                travelledPercentage * 100)
                );
            }
        }

        log.debug("No fee conditions met for long journey");
        return CancellationRuleResult.pass(getRuleName());
    }

    @Override
    public int getOrder() {
        return 3;
    }

    @Override
    public String getRuleName() {
        return "WaitingTimeFeeRule";
    }
}