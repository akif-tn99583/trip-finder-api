package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripTrackerCancelResponseDTO {
    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("cancellation_allowed")
    private Boolean cancellationAllowed;

    @JsonProperty("cancellation_fee_applicable")
    private Boolean cancellationFeeApplicable;

    @JsonProperty("message")
    private String message;

    @JsonProperty("reason")
    private String reason;
}
