package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BiddingCancelResponseDTO {

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("cancellation_reason")
    private String cancellationReason;

    @JsonProperty("cancelled_at")
    private Instant cancelledAt;

    @JsonProperty("message")
    private String message;

}
