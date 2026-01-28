package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ParticipantType;
import com.technonext.tripfinder.enam.TripState;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class CancellationReasonRequestDTO {

    @NotBlank(message = "Reason is required")
    @JsonProperty("reason")
    private String reason;

    @NotNull(message = "Participant type is required")
    @JsonProperty("participant_type")
    private ParticipantType participantType;

    @NotNull(message = "Trip state is required")
    @JsonProperty("trip_state")
    private TripState tripState;

    @JsonProperty("is_active")
    @Builder.Default
    private Boolean isActive = true;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("updated_by")
    private String updatedBy;

}
