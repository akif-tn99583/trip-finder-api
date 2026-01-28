package com.technonext.tripfinder.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {
    private boolean cancellationAllowed;
    private boolean chargeCancellationFee;
    private String message;
    private String failedRule;

    public static ValidationResult allowed() {
        return ValidationResult.builder()
                .cancellationAllowed(true)
                .chargeCancellationFee(false)
                .message("Cancellation allowed")
                .build();
    }

    public static ValidationResult allowedWithFee(String reason) {
        return ValidationResult.builder()
                .cancellationAllowed(true)
                .chargeCancellationFee(true)
                .message(reason)
                .build();
    }

    public static ValidationResult denied(String reason, String failedRule) {
        return ValidationResult.builder()
                .cancellationAllowed(false)
                .chargeCancellationFee(false)
                .message(reason)
                .failedRule(failedRule)
                .build();
    }
}

