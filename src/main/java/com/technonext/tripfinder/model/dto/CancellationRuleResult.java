package com.technonext.tripfinder.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Result of a cancellation rule evaluation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancellationRuleResult {
    private boolean passed; // true if rule passed, false if failed
    private boolean chargeFee; // true if cancellation fee should be charged
    private String message; // reason/explanation
    private String ruleName; // which rule generated this result

    public static CancellationRuleResult pass(String ruleName) {
        return CancellationRuleResult.builder()
                .passed(true)
                .chargeFee(false)
                .message("Rule passed")
                .ruleName(ruleName)
                .build();
    }

    public static CancellationRuleResult passWithFee(String ruleName, String reason) {
        return CancellationRuleResult.builder()
                .passed(true)
                .chargeFee(true)
                .message(reason)
                .ruleName(ruleName)
                .build();
    }

    public static CancellationRuleResult fail(String ruleName, String reason) {
        return CancellationRuleResult.builder()
                .passed(false)
                .chargeFee(false)
                .message(reason)
                .ruleName(ruleName)
                .build();
    }
}