package com.technonext.tripfinder.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationStepDTO {
    private String stepId;
    private String stepName;
    private Integer stepOrder;
    private boolean isCompleted;
    private Instant completedAt;
}
