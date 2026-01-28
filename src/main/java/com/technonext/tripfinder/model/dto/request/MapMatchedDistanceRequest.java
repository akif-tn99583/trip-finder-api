package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MapMatchedDistanceRequest {

    @NotBlank(message = "Participant ID cannot be blank")
    @JsonProperty("participant_id")
    private String participantId;

    @NotNull(message = "From timestamp cannot be null")
    @JsonProperty("from")
    private Instant from;

    @NotNull(message = "To timestamp cannot be null")
    @JsonProperty("to")
    private Instant to;

    @JsonProperty("trip_id")
    private String tripId;
}
