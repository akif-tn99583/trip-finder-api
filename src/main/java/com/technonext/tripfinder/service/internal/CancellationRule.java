package com.technonext.tripfinder.service.internal;

import com.technonext.tripfinder.model.dto.CancellationContext;
import com.technonext.tripfinder.model.dto.CancellationRuleResult;

/**
 * Interface for cancellation validation rules.
 * Each rule implements specific business logic for trip cancellation.
 */
public interface CancellationRule {

    /**
     * Evaluate the rule against the given context
     *
     * @param context Cancellation context with all relevant data
     * @return Result indicating if rule passed/failed and if fee applicable
     */
    CancellationRuleResult evaluate(CancellationContext context);

    /**
     * Get the execution order of this rule.
     * Lower numbers execute first.
     *
     * @return Order priority (1, 2, 3, etc.)
     */
    int getOrder();

    /**
     * Get the name of this rule for logging/debugging
     *
     * @return Rule name
     */
    String getRuleName();
}
