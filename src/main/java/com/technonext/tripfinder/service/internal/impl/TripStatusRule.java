package com.technonext.tripfinder.service.internal.impl;

import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.CancellationContext;
import com.technonext.tripfinder.model.dto.CancellationRuleResult;
import com.technonext.tripfinder.service.internal.CancellationRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Rule 1: Validates that the trip is in a cancellable state.
 * Must execute FIRST before other rules.
 */
@Slf4j
@Component
@Order(1)
public class TripStatusRule implements CancellationRule {

    @Override
    public CancellationRuleResult evaluate(CancellationContext context) {
        log.debug("Evaluating TripStatusRule for trip: {}", context.getTripId());

        TripStatus status = context.getCurrentTripStatus();

        // TODO: Define which statuses are cancellable based on business rules
        // For now, assuming PENDING, ASSIGNED, ACTIVE, DRIVER_ARRIVED are cancellable
        if (status == TripStatus.END) {
            return CancellationRuleResult.fail(
                    getRuleName(),
                    "Cannot cancel a ended trip"
            );
        }

        if (status == TripStatus.CANCELLED) {
            return CancellationRuleResult.fail(
                    getRuleName(),
                    "Trip is already cancelled"
            );
        }

        // TODO: Add more status validations as per business requirements

        log.debug("TripStatusRule passed for trip: {}", context.getTripId());
        return CancellationRuleResult.pass(getRuleName());
    }

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    public String getRuleName() {
        return "TripStatusRule";
    }
}

