package com.technonext.tripfinder.service.internal.impl;


import com.technonext.tripfinder.model.dto.CancellationContext;
import com.technonext.tripfinder.model.dto.CancellationRuleResult;
import com.technonext.tripfinder.model.dto.ValidationResult;
import com.technonext.tripfinder.service.internal.CancellationRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Orchestrates cancellation validation using Chain of Responsibility pattern.
 * Runs all registered rules in order and aggregates results.
 */
@Slf4j
@Component
public class CancellationRuleEngine {

    private final List<CancellationRule> rules;

    /**
     * Constructor injection - Spring automatically injects all CancellationRule beans.
     * Rules are sorted by their getOrder() value.
     */
    public CancellationRuleEngine(List<CancellationRule> rules) {
        this.rules = rules.stream()
                .sorted(Comparator.comparingInt(CancellationRule::getOrder))
                .collect(Collectors.toList());

        log.info("Initialized CancellationRuleEngine with {} rules: {}",
                this.rules.size(),
                this.rules.stream().map(CancellationRule::getRuleName).collect(Collectors.toList())
        );
    }

    /**
     * Validates cancellation by running all rules in order.
     * Stops on first rule failure (short-circuit).
     *
     * @param context Cancellation context with all data
     * @return Final validation result
     */
    public ValidationResult validateCancellation(CancellationContext context) {
        log.info("Starting cancellation validation for trip: {}", context.getTripId());

        boolean cancellationAllowed = true;
        boolean chargeFee = false;
        StringBuilder messageBuilder = new StringBuilder();
        String failedRule = null;

        for (CancellationRule rule : rules) {
            log.debug("Executing rule: {} (order: {})", rule.getRuleName(), rule.getOrder());

            CancellationRuleResult result = rule.evaluate(context);

            // If rule failed, stop processing and deny cancellation
            if (!result.isPassed()) {
                log.warn("Rule failed: {}. Reason: {}", rule.getRuleName(), result.getMessage());
                cancellationAllowed = false;
                failedRule = rule.getRuleName();
                messageBuilder.append(result.getMessage());
                break;
            }

            // If rule passed but marked for fee, track it
            if (result.isChargeFee()) {
                log.info("Rule passed with fee: {}. Reason: {}",
                        rule.getRuleName(), result.getMessage());
                chargeFee = true;
                messageBuilder.append(result.getMessage()).append(" ");
            }

            log.debug("Rule passed: {}", rule.getRuleName());
        }

        // Build final result
        if (cancellationAllowed) {
            if (chargeFee) {
                log.info("Cancellation allowed with fee for trip: {}", context.getTripId());
                return ValidationResult.allowedWithFee(messageBuilder.toString().trim());
            } else {
                log.info("Cancellation allowed without fee for trip: {}", context.getTripId());
                return ValidationResult.allowed();
            }
        } else {
            log.warn("Cancellation denied for trip: {}. Failed rule: {}",
                    context.getTripId(), failedRule);
            return ValidationResult.denied(messageBuilder.toString(), failedRule);
        }
    }
}
