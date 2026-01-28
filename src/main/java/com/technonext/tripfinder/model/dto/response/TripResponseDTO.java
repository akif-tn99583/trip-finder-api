package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class TripResponseDTO {

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("created_at")
    private String createdAt;

    @JsonProperty("session_timeout_at")
    private String sessionTimeoutAt;

    @JsonProperty("message")
    private String message;

    @JsonProperty("session_timeout_minutes")
    private Integer sessionTimeoutMinutes;
}

