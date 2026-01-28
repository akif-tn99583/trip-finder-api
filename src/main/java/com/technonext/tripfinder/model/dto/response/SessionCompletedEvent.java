package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionCompletedEvent {
    @JsonProperty("session_id")
    private String sessionId;
    @JsonProperty("selected_driver_id")
    private String selectedDriverId;
    @JsonProperty("final_agreed_fare")
    private BigDecimal finalAgreedFare;
    @JsonProperty("selection_method")
    private String selectionMethod;
    @JsonProperty("completed_at")
    private LocalDateTime completedAt; //TODO: need to change to instant
}
