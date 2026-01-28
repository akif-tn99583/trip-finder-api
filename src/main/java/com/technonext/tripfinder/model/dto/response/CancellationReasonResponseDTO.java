package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ParticipantType;
import com.technonext.tripfinder.enam.TripState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class CancellationReasonResponseDTO {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("participant_type")
    private ParticipantType participantType;

    @JsonProperty("trip_state")
    private TripState tripState;

    @JsonProperty("is_active")
    private Boolean isActive;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("updated_by")
    private String updatedBy;

}

